package com.kavacon.isabelle

import com.kavacon.isabelle.backend.IsabelleServerProtocol
import com.kavacon.isabelle.proof.IsabelleCommandIndexer
import com.kavacon.isabelle.proof.LocalIsarAnalyzerBackend
import com.kavacon.isabelle.proof.ProofStepStatus
import com.kavacon.isabelle.symbols.IsabelleSymbolTable
import org.junit.Assert.*
import org.junit.Test

class IsabelleProofSteppingTest {

    private val sampleTheory = """
        theory Sample imports Main begin

        lemma add_zero:
          fixes n :: nat
          assumes "n >= 0"
          shows "n + 0 = n"
        proof -
          have "n + 0 = n" by simp
          thus ?thesis by simp
        qed

        lemma incomplete: "True"
          sorry

        end
    """.trimIndent()

    @Test
    fun `indexes steppable commands in order`() {
        val commands = IsabelleCommandIndexer.index(sampleTheory)
        val keywords = commands.map { it.keyword }
        assertTrue(keywords.contains("theory"))
        assertTrue(keywords.contains("lemma"))
        assertTrue(keywords.contains("proof"))
        assertTrue(keywords.contains("have"))
        assertTrue(keywords.contains("qed"))
        assertTrue(keywords.contains("sorry"))
        assertEquals("theory", keywords.first())
        assertEquals("end", keywords.last())
    }

    @Test
    fun `tracks subgoals, fixes, qed completion, and sorry warnings`() {
        val commands = IsabelleCommandIndexer.index(sampleTheory)
        val backend = LocalIsarAnalyzerBackend()

        val results = backend.evaluateUpTo("Sample", commands, commands.lastIndex)
        assertEquals(commands.size, results.size)

        val lemmaResult = results.first { it.command.keyword == "lemma" }
        assertEquals(ProofStepStatus.VERIFIED, lemmaResult.status)
        assertEquals(1, lemmaResult.goals.size)
        assertEquals("n + 0 = n", lemmaResult.goals[0].statement)
        assertTrue(lemmaResult.goals[0].fixedVariables.contains("n"))

        val qedResult = results.first { it.command.keyword == "qed" }
        assertEquals(ProofStepStatus.VERIFIED, qedResult.status)
        assertTrue(qedResult.goals.isEmpty())
        assertTrue(qedResult.summary.contains("No subgoals"))

        val sorryResult = results.first { it.command.keyword == "sorry" }
        assertEquals(ProofStepStatus.SORRY, sorryResult.status)
        assertTrue(sorryResult.diagnostics.isNotEmpty())
    }

    @Test
    fun `flags uncompleted subgoals as errors on qed`() {
        val failedTheory = """
            theory FailDemo imports Main begin
            lemma broken: "True"
            proof -
              have "False"
            qed
            end
        """.trimIndent()
        val backend = LocalIsarAnalyzerBackend()
        val failedCmds = IsabelleCommandIndexer.index(failedTheory)
        val failedResults = backend.evaluateUpTo("FailDemo", failedCmds, failedCmds.lastIndex)
        val failedQed = failedResults.first { it.command.keyword == "qed" }
        assertEquals(ProofStepStatus.ERROR, failedQed.status)
        assertTrue(failedQed.goals.isNotEmpty())
        assertTrue(failedQed.diagnostics.any { it.message.contains("uncompleted subgoal") })
    }

    @Test
    fun `renders isabelle symbol escapes to unicode for proof state`() {
        val raw = "\\<forall>x. x \\<in> A \\<longrightarrow> P x"
        assertEquals("∀x. x ∈ A ⟶ P x", IsabelleSymbolTable.renderUnicode(raw))
    }

    @Test
    fun `parses and formats isabelle server protocol lines`() {
        val formatted = IsabelleServerProtocol.formatCommand("session_start", mapOf("session" to "HOL"))
        assertEquals("session_start {\"session\":\"HOL\"}", formatted)

        val okMsg = IsabelleServerProtocol.parseLine("OK {\"isabelle_id\":\"Isabelle2024\"}")
        assertTrue(okMsg is IsabelleServerProtocol.ServerMessage.Ok)

        val finishedMsg = IsabelleServerProtocol.parseLine("FINISHED {\"ok\":true}")
        assertTrue(finishedMsg is IsabelleServerProtocol.ServerMessage.Finished)

        val failedMsg = IsabelleServerProtocol.parseLine("FAILED {\"message\":\"Undefined fact\"}")
        assertTrue(failedMsg is IsabelleServerProtocol.ServerMessage.Failed)
    }
}
