package com.kavacon.isabelle.lang

import com.intellij.lang.ASTNode
import com.intellij.lang.ParserDefinition
import com.intellij.lang.PsiParser
import com.intellij.lexer.Lexer
import com.intellij.openapi.project.Project
import com.intellij.psi.FileViewProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.tree.IFileElementType
import com.intellij.psi.tree.TokenSet

class IsabelleParserDefinition : ParserDefinition {
    companion object {
        val FILE = IFileElementType(IsabelleLanguage)
    }

    override fun createLexer(project: Project?): Lexer = IsabelleLexer()

    override fun createParser(project: Project?): PsiParser = IsabelleParser()

    override fun getFileNodeType(): IFileElementType = FILE

    override fun getCommentTokens(): TokenSet = IsabelleTokenTypes.COMMENT_SET

    override fun getStringLiteralElements(): TokenSet = IsabelleTokenTypes.STRING_SET

    override fun createElement(node: ASTNode): PsiElement {
        return when (node.elementType) {
            IsabelleTokenTypes.THEORY_DECL -> IsabelleTheoryDecl(node)
            IsabelleTokenTypes.LEMMA_DECL -> IsabelleLemmaDecl(node)
            IsabelleTokenTypes.DEFINITION_DECL -> IsabelleDefinitionDecl(node)
            IsabelleTokenTypes.FIX_DECL -> IsabelleFixDecl(node)
            IsabelleTokenTypes.ASSUME_DECL -> IsabelleAssumeDecl(node)
            IsabelleTokenTypes.HAVE_DECL -> IsabelleHaveDecl(node)
            IsabelleTokenTypes.PROOF_BLOCK -> IsabelleProofBlock(node)
            IsabelleTokenTypes.PROOF_STEP -> IsabelleProofStep(node)
            IsabelleTokenTypes.IMPORT_CLAUSE -> IsabelleImportClause(node)
            IsabelleTokenTypes.IDENTIFIER_REF -> IsabelleReferenceElement(node)
            IsabelleTokenTypes.INNER_SYNTAX -> IsabelleInnerSyntaxElement(node)
            else -> IsabellePsiElement(node)
        }
    }

    override fun createFile(viewProvider: FileViewProvider): PsiFile = IsabelleFile(viewProvider)
}
