package com.kavacon.isabelle.highlight

import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.options.colors.AttributesDescriptor
import com.intellij.openapi.options.colors.ColorDescriptor
import com.intellij.openapi.options.colors.ColorSettingsPage
import com.kavacon.isabelle.lang.IsabelleIcons
import javax.swing.Icon

class IsabelleColorSettingsPage : ColorSettingsPage {
    private val descriptors = arrayOf(
        AttributesDescriptor("Keyword", IsabelleHighlighterColors.KEYWORD),
        AttributesDescriptor("String / Inner syntax", IsabelleHighlighterColors.STRING),
        AttributesDescriptor("Cartouche", IsabelleHighlighterColors.CARTOUCHE),
        AttributesDescriptor("Line comment", IsabelleHighlighterColors.LINE_COMMENT),
        AttributesDescriptor("Block comment", IsabelleHighlighterColors.BLOCK_COMMENT),
        AttributesDescriptor("Number", IsabelleHighlighterColors.NUMBER),
        AttributesDescriptor("Identifier", IsabelleHighlighterColors.IDENTIFIER),
        AttributesDescriptor("Schematic variable (?x)", IsabelleHighlighterColors.SCHEMATIC_VAR),
        AttributesDescriptor("Isabelle symbol (\\<...>)", IsabelleHighlighterColors.SYMBOL),
        AttributesDescriptor("Operator", IsabelleHighlighterColors.OPERATOR)
    )

    override fun getIcon(): Icon = IsabelleIcons.FILE
    override fun getHighlighter(): SyntaxHighlighter = IsabelleSyntaxHighlighter()
    override fun getAdditionalHighlightingTagToDescriptorMap(): Map<String, TextAttributesKey>? = null
    override fun getAttributeDescriptors(): Array<AttributesDescriptor> = descriptors
    override fun getColorDescriptors(): Array<ColorDescriptor> = ColorDescriptor.EMPTY_ARRAY
    override fun getDisplayName(): String = "Isabelle/HOL"

    override fun getDemoText(): String = """
        (* Example Isabelle/HOL theory *)
        theory Demo
          imports Main
        begin

        -- Line comment
        definition double :: "nat ⇒ nat" where
          "double n = n + n"

        lemma double_positive:
          fixes x :: nat
          assumes h: "x > 0"
          shows "double x > 0"
        proof -
          have "double x = x + x" by (simp add: double_def)
          with h show ?thesis by simp
        qed

        end
    """.trimIndent()
}
