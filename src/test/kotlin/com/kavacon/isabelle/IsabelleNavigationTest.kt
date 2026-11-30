package com.kavacon.isabelle

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.kavacon.isabelle.lang.IsabelleDefinitionDecl
import com.kavacon.isabelle.lang.IsabelleFile
import com.kavacon.isabelle.lang.IsabelleFixDecl
import com.kavacon.isabelle.lang.IsabelleLemmaDecl

class IsabelleNavigationTest : BasePlatformTestCase() {

    fun testGoToLocalFixAndDefinitionInInnerSyntax() {
        val code = """
            theory Demo imports Main begin
            definition double :: "nat => nat" where
              "double n = n + n"

            lemma double_pos:
              fixes x :: nat
              shows "dou<caret>ble x > 0"
              by (simp add: double_def)
            end
        """.trimIndent()

        myFixture.configureByText("Demo.thy", code)
        val ref = myFixture.file.findReferenceAt(myFixture.caretOffset)
        assertNotNull("Expected reference at caret inside inner syntax", ref)
        val resolved = ref!!.resolve()
        assertTrue("Expected IsabelleDefinitionDecl, got $resolved", resolved is IsabelleDefinitionDecl)
        assertEquals("double", (resolved as IsabelleDefinitionDecl).name)
    }

    fun testGoToLocalFixVariable() {
        val code = """
            theory Demo imports Main begin
            lemma id_eq:
              fixes myVar :: nat
              shows "my<caret>Var = myVar"
              by simp
            end
        """.trimIndent()

        myFixture.configureByText("Demo.thy", code)
        val ref = myFixture.file.findReferenceAt(myFixture.caretOffset)
        assertNotNull(ref)
        val resolved = ref!!.resolve()
        assertTrue("Expected IsabelleFixDecl, got $resolved", resolved is IsabelleFixDecl)
        assertEquals("myVar", (resolved as IsabelleFixDecl).name)
    }

    fun testGoToDefinitionViaDefSuffix() {
        val code = """
            theory Demo imports Main begin
            definition helper :: "nat => nat" where
              "helper n = n"

            lemma use_helper:
              shows "helper 1 = 1"
              by (simp add: helper<caret>_def)
            end
        """.trimIndent()

        myFixture.configureByText("Demo.thy", code)
        val ref = myFixture.file.findReferenceAt(myFixture.caretOffset)
        assertNotNull(ref)
        val resolved = ref!!.resolve()
        assertTrue(resolved is IsabelleDefinitionDecl)
        assertEquals("helper", (resolved as IsabelleDefinitionDecl).name)
    }

    fun testCrossFileLemmaResolution() {
        myFixture.addFileToProject(
            "Base.thy",
            """
            theory Base imports Main begin
            lemma base_thm: "True" by simp
            end
            """.trimIndent()
        )
        myFixture.configureByText(
            "Derived.thy",
            """
            theory Derived imports Base begin
            lemma derived_thm: "True"
              by (rule base_<caret>thm)
            end
            """.trimIndent()
        )

        val file = myFixture.file as IsabelleFile
        assertEquals("Derived", file.getTheoryDeclaration()?.name)

        val ref = myFixture.file.findReferenceAt(myFixture.caretOffset)
        assertNotNull(ref)
        val resolved = ref!!.resolve()
        assertTrue("Expected IsabelleLemmaDecl from Base.thy, got $resolved", resolved is IsabelleLemmaDecl)
        assertEquals("base_thm", (resolved as IsabelleLemmaDecl).name)
    }
}
