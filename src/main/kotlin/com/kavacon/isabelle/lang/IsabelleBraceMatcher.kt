package com.kavacon.isabelle.lang

import com.intellij.lang.BracePair
import com.intellij.lang.PairedBraceMatcher
import com.intellij.psi.PsiFile
import com.intellij.psi.tree.IElementType

class IsabelleBraceMatcher : PairedBraceMatcher {
    private val pairs = arrayOf(
        BracePair(IsabelleTokenTypes.LPAREN, IsabelleTokenTypes.RPAREN, false),
        BracePair(IsabelleTokenTypes.LBRACK, IsabelleTokenTypes.RBRACK, false),
        BracePair(IsabelleTokenTypes.LBRACE, IsabelleTokenTypes.RBRACE, true)
    )

    override fun getPairs(): Array<BracePair> = pairs

    override fun isPairedBracesAllowedBeforeType(lbraceType: IElementType, contextType: IElementType?): Boolean = true

    override fun getCodeConstructStart(file: PsiFile, openingBraceOffset: Int): Int = openingBraceOffset
}
