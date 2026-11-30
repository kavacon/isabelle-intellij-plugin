package com.kavacon.isabelle

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.kavacon.isabelle.symbols.IsabelleSymbolFoldingBuilder
import com.kavacon.isabelle.symbols.IsabelleSymbolTable

class IsabelleSymbolTest : BasePlatformTestCase() {

    fun testSymbolTableSearch() {
        val forallResults = IsabelleSymbolTable.search("forall")
        assertTrue(forallResults.any { it.escape == "\\<forall>" && it.unicode == "∀" })

        val impliesResults = IsabelleSymbolTable.search("implies")
        assertTrue(impliesResults.any { it.escape == "\\<longrightarrow>" && it.unicode == "⟶" })

        val sqResults = IsabelleSymbolTable.search("sqsubseteq")
        assertTrue(sqResults.any { it.escape == "\\<sqsubseteq>" && it.unicode == "⊑" })
    }

    fun testSymbolFoldingRendersUnicodeGlyphs() {
        val code = """
            theory SymDemo imports Main begin
            lemma "(\<forall>x. x = x) \<longrightarrow> True"
              by simp
            definition f :: "nat \<Rightarrow> nat" where "f x = x"
            lemma "A \<sqsubseteq> B \<and> C \<sqcup> D = E \<otimes> F" by simp
            end
        """.trimIndent()

        val file = myFixture.configureByText("SymDemo.thy", code)
        val regions = IsabelleSymbolFoldingBuilder().buildFoldRegions(file, myFixture.editor.document, false)
        val placeholders = regions.map { it.placeholderText }
        assertTrue("Expected ∀ fold region, got $placeholders", placeholders.contains("∀"))
        assertTrue("Expected ⟶ fold region, got $placeholders", placeholders.contains("⟶"))
        assertTrue("Expected ⇒ fold region, got $placeholders", placeholders.contains("⇒"))
        assertTrue("Expected ⊑ fold region, got $placeholders", placeholders.contains("⊑"))
        assertTrue("Expected ⊔ fold region, got $placeholders", placeholders.contains("⊔"))
        assertTrue("Expected ⊗ fold region, got $placeholders", placeholders.contains("⊗"))
    }

    fun testSymbolCompletionSuggestsEscapes() {
        val code = """
            theory CompDemo imports Main begin
            lemma "\<a<caret>"
            end
        """.trimIndent()

        myFixture.configureByText("CompDemo.thy", code)
        val completions = myFixture.completeBasic()
        assertNotNull("Expected completion popup for multiple matches", completions)
        val lookupStrings = completions!!.map { it.lookupString }
        assertTrue("Expected \\<and> in $lookupStrings", lookupStrings.contains("\\<and>"))
        assertTrue("Expected \\<alpha> in $lookupStrings", lookupStrings.contains("\\<alpha>"))
    }
}
