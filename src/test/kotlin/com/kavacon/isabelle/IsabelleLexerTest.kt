package com.kavacon.isabelle

import com.intellij.psi.tree.IElementType
import com.kavacon.isabelle.lang.IsabelleLexer
import com.kavacon.isabelle.lang.IsabelleTokenTypes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IsabelleLexerTest {
    private fun lex(input: String): List<Pair<IElementType, String>> {
        val lexer = IsabelleLexer()
        lexer.start(input, 0, input.length, 0)
        val tokens = mutableListOf<Pair<IElementType, String>>()
        while (lexer.tokenType != null) {
            tokens += lexer.tokenType!! to input.substring(lexer.tokenStart, lexer.tokenEnd)
            lexer.advance()
        }
        return tokens
    }

    @Test
    fun `lexes nested block comments and line comments`() {
        val tokens = lex("(* outer (* inner *) still comment *) -- line\ntheory")
        val nonWs = tokens.filter { it.second.isNotBlank() }
        assertEquals(IsabelleTokenTypes.BLOCK_COMMENT, nonWs[0].first)
        assertEquals("(* outer (* inner *) still comment *)", nonWs[0].second)
        assertEquals(IsabelleTokenTypes.LINE_COMMENT, nonWs[1].first)
        assertEquals(IsabelleTokenTypes.THEORY, nonWs[2].first)
    }

    @Test
    fun `lexes nested cartouches and schematic variables`() {
        val tokens = lex("have ‹x = ‹nested›› ?thesis")
        val nonWs = tokens.filter { it.second.isNotBlank() }
        assertEquals(IsabelleTokenTypes.HAVE, nonWs[0].first)
        assertEquals(IsabelleTokenTypes.CARTOUCHE, nonWs[1].first)
        assertEquals("‹x = ‹nested››", nonWs[1].second)
        assertEquals(IsabelleTokenTypes.SCHEMATIC_VAR, nonWs[2].first)
        assertEquals("?thesis", nonWs[2].second)
    }

    @Test
    fun `lexes isabelle symbol escapes`() {
        val tokens = lex("\\<forall> x. x \\<longrightarrow> x")
        assertTrue(tokens.any { it.first == IsabelleTokenTypes.SYMBOL && it.second == "\\<forall>" })
        assertTrue(tokens.any { it.first == IsabelleTokenTypes.SYMBOL && it.second == "\\<longrightarrow>" })
    }
}
