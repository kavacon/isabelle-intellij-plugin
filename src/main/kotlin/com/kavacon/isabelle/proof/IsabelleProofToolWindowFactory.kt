package com.kavacon.isabelle.proof

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.ActionPlaces
import com.intellij.openapi.actionSystem.DefaultActionGroup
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
import com.kavacon.isabelle.symbols.IsabelleSymbolTable
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Component
import java.awt.Font
import javax.swing.*
import javax.swing.text.SimpleAttributeSet
import javax.swing.text.StyleConstants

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

private data class StepListItem(
    val status: ProofStepStatus,
    val label: String
) {
    override fun toString(): String = label
}

class IsabelleProofPanel(private val project: Project) : JPanel(BorderLayout()) {
    private val service = project.getService(IsabelleProofSessionService::class.java)

    private val verifiedColor = JBColor(Color(34, 134, 58), Color(106, 171, 115))
    private val sorryColor = JBColor(Color(176, 120, 0), Color(224, 168, 70))
    private val errorColor = JBColor(Color(203, 36, 49), Color(247, 84, 100))
    private val headerColor = JBColor(Color(3, 102, 214), Color(104, 151, 187))
    private val varColor = JBColor(Color(0, 128, 128), Color(86, 182, 194))
    private val assmColor = JBColor(Color(111, 66, 193), Color(178, 148, 187))

    private val statusLabel = JLabel("Ready — open a .thy file and move the cursor")
    private val backendLabel = JLabel("")
    private val goalPane = JTextPane().apply {
        isEditable = false
        font = Font(Font.MONOSPACED, Font.PLAIN, 13)
        margin = JBUI.insets(8)
    }

    private val stepListModel = DefaultListModel<StepListItem>()
    private val stepList = JBList(stepListModel).apply {
        selectionMode = ListSelectionModel.SINGLE_SELECTION
        cellRenderer = object : DefaultListCellRenderer() {
            override fun getListCellRendererComponent(
                list: JList<*>?,
                value: Any?,
                index: Int,
                isSelected: Boolean,
                cellHasFocus: Boolean
            ): Component {
                val comp = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus)
                if (!isSelected && value is StepListItem) {
                    foreground = when (value.status) {
                        ProofStepStatus.VERIFIED -> verifiedColor
                        ProofStepStatus.SORRY -> sorryColor
                        ProofStepStatus.ERROR -> errorColor
                        ProofStepStatus.PENDING -> JBColor.GRAY
                    }
                }
                return comp
            }
        }
    }
    private var lastRenderedResults: List<ProofStepResult> = emptyList()
    private var lastRenderedKey: String = ""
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
            JBScrollPane(goalPane),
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
            statusLabel.text = "Ready — open a .thy file and move the cursor"
            statusLabel.foreground = JBColor.foreground()
            backendLabel.text = ""
            setPlainMessage("No active proof step.\n\nMove the cursor in a .thy file or use Step Forward / Step to Caret.")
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
                    val renderedSummary = IsabelleSymbolTable.renderUnicode(res.summary)
                    stepListModel.addElement(
                        StepListItem(res.status, "$badge L${res.command.startLine}: ${res.command.keyword} — $renderedSummary")
                    )
                }
            } finally {
                suppressListSelection = false
            }
        }

        val inspected = state.inspectedResult
        if (inspected == null) {
            statusLabel.text = "${state.file.name} — Reset (0 / ${state.commands.size} steps)"
            statusLabel.foreground = JBColor.foreground()
            setPlainMessage("Proof cursor at start of theory.")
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
        statusLabel.foreground = when (inspected.status) {
            ProofStepStatus.VERIFIED -> verifiedColor
            ProofStepStatus.SORRY -> sorryColor
            ProofStepStatus.ERROR -> errorColor
            ProofStepStatus.PENDING -> JBColor.foreground()
        }

        val renderKey = "${state.file.path}:${state.modificationStamp}:${state.inspectedIndex}:${inspected.status}:${inspected.goals.size}"
        if (renderKey == lastRenderedKey) return
        lastRenderedKey = renderKey

        renderStyledOutcome(inspected)
    }

    private fun setPlainMessage(text: String) {
        if (goalPane.text == text) return
        val doc = goalPane.styledDocument
        doc.remove(0, doc.length)
        doc.insertString(0, text, SimpleAttributeSet())
        goalPane.caretPosition = 0
    }

    private fun renderStyledOutcome(inspected: ProofStepResult) {
        val doc = goalPane.styledDocument
        doc.remove(0, doc.length)

        fun append(text: String, color: Color? = null, bold: Boolean = false) {
            val attrs = SimpleAttributeSet()
            if (color != null) StyleConstants.setForeground(attrs, color)
            if (bold) StyleConstants.setBold(attrs, true)
            doc.insertString(doc.length, text, attrs)
        }

        val outcomeColor = when (inspected.status) {
            ProofStepStatus.VERIFIED -> verifiedColor
            ProofStepStatus.SORRY -> sorryColor
            ProofStepStatus.ERROR -> errorColor
            ProofStepStatus.PENDING -> JBColor.foreground()
        }

        append("=== Command ===\n", headerColor, bold = true)
        append(IsabelleSymbolTable.renderUnicode(inspected.command.text) + "\n\n")

        append("=== Outcome ===\n", headerColor, bold = true)
        append(IsabelleSymbolTable.renderUnicode(inspected.summary) + "\n", outcomeColor, bold = true)

        if (inspected.goals.isNotEmpty()) {
            val goalHeaderColor = if (inspected.status == ProofStepStatus.ERROR) errorColor else headerColor
            val goalColor = if (inspected.status == ProofStepStatus.ERROR || inspected.status == ProofStepStatus.SORRY) {
                sorryColor
            } else {
                JBColor.foreground()
            }
            append("\n=== Uncompleted Subgoals (${inspected.goals.size}) ===\n", goalHeaderColor, bold = true)
            for (g in inspected.goals) {
                if (g.fixedVariables.isNotEmpty()) {
                    val renderedVars = g.fixedVariables.joinToString(", ") { IsabelleSymbolTable.renderUnicode(it) }
                    append("  fixed: $renderedVars\n", varColor)
                }
                if (g.assumptions.isNotEmpty()) {
                    g.assumptions.forEachIndexed { idx, a ->
                        append("  assm[${idx + 1}]: ${IsabelleSymbolTable.renderUnicode(a)}\n", assmColor)
                    }
                }
                append("  ${g.index}. ${IsabelleSymbolTable.renderUnicode(g.statement)}\n", goalColor, bold = true)
            }
        }

        if (inspected.diagnostics.isNotEmpty()) {
            append("\n=== Messages ===\n", headerColor, bold = true)
            for (d in inspected.diagnostics) {
                val diagColor = when (d.severity) {
                    DiagnosticSeverity.ERROR -> errorColor
                    DiagnosticSeverity.WARNING -> sorryColor
                    DiagnosticSeverity.INFO -> JBColor.foreground()
                }
                append(
                    "[${d.severity}] Line ${d.line}: ${IsabelleSymbolTable.renderUnicode(d.message)}\n",
                    diagColor,
                    bold = d.severity == DiagnosticSeverity.ERROR
                )
            }
        }

        goalPane.caretPosition = 0
    }
}
