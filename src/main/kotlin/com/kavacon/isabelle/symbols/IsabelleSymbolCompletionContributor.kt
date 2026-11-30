package com.kavacon.isabelle.symbols

import com.intellij.codeInsight.completion.*
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.patterns.PlatformPatterns
import com.intellij.util.ProcessingContext
import com.kavacon.isabelle.lang.IsabelleIcons
import com.kavacon.isabelle.lang.IsabelleLanguage

/**
 * Provides symbol discovery and completion for Isabelle `\<...>` escapes
 * when typing `\` or `\<` in `.thy` files (including inside `"..."` and `‹...›`).
 */
class IsabelleSymbolCompletionContributor : CompletionContributor() {
    init {
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement().withLanguage(IsabelleLanguage),
            object : CompletionProvider<CompletionParameters>() {
                override fun addCompletions(
                    parameters: CompletionParameters,
                    context: ProcessingContext,
                    result: CompletionResultSet
                ) {
                    val docText = parameters.editor.document.charsSequence
                    val offset = parameters.offset
                    val lineStart = docText.lastIndexOf('\n', (offset - 1).coerceAtLeast(0)) + 1
                    val prefixBeforeCaret = docText.subSequence(lineStart, offset).toString()

                    val slashIdx = prefixBeforeCaret.lastIndexOf('\\')
                    if (slashIdx < 0) return

                    val typedPrefix = prefixBeforeCaret.substring(slashIdx)
                    // Trigger when typing `\` or `\<...` without spaces
                    if (typedPrefix.contains(' ') || typedPrefix.contains('\t')) return

                    val customResult = result.withPrefixMatcher(typedPrefix)
                    val query = typedPrefix.removePrefix("\\<").removePrefix("\\")
                    for (sym in IsabelleSymbolTable.search(query)) {
                        customResult.addElement(
                            LookupElementBuilder.create(sym.escape)
                                .withPresentableText("${sym.unicode}  ${sym.escape}")
                                .withTypeText(sym.description, true)
                                .withIcon(IsabelleIcons.FILE)
                                .withLookupString(sym.unicode)
                                .withLookupString(sym.description)
                                .let { builder ->
                                    var b = builder
                                    for (alias in sym.aliases) {
                                        b = b.withLookupString(alias)
                                    }
                                    b
                                }
                        )
                    }
                }
            }
        )
    }
}
