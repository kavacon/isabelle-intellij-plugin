package com.kavacon.isabelle.highlight

import com.intellij.lexer.Lexer
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.editor.colors.TextAttributesKey.createTextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import com.kavacon.isabelle.lang.IsabelleLexer
import com.kavacon.isabelle.lang.IsabelleTokenTypes

object IsabelleHighlighterColors {
    val KEYWORD: TextAttributesKey = createTextAttributesKey("ISABELLE_KEYWORD", DefaultLanguageHighlighterColors.KEYWORD)
    val STRING: TextAttributesKey = createTextAttributesKey("ISABELLE_STRING", DefaultLanguageHighlighterColors.STRING)
    val CARTOUCHE: TextAttributesKey = createTextAttributesKey("ISABELLE_CARTOUCHE", DefaultLanguageHighlighterColors.STRING)
    val LINE_COMMENT: TextAttributesKey = createTextAttributesKey("ISABELLE_LINE_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT)
    val BLOCK_COMMENT: TextAttributesKey = createTextAttributesKey("ISABELLE_BLOCK_COMMENT", DefaultLanguageHighlighterColors.BLOCK_COMMENT)
    val NUMBER: TextAttributesKey = createTextAttributesKey("ISABELLE_NUMBER", DefaultLanguageHighlighterColors.NUMBER)
    val IDENTIFIER: TextAttributesKey = createTextAttributesKey("ISABELLE_IDENTIFIER", DefaultLanguageHighlighterColors.IDENTIFIER)
    val SCHEMATIC_VAR: TextAttributesKey = createTextAttributesKey("ISABELLE_SCHEMATIC_VAR", DefaultLanguageHighlighterColors.INSTANCE_FIELD)
    val SYMBOL: TextAttributesKey = createTextAttributesKey("ISABELLE_SYMBOL", DefaultLanguageHighlighterColors.VALID_STRING_ESCAPE)
    val OPERATOR: TextAttributesKey = createTextAttributesKey("ISABELLE_OPERATOR", DefaultLanguageHighlighterColors.OPERATION_SIGN)
    val PARENTHESES: TextAttributesKey = createTextAttributesKey("ISABELLE_PARENTHESES", DefaultLanguageHighlighterColors.PARENTHESES)
    val BRACKETS: TextAttributesKey = createTextAttributesKey("ISABELLE_BRACKETS", DefaultLanguageHighlighterColors.BRACKETS)
    val BRACES: TextAttributesKey = createTextAttributesKey("ISABELLE_BRACES", DefaultLanguageHighlighterColors.BRACES)
    val BAD_CHARACTER: TextAttributesKey = createTextAttributesKey("ISABELLE_BAD_CHARACTER", HighlighterColors.BAD_CHARACTER)
}

class IsabelleSyntaxHighlighter : SyntaxHighlighterBase() {
    override fun getHighlightingLexer(): Lexer = IsabelleLexer()

    override fun getTokenHighlights(tokenType: IElementType): Array<TextAttributesKey> {
        return when {
            IsabelleTokenTypes.KEYWORD_SET.contains(tokenType) -> arrayOf(IsabelleHighlighterColors.KEYWORD)
            tokenType == IsabelleTokenTypes.STRING -> arrayOf(IsabelleHighlighterColors.STRING)
            tokenType == IsabelleTokenTypes.CARTOUCHE -> arrayOf(IsabelleHighlighterColors.CARTOUCHE)
            tokenType == IsabelleTokenTypes.LINE_COMMENT -> arrayOf(IsabelleHighlighterColors.LINE_COMMENT)
            tokenType == IsabelleTokenTypes.BLOCK_COMMENT -> arrayOf(IsabelleHighlighterColors.BLOCK_COMMENT)
            tokenType == IsabelleTokenTypes.NUMBER -> arrayOf(IsabelleHighlighterColors.NUMBER)
            tokenType == IsabelleTokenTypes.IDENTIFIER -> arrayOf(IsabelleHighlighterColors.IDENTIFIER)
            tokenType == IsabelleTokenTypes.SCHEMATIC_VAR -> arrayOf(IsabelleHighlighterColors.SCHEMATIC_VAR)
            tokenType == IsabelleTokenTypes.SYMBOL -> arrayOf(IsabelleHighlighterColors.SYMBOL)
            tokenType == IsabelleTokenTypes.OPERATOR ||
                tokenType == IsabelleTokenTypes.EQUALS ||
                tokenType == IsabelleTokenTypes.DOUBLE_COLON ||
                tokenType == IsabelleTokenTypes.COLON -> arrayOf(IsabelleHighlighterColors.OPERATOR)
            tokenType == IsabelleTokenTypes.LPAREN || tokenType == IsabelleTokenTypes.RPAREN ->
                arrayOf(IsabelleHighlighterColors.PARENTHESES)
            tokenType == IsabelleTokenTypes.LBRACK || tokenType == IsabelleTokenTypes.RBRACK ->
                arrayOf(IsabelleHighlighterColors.BRACKETS)
            tokenType == IsabelleTokenTypes.LBRACE || tokenType == IsabelleTokenTypes.RBRACE ->
                arrayOf(IsabelleHighlighterColors.BRACES)
            tokenType == TokenType.BAD_CHARACTER -> arrayOf(IsabelleHighlighterColors.BAD_CHARACTER)
            else -> TextAttributesKey.EMPTY_ARRAY
        }
    }
}

class IsabelleSyntaxHighlighterFactory : SyntaxHighlighterFactory() {
    override fun getSyntaxHighlighter(project: Project?, virtualFile: VirtualFile?): SyntaxHighlighter =
        IsabelleSyntaxHighlighter()
}
