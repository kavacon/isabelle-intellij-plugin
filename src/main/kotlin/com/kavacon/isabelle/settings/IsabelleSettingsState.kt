package com.kavacon.isabelle.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.util.xmlb.XmlSerializerUtil

@Service(Service.Level.APP)
@State(
    name = "IsabelleSettingsState",
    storages = [Storage("IsabellePluginSettings.xml")]
)
class IsabelleSettingsState : PersistentStateComponent<IsabelleSettingsState> {
    var isabelleExecutablePath: String = "isabelle"
    var defaultLogic: String = "HOL"
    var serverHost: String = "127.0.0.1"
    var serverPort: Int = 50000
    var serverPassword: String = ""
    var useServerWhenAvailable: Boolean = true

    override fun getState(): IsabelleSettingsState = this

    override fun loadState(state: IsabelleSettingsState) {
        XmlSerializerUtil.copyBean(state, this)
    }

    companion object {
        fun getInstance(): IsabelleSettingsState =
            ApplicationManager.getApplication().getService(IsabelleSettingsState::class.java)
    }
}
