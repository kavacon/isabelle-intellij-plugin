package com.kavacon.isabelle.highlight

import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.util.PsiTreeUtil
import com.kavacon.isabelle.lang.*

/**
 * Provides real-time inline linting in `.thy` files for:
 * - Unclosed block comments, cartouches, and string literals
 * - Missing `begin` or `end` in theory blocks
 * - `proof` blocks missing `qed` / `done` / `sorry` / `oops`
 * - `lemma` / `theorem` declarations missing a proof
 * - Warnings on `sorry` and `oops`
 */
class IsabelleAnnotator : Annotator {
    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        if (element !is IsabelleFile) return

        checkTokens(element, holder)
        checkTheoryStructure(element, holder)
        checkProofBlocks(element, holder)
        checkLemmasHaveProofs(element, holder)
    }

    private fun checkTokens(file: IsabelleFile, holder: AnnotationHolder) {
        val lexer = IsabelleLexer()
        val text = file.text
        lexer.start(text, 0, text.length, 0)

        while (lexer.tokenType != null) {
            val type = lexer.tokenType
            val start = lexer.tokenStart
            val end = lexer.tokenEnd
            val tokenText = text.substring(start, end)
            val range = TextRange(start, end)

            when (type) {
                IsabelleTokenTypes.BLOCK_COMMENT -> {
                    if (!tokenText.endsWith("*)") || tokenText.length < 4) {
                        holder.newAnnotation(HighlightSeverity.ERROR, "Unclosed block comment '(* ... *)'")
                            .range(range)
                            .create()
                    }
                }
                IsabelleTokenTypes.CARTOUCHE -> {
                    val opens = tokenText.count { it == '\u2039' }
                    val closes = tokenText.count { it == '\u203A' }
                    if (opens > closes || !tokenText.endsWith("\u203A")) {
                        holder.newAnnotation(HighlightSeverity.ERROR, "Unclosed cartouche '‹ ... ›'")
                            .range(range)
                            .create()
                    }
                }
                IsabelleTokenTypes.STRING -> {
                    val closed = if (tokenText.startsWith("''")) {
                        tokenText.length >= 4 && tokenText.endsWith("''")
                    } else {
                        tokenText.length >= 2 && tokenText.endsWith("\"")
                    }
                    if (!closed) {
                        holder.newAnnotation(HighlightSeverity.ERROR, "Unclosed string literal")
                            .range(range)
                            .create()
                    }
                }
                IsabelleTokenTypes.SORRY -> {
                    holder.newAnnotation(HighlightSeverity.WARNING, "Proof uses 'sorry' (incomplete proof)")
                        .range(range)
                        .create()
                }
                IsabelleTokenTypes.OOPS -> {
                    holder.newAnnotation(HighlightSeverity.WARNING, "Proof abandoned with 'oops'")
                        .range(range)
                        .create()
                }
            }
            lexer.advance()
        }
    }

    private fun checkTheoryStructure(file: IsabelleFile, holder: AnnotationHolder) {
        val theoryDecl = file.getTheoryDeclaration() ?: return
        val hasBegin = theoryDecl.node.findChildByType(IsabelleTokenTypes.BEGIN) != null
        if (!hasBegin) {
            val anchor = theoryDecl.nameIdentifier?.textRange ?: theoryDecl.firstChild?.textRange ?: theoryDecl.textRange
            holder.newAnnotation(HighlightSeverity.ERROR, "Theory header is missing 'begin'")
                .range(anchor)
                .create()
        }

        val hasEnd = file.node.getChildren(null).any { it.elementType == IsabelleTokenTypes.END }
        if (hasBegin && !hasEnd) {
            val endOffset = file.textLength
            val range = if (endOffset > 0) TextRange(endOffset - 1, endOffset) else TextRange(0, 0)
            holder.newAnnotation(HighlightSeverity.ERROR, "Theory is missing closing 'end'")
                .range(range)
                .create()
        }
    }

    private fun checkProofBlocks(file: IsabelleFile, holder: AnnotationHolder) {
        val proofBlocks = PsiTreeUtil.findChildrenOfType(file, IsabelleProofBlock::class.java)
        for (block in proofBlocks) {
            val steps = PsiTreeUtil.getChildrenOfTypeAsList(block, IsabelleProofStep::class.java)
            val hasClosing = steps.any { step ->
                val firstType = step.node.firstChildNode?.elementType
                firstType == IsabelleTokenTypes.QED ||
                    firstType == IsabelleTokenTypes.DONE ||
                    firstType == IsabelleTokenTypes.SORRY ||
                    firstType == IsabelleTokenTypes.OOPS
            }
            if (!hasClosing) {
                val anchor = block.node.firstChildNode?.textRange ?: block.textRange
                holder.newAnnotation(HighlightSeverity.ERROR, "Unclosed proof block: missing 'qed' or 'done'")
                    .range(anchor)
                    .create()
            }
        }
    }

    private fun checkLemmasHaveProofs(file: IsabelleFile, holder: AnnotationHolder) {
        val children = file.children
        for (i in children.indices) {
            val child = children[i]
            if (child is IsabelleLemmaDecl) {
                var foundProof = false
                var j = i + 1
                while (j < children.size) {
                    val next = children[j]
                    if (next is IsabelleProofBlock || next is IsabelleProofStep) {
                        foundProof = true
                        break
                    }
                    if (next is IsabelleLemmaDecl || next is IsabelleDefinitionDecl || next is IsabelleTheoryDecl) {
                        break
                    }
                    j++
                }
                if (!foundProof) {
                    val anchor = child.nameIdentifier?.textRange ?: child.firstChild?.textRange ?: child.textRange
                    holder.newAnnotation(
                        HighlightSeverity.ERROR,
                        "Lemma/theorem is missing a proof ('proof ... qed', 'by ...', or 'sorry')"
                    )
                        .range(anchor)
                        .create()
                }
            }
        }
    }
}
