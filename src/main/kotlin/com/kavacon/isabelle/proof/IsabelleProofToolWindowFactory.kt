package com.kavacon.isabelle.proof

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.ActionPlaces
import com.intellij.openapi.actionSystem.DefaultActionGroup
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.openapi.wm.ToolWindowManager
import com.intellij.openapi.wm.ex.ToolWindowManagerListener
import com.intellij.ui.JBColor
import com.intellij.ui.components.JBList
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.content.ContentFactory
import com.intellij.util.ui.JBUI
import java.awt.BorderLayout
import java.awt.Font
import javax.swing.*

class IsabelleProofToolWindowFactory : ToolWindowFactory, DumbAware {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val panel = IsabelleProofPanel(project)
        val content = ContentFactory.getInstance().createContent(panel, "", false)
        toolWindow.contentManager.addContent(content)

        val service = project.getService(IsabelleProofSessionService::class.java)
        service.syncActiveEditor()

        project.messageBus.connect(toolWindow.disposable).subscribe(
            ToolWindowManagerListener.TOPIC,
            object : ToolWindowManagerListener {
                override fun toolWindowShown(shownToolWindow: ToolWindow) {
                    if (shownToolWindow.id == "Isabelle Proof State") {
                        service.syncActiveEditor()
                    }
                }
            }
        )
    }
}

class IsabelleProofPanel(private val project: Project) : JPanel(BorderLayout()) {
    private val service = project.getService(IsabelleProofSessionService::class.java)

    private val statusLabel = JLabel("Ready — open a .thy file and step through proofs")
    private val backendLabel = JLabel("")
    private val goalArea = JTextArea().apply {
        isEditable = false
        font = Font(Font.MONOSPACED, Font.PLAIN, 13)
        margin = JBUI.insets(8)
        lineWrap = true
        wrapStyleWord = true
        text = "No active proof step.\n\nUse Ctrl+Alt+Down (Step Forward) or Ctrl+Alt+Right (Step to Caret) to inspect proof outcomes."
    }

    private val stepListModel = DefaultListModel<String>()
    private val stepList = JBList(stepListModel).apply {
        selectionMode = ListSelectionModel.SINGLE_SELECTION
    }
    private var lastRenderedResults: List<ProofStepResult> = emptyList()
    private var suppressListSelection = false

    private val listener = ProofStateListener { state -> renderState(state) }

    init {
        val topBar = JPanel(BorderLayout()).apply {
            border = JBUI.Borders.empty(4, 8)
            val actionGroup = ActionManager.getInstance().getAction("Isabelle.ProofActions") as? DefaultActionGroup
            if (actionGroup != null) {
                val toolbar = ActionManager.getInstance()
                    .createActionToolbar(ActionPlaces.TOOLWINDOW_TOOLBAR_BAR, actionGroup, true)
                toolbar.targetComponent = this@IsabelleProofPanel
                add(toolbar.component, BorderLayout.WEST)
            }
            backendLabel.foreground = JBColor.GRAY
            add(backendLabel, BorderLayout.EAST)
        }

        val headerPanel = JPanel(BorderLayout()).apply {
            border = JBUI.Borders.empty(4, 8)
            add(topBar, BorderLayout.NORTH)
            statusLabel.font = statusLabel.font.deriveFont(Font.BOLD)
            add(statusLabel, BorderLayout.SOUTH)
        }

        stepList.addListSelectionListener { e ->
            if (!e.valueIsAdjusting && !suppressListSelection) {
                val idx = stepList.selectedIndex
                val file = service.activeFile ?: return@addListSelectionListener
                if (idx >= 0) {
                    service.inspectCommandIndex(file, idx)
                }
            }
        }

        val splitPane = JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            JBScrollPane(goalArea),
            JBScrollPane(stepList)
        ).apply {
            resizeWeight = 0.65
            border = null
        }

        add(headerPanel, BorderLayout.NORTH)
        add(splitPane, BorderLayout.CENTER)

        service.addListener(listener)
        renderState(service.getActiveState())
    }

    private fun renderState(state: FileProofState?) {
        if (state == null) {
            statusLabel.text = "Ready — open a .thy file and step through proofs"
            backendLabel.text = ""
            return
        }

        backendLabel.text = "[${state.backendName}]"
        if (lastRenderedResults != state.results) {
            lastRenderedResults = state.results
            suppressListSelection = true
            try {
                stepListModel.clear()
                state.results.forEach { res ->
                    val badge = when (res.status) {
                        ProofStepStatus.VERIFIED -> "✓"
                        ProofStepStatus.SORRY -> "⚠"
                        ProofStepStatus.ERROR -> "✗"
                        ProofStepStatus.PENDING -> "…"
                    }
                    stepListModel.addElement("$badge L${res.command.startLine}: ${res.command.keyword} — ${res.summary}")
                }
            } finally {
                suppressListSelection = false
            }
        }

        val inspected = state.inspectedResult
        if (inspected == null) {
            statusLabel.text = "${state.file.name} — Reset (0 / ${state.commands.size} steps)"
            goalArea.text = "Proof cursor at start of theory."
            return
        }

        if (state.inspectedIndex in 0 until stepListModel.size() && stepList.selectedIndex != state.inspectedIndex) {
            suppressListSelection = true
            try {
                stepList.selectedIndex = state.inspectedIndex
            } finally {
                suppressListSelection = false
            }
        }

        statusLabel.text = "${state.file.name} | Line ${inspected.command.startLine} (${inspected.command.keyword}) — ${inspected.status}"

        val sb = StringBuilder()
        sb.appendLine("=== Command ===")
        sb.appendLine(inspected.command.text)
        sb.appendLine()
        sb.appendLine("=== Outcome ===")
        sb.appendLine(inspected.summary)

        if (inspected.goals.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("=== Subgoals (${inspected.goals.size}) ===")
            for (g in inspected.goals) {
                if (g.fixedVariables.isNotEmpty()) {
                    sb.appendLine("  fixed: ${g.fixedVariables.joinToString(", ")}")
                }
                if (g.assumptions.isNotEmpty()) {
                    g.assumptions.forEachIndexed { idx, a ->
                        sb.appendLine("  assm[${idx + 1}]: $a")
                    }
                }
                sb.appendLine("  ${g.index}. ${g.statement}")
            }
        }

        if (inspected.diagnostics.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("=== Messages ===")
            for (d in inspected.diagnostics) {
                sb.appendLine("[${d.severity}] Line ${d.line}: ${d.message}")
            }
        }

        val newText = sb.toString()
        if (goalArea.text != newText) {
            goalArea.text = newText
            goalArea.caretPosition = 0
        }
    }
}
