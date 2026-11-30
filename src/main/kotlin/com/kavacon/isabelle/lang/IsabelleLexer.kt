package com.kavacon.isabelle.lang

import com.intellij.lexer.LexerBase
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType

/**
 * Stateless-friendly lexer for Isabelle/HOL (.thy) files.
 * Supports nested (* ... *) comments, nested ‹...› cartouches,
 * "..." and ''...'' strings, \<symbol> escapes, schematic ?vars, and Isar keywords.
 */
class IsabelleLexer : LexerBase() {
    private var buffer: CharSequence = ""
    private var startOffset: Int = 0
    private var endOffset: Int = 0
    private var tokenStart: Int = 0
    private var tokenEnd: Int = 0
    private var tokenType: IElementType? = null

    override fun start(buffer: CharSequence, startOffset: Int, endOffset: Int, initialState: Int) {
        this.buffer = buffer
        this.startOffset = startOffset
        this.endOffset = endOffset
        this.tokenStart = startOffset
        this.tokenEnd = startOffset
        this.tokenType = null
        advance()
    }

    override fun getState(): Int = 0

    override fun getTokenType(): IElementType? = tokenType

    override fun getTokenStart(): Int = tokenStart

    override fun getTokenEnd(): Int = tokenEnd

    override fun getBufferSequence(): CharSequence = buffer

    override fun getBufferEnd(): Int = endOffset

    override fun advance() {
        if (tokenEnd >= endOffset) {
            tokenStart = endOffset
            tokenEnd = endOffset
            tokenType = null
            return
        }

        tokenStart = tokenEnd
        val c = buffer[tokenStart]

        // Whitespace
        if (c.isWhitespace()) {
            var pos = tokenStart + 1
            while (pos < endOffset && buffer[pos].isWhitespace()) pos++
            tokenEnd = pos
            tokenType = TokenType.WHITE_SPACE
            return
        }

        // Nested block comment: (* ... *)
        if (c == '(' && tokenStart + 1 < endOffset && buffer[tokenStart + 1] == '*') {
            var pos = tokenStart + 2
            var depth = 1
            while (pos < endOffset && depth > 0) {
                if (buffer[pos] == '(' && pos + 1 < endOffset && buffer[pos + 1] == '*') {
                    depth++
                    pos += 2
                } else if (buffer[pos] == '*' && pos + 1 < endOffset && buffer[pos + 1] == ')') {
                    depth--
                    pos += 2
                } else {
                    pos++
                }
            }
            tokenEnd = pos
            tokenType = IsabelleTokenTypes.BLOCK_COMMENT
            return
        }

        // Line comment: -- (Isabelle/Isar comment)
        if (c == '-' && tokenStart + 1 < endOffset && buffer[tokenStart + 1] == '-') {
            var pos = tokenStart + 2
            while (pos < endOffset && buffer[pos] != '\n' && buffer[pos] != '\r') pos++
            tokenEnd = pos
            tokenType = IsabelleTokenTypes.LINE_COMMENT
            return
        }

        // Cartouche: ‹ ... › (nested)
        if (c == '\u2039') {
            var pos = tokenStart + 1
            var depth = 1
            while (pos < endOffset && depth > 0) {
                when (buffer[pos]) {
                    '\u2039' -> depth++
                    '\u203A' -> depth--
                }
                pos++
            }
            tokenEnd = pos
            tokenType = IsabelleTokenTypes.CARTOUCHE
            return
        }

        // Verbatim string: '' ... ''
        if (c == '\'' && tokenStart + 1 < endOffset && buffer[tokenStart + 1] == '\'') {
            var pos = tokenStart + 2
            while (pos < endOffset) {
                if (buffer[pos] == '\'' && pos + 1 < endOffset && buffer[pos + 1] == '\'') {
                    pos += 2
                    break
                }
                pos++
            }
            tokenEnd = pos
            tokenType = IsabelleTokenTypes.STRING
            return
        }

        // Quoted string / inner syntax: "..."
        if (c == '"') {
            var pos = tokenStart + 1
            while (pos < endOffset) {
                val ch = buffer[pos]
                if (ch == '\\' && pos + 1 < endOffset) {
                    pos += 2
                } else if (ch == '"') {
                    pos++
                    break
                } else {
                    pos++
                }
            }
            tokenEnd = pos
            tokenType = IsabelleTokenTypes.STRING
            return
        }

        // Isabelle symbol escape: \<name> or \<^sub>
        if (c == '\\' && tokenStart + 1 < endOffset && buffer[tokenStart + 1] == '<') {
            var pos = tokenStart + 2
            while (pos < endOffset && buffer[pos] != '>' && !buffer[pos].isWhitespace()) {
                pos++
            }
            if (pos < endOffset && buffer[pos] == '>') pos++
            tokenEnd = pos
            tokenType = IsabelleTokenTypes.SYMBOL
            return
        }

        // Schematic variable: ?ident
        if (c == '?' && tokenStart + 1 < endOffset && isIdentStart(buffer[tokenStart + 1])) {
            var pos = tokenStart + 2
            while (pos < endOffset && isIdentPart(buffer[pos])) pos++
            tokenEnd = pos
            tokenType = IsabelleTokenTypes.SCHEMATIC_VAR
            return
        }

        // Identifier or Keyword
        if (isIdentStart(c)) {
            var pos = tokenStart + 1
            while (pos < endOffset && isIdentPart(buffer[pos])) pos++
            tokenEnd = pos
            val word = buffer.subSequence(tokenStart, tokenEnd).toString()
            tokenType = IsabelleTokenTypes.KEYWORDS[word] ?: IsabelleTokenTypes.IDENTIFIER
            return
        }

        // Number
        if (c.isDigit()) {
            var pos = tokenStart + 1
            while (pos < endOffset && (buffer[pos].isDigit() || buffer[pos] == '_')) pos++
            tokenEnd = pos
            tokenType = IsabelleTokenTypes.NUMBER
            return
        }

        // Multi-char operators
        if (c == ':' && tokenStart + 1 < endOffset && buffer[tokenStart + 1] == ':') {
            tokenEnd = tokenStart + 2
            tokenType = IsabelleTokenTypes.DOUBLE_COLON
            return
        }
        if (c == '=' && tokenStart + 1 < endOffset && buffer[tokenStart + 1] == '>') {
            tokenEnd = tokenStart + 2
            tokenType = IsabelleTokenTypes.OPERATOR
            return
        }
        if (c == '=' && tokenStart + 2 < endOffset && buffer[tokenStart + 1] == '=' && buffer[tokenStart + 2] == '>') {
            tokenEnd = tokenStart + 3
            tokenType = IsabelleTokenTypes.OPERATOR
            return
        }
        if (c == '-' && tokenStart + 1 < endOffset && buffer[tokenStart + 1] == '>') {
            tokenEnd = tokenStart + 2
            tokenType = IsabelleTokenTypes.OPERATOR
            return
        }

        // Single-char punctuation & operators
        tokenEnd = tokenStart + 1
        tokenType = when (c) {
            '(' -> IsabelleTokenTypes.LPAREN
            ')' -> IsabelleTokenTypes.RPAREN
            '[' -> IsabelleTokenTypes.LBRACK
            ']' -> IsabelleTokenTypes.RBRACK
            '{' -> IsabelleTokenTypes.LBRACE
            '}' -> IsabelleTokenTypes.RBRACE
            ':' -> IsabelleTokenTypes.COLON
            '=' -> IsabelleTokenTypes.EQUALS
            '.' -> IsabelleTokenTypes.DOT
            ',' -> IsabelleTokenTypes.COMMA
            ';' -> IsabelleTokenTypes.SEMICOLON
            '+', '-', '*', '/', '<', '>', '&', '|', '!', '~', '@', '#', '$', '%', '^', '\\',
            '\u21D2', '\u27F9', '\u2192', '\u2227', '\u2228', '\u2200', '\u2203', '\u22A2',
            '\u27E6', '\u27E7', '\u2264', '\u2265', '\u2260', '\u00AC' -> IsabelleTokenTypes.OPERATOR
            else -> IsabelleTokenTypes.OPERATOR
        }
    }

    private fun isIdentStart(c: Char): Boolean = c.isLetter() || c == '_'

    private fun isIdentPart(c: Char): Boolean = c.isLetterOrDigit() || c == '_' || c == '\''
}
