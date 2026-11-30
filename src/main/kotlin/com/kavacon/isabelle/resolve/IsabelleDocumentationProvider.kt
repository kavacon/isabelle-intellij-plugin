package com.kavacon.isabelle.resolve

import com.intellij.lang.documentation.AbstractDocumentationProvider
import com.intellij.openapi.util.text.HtmlBuilder
import com.intellij.openapi.util.text.HtmlChunk
import com.intellij.psi.PsiElement
import com.kavacon.isabelle.lang.IsabelleDeclarationElement

class IsabelleDocumentationProvider : AbstractDocumentationProvider() {
    override fun generateDoc(element: PsiElement?, originalElement: PsiElement?): String? {
        val decl = element as? IsabelleDeclarationElement ?: return null
        val kind = decl.getKindLabel()
        val name = decl.name ?: "<unnamed>"
        val fileName = decl.containingFile?.name ?: ""
        val snippet = decl.text.trim().take(400)

        return HtmlBuilder()
            .append(HtmlChunk.tag("b").addText("$kind $name"))
            .append(HtmlChunk.text(" ($fileName)"))
            .append(HtmlChunk.br())
            .append(HtmlChunk.tag("pre").addText(snippet))
            .toString()
    }

    override fun getQuickNavigateInfo(element: PsiElement?, originalElement: PsiElement?): String? {
        val decl = element as? IsabelleDeclarationElement ?: return null
        return "${decl.getKindLabel()} ${decl.name ?: "<unnamed>"} (${decl.containingFile?.name ?: ""})"
    }
}
