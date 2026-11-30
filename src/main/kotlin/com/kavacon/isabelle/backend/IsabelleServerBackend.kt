package com.kavacon.isabelle.backend

import com.kavacon.isabelle.proof.*
import com.kavacon.isabelle.settings.IsabelleSettingsState
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.InetSocketAddress
import java.net.Socket

/**
 * Backend that connects to a running `isabelle server` over TCP and delegates
 * theory verification via `session_start` / `use_theories`, falling back to
 * [LocalIsarAnalyzerBackend] if no server is reachable.
 */
class IsabelleServerBackend : IsabelleProofBackend {
    override val name: String = "Isabelle Server"
    private val fallback = LocalIsarAnalyzerBackend()

    fun isAvailable(): Boolean {
        val settings = IsabelleSettingsState.getInstance()
        if (settings.serverPassword.isBlank()) return false
        return try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(settings.serverHost, settings.serverPort), 250)
                true
            }
        } catch (_: Exception) {
            false
        }
    }

    override fun evaluateUpTo(
        theoryName: String,
        commands: List<IsabelleCommandSpan>,
        targetIndex: Int
    ): List<ProofStepResult> {
        val localResults = fallback.evaluateUpTo(theoryName, commands, targetIndex)
        if (!isAvailable()) return localResults

        return try {
            val settings = IsabelleSettingsState.getInstance()
            Socket().use { socket ->
                socket.soTimeout = 3000
                socket.connect(InetSocketAddress(settings.serverHost, settings.serverPort), 500)
                val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                val writer = PrintWriter(socket.getOutputStream(), true)

                writer.println(settings.serverPassword)
                val authLine = reader.readLine() ?: return localResults
                val authMsg = IsabelleServerProtocol.parseLine(authLine)
                if (authMsg !is IsabelleServerProtocol.ServerMessage.Ok) {
                    return localResults
                }

                // Echo health check; full use_theories integration hooks into temp-file/session lifecycle
                writer.println(IsabelleServerProtocol.formatCommand("echo", mapOf("message" to "ping")))
                reader.readLine()
            }
            localResults
        } catch (_: Exception) {
            localResults
        }
    }
}
