package com.kavacon.isabelle.proof

import com.intellij.openapi.editor.Document
import com.kavacon.isabelle.lang.IsabelleLexer
import com.kavacon.isabelle.lang.IsabelleTokenTypes

data class IsabelleCommandSpan(
    val index: Int,
    val keyword: String,
    val startOffset: Int,
    val endOffset: Int,
    val startLine: Int,
    val text: String
)

enum class ProofStepStatus {
    VERIFIED,
    SORRY,
    ERROR,
    PENDING
}

data class ProofGoal(
    val index: Int,
    val statement: String,
    val assumptions: List<String> = emptyList(),
    val fixedVariables: List<String> = emptyList()
)

enum class DiagnosticSeverity {
    INFO,
    WARNING,
    ERROR
}

data class ProofDiagnostic(
    val severity: DiagnosticSeverity,
    val line: Int,
    val message: String
)

data class ProofStepResult(
    val command: IsabelleCommandSpan,
    val status: ProofStepStatus,
    val goals: List<ProofGoal>,
    val diagnostics: List<ProofDiagnostic>,
    val summary: String
)

/**
 * Splits an Isabelle theory document into steppable outer-syntax commands.
 */
object IsabelleCommandIndexer {
    private val STEP_KEYWORDS = setOf(
        "theory", "begin", "end",
        "definition", "fun", "function", "primrec", "inductive", "coinductive",
        "datatype", "record", "type_synonym", "abbreviation", "locale",
        "interpretation", "axiomatization", "consts",
        "lemma", "theorem", "corollary", "proposition", "schematic_goal",
        "proof", "qed", "by", "apply", "done", "oops", "sorry",
        "fix", "assume", "presume", "define", "let",
        "have", "show", "thus", "hence", "obtain", "consider",
        "next", "moreover", "ultimately", "also", "finally"
    )

    fun index(text: CharSequence, document: Document? = null): List<IsabelleCommandSpan> {
        val lexer = IsabelleLexer()
        lexer.start(text, 0, text.length, 0)

        val starts = mutableListOf<Triple<String, Int, Int>>() // keyword, startOffset, line
        while (lexer.tokenType != null) {
            val type = lexer.tokenType
            if (IsabelleTokenTypes.KEYWORD_SET.contains(type)) {
                val kw = text.subSequence(lexer.tokenStart, lexer.tokenEnd).toString()
                if (kw in STEP_KEYWORDS) {
                    val line = document?.getLineNumber(lexer.tokenStart)?.plus(1)
                        ?: countLine(text, lexer.tokenStart)
                    starts += Triple(kw, lexer.tokenStart, line)
                }
            }
            lexer.advance()
        }

        val spans = mutableListOf<IsabelleCommandSpan>()
        for (i in starts.indices) {
            val (kw, start, line) = starts[i]
            val rawEnd = if (i + 1 < starts.size) starts[i + 1].second else text.length
            var trimmedEnd = rawEnd
            while (trimmedEnd > start && text[trimmedEnd - 1].isWhitespace()) {
                trimmedEnd--
            }
            val cmdText = text.subSequence(start, trimmedEnd).toString()
            spans += IsabelleCommandSpan(
                index = i,
                keyword = kw,
                startOffset = start,
                endOffset = trimmedEnd,
                startLine = line,
                text = cmdText
            )
        }
        return spans
    }

    private fun countLine(text: CharSequence, offset: Int): Int {
        var line = 1
        for (i in 0 until offset.coerceAtMost(text.length)) {
            if (text[i] == '\n') line++
        }
        return line
    }
}
