package com.kavacon.isabelle.proof

import com.intellij.openapi.Disposable
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.event.CaretEvent
import com.intellij.openapi.editor.event.CaretListener
import com.intellij.openapi.editor.event.EditorFactoryEvent
import com.intellij.openapi.editor.event.EditorFactoryListener
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.util.Disposer
import java.util.concurrent.ConcurrentHashMap

class IsabelleEditorFactoryListener : EditorFactoryListener {
    private val attachedListeners = ConcurrentHashMap<Editor, CaretListener>()

    override fun editorCreated(event: EditorFactoryEvent) {
        val editor = event.editor
        val project = editor.project ?: return
        val file = FileDocumentManager.getInstance().getFile(editor.document) ?: return
        if (file.extension != "thy") return

        val service = project.getService(IsabelleProofSessionService::class.java)
        val listener = object : CaretListener {
            override fun caretPositionChanged(event: CaretEvent) {
                if (!project.isDisposed && !editor.isDisposed) {
                    service.inspectAtCaret(editor)
                }
            }
        }
        editor.caretModel.addCaretListener(listener)
        attachedListeners[editor] = listener

        Disposer.register(service, Disposable {
            attachedListeners.remove(editor)?.let { l ->
                if (!editor.isDisposed) {
                    editor.caretModel.removeCaretListener(l)
                }
            }
        })
    }

    override fun editorReleased(event: EditorFactoryEvent) {
        val editor = event.editor
        attachedListeners.remove(editor)?.let { listener ->
            if (!editor.isDisposed) {
                editor.caretModel.removeCaretListener(listener)
            }
        }
    }
}
