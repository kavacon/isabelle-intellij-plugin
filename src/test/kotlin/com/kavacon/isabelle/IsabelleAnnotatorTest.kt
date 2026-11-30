package com.kavacon.isabelle

import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class IsabelleAnnotatorTest : BasePlatformTestCase() {

    fun testValidTheoryHasNoErrors() {
        val code = """
            theory Valid imports Main begin
            lemma ok: "True"
            proof -
              show ?thesis by simp
            qed
            end
        """.trimIndent()

        myFixture.configureByText("Valid.thy", code)
        val highlights = myFixture.doHighlighting(HighlightSeverity.WARNING)
        assertTrue("Expected no warnings/errors, got: ${highlights.map { it.description }}", highlights.isEmpty())
    }

    fun testFlagsMissingEndAndUnclosedProof() {
        val code = """
            theory Broken imports Main begin
            lemma unclosed: "True"
            proof -
              have "True" by simp
        """.trimIndent()

        myFixture.configureByText("Broken.thy", code)
        val errors = myFixture.doHighlighting(HighlightSeverity.ERROR).map { it.description }
        assertTrue("Expected unclosed proof error in $errors", errors.any { it.contains("Unclosed proof block") })
        assertTrue("Expected missing end error in $errors", errors.any { it.contains("missing closing 'end'") })
    }

    fun testFlagsLemmaMissingProofAndWarnsOnSorry() {
        val code = """
            theory MissingProof imports Main begin
            lemma no_proof: "True"
            lemma uses_sorry: "False"
              sorry
            end
        """.trimIndent()

        myFixture.configureByText("MissingProof.thy", code)
        val errors = myFixture.doHighlighting(HighlightSeverity.ERROR).map { it.description }
        val warnings = myFixture.doHighlighting(HighlightSeverity.WARNING).map { it.description }
        assertTrue("Expected missing proof error in $errors", errors.any { it.contains("missing a proof") })
        assertTrue("Expected sorry warning in $warnings", warnings.any { it.contains("sorry") })
    }
}
