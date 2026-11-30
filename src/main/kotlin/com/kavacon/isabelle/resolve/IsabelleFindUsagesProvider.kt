package com.kavacon.isabelle.resolve

import com.intellij.lang.cacheBuilder.DefaultWordsScanner
import com.intellij.lang.cacheBuilder.WordsScanner
import com.intellij.lang.findUsages.FindUsagesProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.tree.TokenSet
import com.kavacon.isabelle.lang.IsabelleDeclarationElement
import com.kavacon.isabelle.lang.IsabelleLexer
import com.kavacon.isabelle.lang.IsabelleTokenTypes

class IsabelleFindUsagesProvider : FindUsagesProvider {
    override fun getWordsScanner(): WordsScanner = DefaultWordsScanner(
        IsabelleLexer(),
        TokenSet.create(IsabelleTokenTypes.IDENTIFIER, IsabelleTokenTypes.SCHEMATIC_VAR),
        IsabelleTokenTypes.COMMENT_SET,
        IsabelleTokenTypes.STRING_SET
    )

    override fun canFindUsagesFor(psiElement: PsiElement): Boolean =
        psiElement is IsabelleDeclarationElement

    override fun getHelpId(psiElement: PsiElement): String? = null

    override fun getType(element: PsiElement): String =
        if (element is IsabelleDeclarationElement) element.getKindLabel() else "symbol"

    override fun getDescriptiveName(element: PsiElement): String =
        (element as? IsabelleDeclarationElement)?.name ?: element.text

    override fun getNodeText(element: PsiElement, useFullName: Boolean): String =
        getDescriptiveName(element)
}
