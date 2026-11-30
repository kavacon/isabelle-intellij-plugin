package com.kavacon.isabelle.backend

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser

/**
 * Parses and formats messages for the official `isabelle server` JSON-lines protocol.
 *
 * Protocol summary:
 * - Client authenticates by sending `<password>\n` on connect.
 * - Server replies `OK {"isabelle_id": "...", "isabelle_name": "..."}`.
 * - Client sends commands such as `session_start {"session": "HOL"}` or `use_theories {"session_id": "...", "theories": ["Foo"]}`.
 * - Server replies with `OK {task}`, `NOTE {message}`, `FINISHED {results}`, or `FAILED {message}`.
 */
object IsabelleServerProtocol {
    private val gson = Gson()

    sealed class ServerMessage {
        data class Ok(val payload: JsonObject) : ServerMessage()
        data class Note(val payload: JsonObject) : ServerMessage()
        data class Finished(val payload: JsonObject) : ServerMessage()
        data class Failed(val payload: JsonObject) : ServerMessage()
        data class Unknown(val raw: String) : ServerMessage()
    }

    fun formatCommand(command: String, args: Map<String, Any?> = emptyMap()): String {
        return if (args.isEmpty()) {
            command
        } else {
            "$command ${gson.toJson(args)}"
        }
    }

    fun parseLine(line: String): ServerMessage {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) return ServerMessage.Unknown(line)

        val spaceIdx = trimmed.indexOf(' ')
        val tag = if (spaceIdx > 0) trimmed.substring(0, spaceIdx) else trimmed
        val jsonPart = if (spaceIdx > 0) trimmed.substring(spaceIdx + 1).trim() else "{}"

        val obj = try {
            JsonParser.parseString(jsonPart).asJsonObject
        } catch (_: Exception) {
            return ServerMessage.Unknown(line)
        }

        return when (tag) {
            "OK" -> ServerMessage.Ok(obj)
            "NOTE" -> ServerMessage.Note(obj)
            "FINISHED" -> ServerMessage.Finished(obj)
            "FAILED" -> ServerMessage.Failed(obj)
            else -> ServerMessage.Unknown(line)
        }
    }
}
