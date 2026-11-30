package com.kavacon.isabelle.settings

import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.Configurable
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import javax.swing.JComponent
import javax.swing.JPanel

class IsabelleSettingsConfigurable : Configurable {
    private val executableField = TextFieldWithBrowseButton().apply {
        addBrowseFolderListener(
            "Select Isabelle Executable",
            "Choose the `isabelle` CLI binary",
            null,
            FileChooserDescriptorFactory.createSingleFileNoJarsDescriptor()
        )
    }
    private val logicField = JBTextField()
    private val hostField = JBTextField()
    private val portField = JBTextField()
    private val passwordField = JBTextField()
    private val useServerCheckBox = JBCheckBox("Connect to Isabelle Server when available (fallback to Local Isar Analyzer)")

    private var panel: JPanel? = null

    override fun getDisplayName(): String = "Isabelle/HOL"

    override fun createComponent(): JComponent {
        val p = FormBuilder.createFormBuilder()
            .addLabeledComponent("Isabelle executable:", executableField, 1, false)
            .addLabeledComponent("Default logic image:", logicField, 1, false)
            .addLabeledComponent("Server host:", hostField, 1, false)
            .addLabeledComponent("Server port:", portField, 1, false)
            .addLabeledComponent("Server password:", passwordField, 1, false)
            .addComponent(useServerCheckBox, 1)
            .addComponentFillVertically(JPanel(), 0)
            .panel
        panel = p
        reset()
        return p
    }

    override fun isModified(): Boolean {
        val s = IsabelleSettingsState.getInstance()
        return executableField.text != s.isabelleExecutablePath ||
            logicField.text != s.defaultLogic ||
            hostField.text != s.serverHost ||
            portField.text != s.serverPort.toString() ||
            passwordField.text != s.serverPassword ||
            useServerCheckBox.isSelected != s.useServerWhenAvailable
    }

    override fun apply() {
        val s = IsabelleSettingsState.getInstance()
        s.isabelleExecutablePath = executableField.text.trim().ifEmpty { "isabelle" }
        s.defaultLogic = logicField.text.trim().ifEmpty { "HOL" }
        s.serverHost = hostField.text.trim().ifEmpty { "127.0.0.1" }
        s.serverPort = portField.text.trim().toIntOrNull() ?: 50000
        s.serverPassword = passwordField.text
        s.useServerWhenAvailable = useServerCheckBox.isSelected
    }

    override fun reset() {
        val s = IsabelleSettingsState.getInstance()
        executableField.text = s.isabelleExecutablePath
        logicField.text = s.defaultLogic
        hostField.text = s.serverHost
        portField.text = s.serverPort.toString()
        passwordField.text = s.serverPassword
        useServerCheckBox.isSelected = s.useServerWhenAvailable
    }
}
