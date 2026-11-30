package com.kavacon.isabelle.symbols

import com.intellij.lang.ASTNode
import com.intellij.lang.folding.FoldingBuilderEx
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement

/**
 * Visually renders Isabelle `\<name>` escape sequences (both in outer syntax
 * and inside `"..."` / `‹...›` formulas) as mathematical Unicode symbols
 * without mutating the underlying `.thy` source file.
 */
class IsabelleSymbolFoldingBuilder : FoldingBuilderEx(), DumbAware {
    private val escapeRegex = Regex("""\\<[A-Za-z0-9_^]+>""")

    override fun buildFoldRegions(root: PsiElement, document: Document, quick: Boolean): Array<FoldingDescriptor> {
        val text = document.charsSequence
        val descriptors = mutableListOf<FoldingDescriptor>()
        for (match in escapeRegex.findAll(text)) {
            val escape = match.value
            val unicode = IsabelleSymbolTable.ESCAPE_TO_UNICODE[escape] ?: continue
            val range = TextRange(match.range.first, match.range.last + 1)
            val targetNode = root.findElementAt(match.range.first)?.node ?: root.node
            descriptors += FoldingDescriptor(targetNode, range, null, unicode)
        }
        return descriptors.toTypedArray()
    }

    override fun getPlaceholderText(node: ASTNode): String = "..."

    override fun isCollapsedByDefault(node: ASTNode): Boolean = true

    override fun isCollapsedByDefault(descriptor: FoldingDescriptor): Boolean = true
}
