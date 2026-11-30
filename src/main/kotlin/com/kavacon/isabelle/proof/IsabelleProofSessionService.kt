package com.kavacon.isabelle.proof

import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.markup.HighlighterLayer
import com.intellij.openapi.editor.markup.HighlighterTargetArea
import com.intellij.openapi.editor.markup.RangeHighlighter
import com.intellij.openapi.editor.markup.TextAttributes
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.wm.ToolWindowManager
import com.intellij.ui.JBColor
import com.intellij.util.Alarm
import com.kavacon.isabelle.backend.IsabelleServerBackend
import com.kavacon.isabelle.settings.IsabelleSettingsState
import java.awt.Color
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

data class FileProofState(
    val file: VirtualFile,
    val commands: List<IsabelleCommandSpan>,
    val currentStepIndex: Int,
    val results: List<ProofStepResult>,
    val inspectedIndex: Int,
    val backendName: String,
    val modificationStamp: Long = -1L
) {
    val inspectedResult: ProofStepResult?
        get() = results.getOrNull(inspectedIndex) ?: results.lastOrNull()
}

fun interface ProofStateListener {
    fun onProofStateChanged(state: FileProofState?)
}

@Service(Service.Level.PROJECT)
class IsabelleProofSessionService(private val project: Project) : Disposable {
    private val states = ConcurrentHashMap<VirtualFile, FileProofState>()
    private val highlighters = ConcurrentHashMap<VirtualFile, MutableList<RangeHighlighter>>()
    private val listeners = CopyOnWriteArrayList<ProofStateListener>()
    private val localBackend = LocalIsarAnalyzerBackend()
    private val serverBackend = IsabelleServerBackend()
    private val caretAlarm = Alarm(Alarm.ThreadToUse.SWING_THREAD, this)

    @Volatile
    var activeFile: VirtualFile? = null
        private set

    fun addListener(listener: ProofStateListener) {
        listeners += listener
    }

    fun removeListener(listener: ProofStateListener) {
        listeners -= listener
    }

    fun getState(file: VirtualFile): FileProofState? = states[file]

    fun getActiveState(): FileProofState? = activeFile?.let { states[it] }

    fun stepForward(editor: Editor) {
        val file = FileDocumentManager.getInstance().getFile(editor.document) ?: return
        val commands = IsabelleCommandIndexer.index(editor.document.charsSequence, editor.document)
        if (commands.isEmpty()) return

        val currentIdx = states[file]?.currentStepIndex ?: -1
        val nextIdx = (currentIdx + 1).coerceAtMost(commands.lastIndex)
        evaluateAndPublish(editor, file, commands, nextIdx, nextIdx)
    }

    fun stepBack(editor: Editor) {
        val file = FileDocumentManager.getInstance().getFile(editor.document) ?: return
        val commands = IsabelleCommandIndexer.index(editor.document.charsSequence, editor.document)
        val currentIdx = states[file]?.currentStepIndex ?: -1
        val prevIdx = (currentIdx - 1).coerceAtLeast(-1)
        evaluateAndPublish(editor, file, commands, prevIdx, prevIdx)
    }

    fun stepToCaret(editor: Editor, moveCaret: Boolean = true) {
        val file = FileDocumentManager.getInstance().getFile(editor.document) ?: return
        val commands = IsabelleCommandIndexer.index(editor.document.charsSequence, editor.document)
        if (commands.isEmpty()) return

        val caretOffset = editor.caretModel.offset
        val targetIdx = commands.indexOfLast { it.startOffset <= caretOffset }.coerceAtLeast(0)
        evaluateAndPublish(editor, file, commands, targetIdx, targetIdx, moveCaret)
    }

    fun reset(editor: Editor) {
        val file = FileDocumentManager.getInstance().getFile(editor.document) ?: return
        clearHighlighters(file)
        val commands = IsabelleCommandIndexer.index(editor.document.charsSequence, editor.document)
        val state = FileProofState(file, commands, -1, emptyList(), -1, resolveBackend().name)
        states[file] = state
        activeFile = file
        notifyListeners(state)
    }

    fun inspectAtCaret(editor: Editor) {
        val file = FileDocumentManager.getInstance().getFile(editor.document) ?: return
        activeFile = file

        val modStamp = editor.document.modificationStamp
        val offset = editor.caretModel.offset
        val existing = states[file]

        // Fast path: if document hasn't changed, avoid re-lexing and re-highlighting
        if (existing != null && existing.modificationStamp == modStamp) {
            val idx = existing.commands.indexOfLast { it.startOffset <= offset }
            if (idx == existing.inspectedIndex && idx <= existing.currentStepIndex) {
                return
            }
            if (idx in 0..existing.currentStepIndex) {
                val updated = existing.copy(inspectedIndex = idx)
                states[file] = updated
                notifyListeners(updated)
                return
            }
        }

        val toolWindow = ToolWindowManager.getInstance(project).getToolWindow("Isabelle Proof State")
        if (toolWindow != null && toolWindow.isVisible) {
            caretAlarm.cancelAllRequests()
            caretAlarm.addRequest({
                if (!project.isDisposed && !editor.isDisposed) {
                    stepToCaret(editor, moveCaret = false)
                }
            }, 80)
        }
    }

    fun syncActiveEditor() {
        val editor = FileEditorManager.getInstance(project).selectedTextEditor ?: return
        val file = FileDocumentManager.getInstance().getFile(editor.document) ?: return
        if (file.extension == "thy") {
            stepToCaret(editor, moveCaret = false)
        }
    }

    fun inspectCommandIndex(file: VirtualFile, index: Int) {
        val state = states[file] ?: return
        if (index in 0..state.currentStepIndex) {
            val updated = state.copy(inspectedIndex = index)
            states[file] = updated
            notifyListeners(updated)
        }
    }

    private fun evaluateAndPublish(
        editor: Editor,
        file: VirtualFile,
        commands: List<IsabelleCommandSpan>,
        targetIdx: Int,
        inspectedIdx: Int,
        moveCaret: Boolean = true
    ) {
        val backend = resolveBackend()
        val theoryName = file.nameWithoutExtension
        val results = if (targetIdx >= 0) {
            backend.evaluateUpTo(theoryName, commands, targetIdx)
        } else {
            emptyList()
        }

        val newState = FileProofState(
            file = file,
            commands = commands,
            currentStepIndex = targetIdx,
            results = results,
            inspectedIndex = inspectedIdx,
            backendName = backend.name,
            modificationStamp = editor.document.modificationStamp
        )
        states[file] = newState
        activeFile = file

        ApplicationManager.getApplication().invokeLater {
            if (!project.isDisposed && !editor.isDisposed) {
                applyHighlighters(editor, file, results)
                if (moveCaret) {
                    results.lastOrNull()?.command?.let { lastCmd ->
                        val targetOffset = lastCmd.endOffset.coerceAtMost(editor.document.textLength)
                        editor.caretModel.moveToOffset(targetOffset)
                    }
                }
            }
        }
        notifyListeners(newState)
    }

    private fun resolveBackend(): IsabelleProofBackend {
        val settings = IsabelleSettingsState.getInstance()
        return if (settings.useServerWhenAvailable && serverBackend.isAvailable()) {
            serverBackend
        } else {
            localBackend
        }
    }

    private fun applyHighlighters(editor: Editor, file: VirtualFile, results: List<ProofStepResult>) {
        clearHighlighters(file)
        val markup = editor.markupModel
        val list = highlighters.computeIfAbsent(file) { mutableListOf() }
        val docLen = editor.document.textLength

        for (res in results) {
            val start = res.command.startOffset.coerceIn(0, docLen)
            val end = res.command.endOffset.coerceIn(start, docLen)
            if (start >= end) continue

            val bg = when (res.status) {
                ProofStepStatus.VERIFIED -> JBColor(Color(220, 245, 225, 110), Color(35, 75, 45, 90))
                ProofStepStatus.SORRY -> JBColor(Color(255, 243, 200, 140), Color(95, 75, 25, 110))
                ProofStepStatus.ERROR -> JBColor(Color(255, 215, 215, 150), Color(110, 35, 35, 120))
                ProofStepStatus.PENDING -> continue
            }
            val attrs = TextAttributes().apply { backgroundColor = bg }
            val hl = markup.addRangeHighlighter(
                start,
                end,
                HighlighterLayer.SELECTION - 10,
                attrs,
                HighlighterTargetArea.EXACT_RANGE
            )
            list += hl
        }
    }

    private fun clearHighlighters(file: VirtualFile) {
        val existing = highlighters.remove(file) ?: return
        for (hl in existing) {
            if (hl.isValid) hl.dispose()
        }
    }

    private fun notifyListeners(state: FileProofState?) {
        ApplicationManager.getApplication().invokeLater {
            if (!project.isDisposed) {
                listeners.forEach { it.onProofStateChanged(state) }
            }
        }
    }

    override fun dispose() {
        highlighters.values.flatten().forEach { if (it.isValid) it.dispose() }
        highlighters.clear()
        states.clear()
        listeners.clear()
    }
}
