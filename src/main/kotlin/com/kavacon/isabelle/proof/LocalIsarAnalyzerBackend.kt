package com.kavacon.isabelle.proof

/**
 * Evaluates Isabelle theory commands up to a target step index.
 * Implementations may delegate to a live `isabelle server` process or
 * provide structural Isar analysis when offline.
 */
interface IsabelleProofBackend {
    val name: String
    fun evaluateUpTo(
        theoryName: String,
        commands: List<IsabelleCommandSpan>,
        targetIndex: Int
    ): List<ProofStepResult>
}

/**
 * Offline structural Isar analyzer that tracks theorem goals, local fixes,
 * assumptions, subproof depth, and `sorry`/`oops` markers so stepping and
 * proof outcome inspection work immediately even without an Isabelle daemon.
 */
class LocalIsarAnalyzerBackend : IsabelleProofBackend {
    override val name: String = "Local Isar Analyzer"

    private val quotedFormulaRegex = Regex("\"([^\"]*)\"|‹([^›]*)›")

    override fun evaluateUpTo(
        theoryName: String,
        commands: List<IsabelleCommandSpan>,
        targetIndex: Int
    ): List<ProofStepResult> {
        if (commands.isEmpty() || targetIndex < 0) return emptyList()

        val limit = targetIndex.coerceAtMost(commands.lastIndex)
        val results = mutableListOf<ProofStepResult>()

        var currentGoal: String? = null
        val fixedVars = mutableListOf<String>()
        val assumptions = mutableListOf<String>()
        val pendingHaveGoals = mutableListOf<String>()
        var proofDepth = 0

        for (i in 0..limit) {
            val cmd = commands[i]
            val kw = cmd.keyword
            var status = ProofStepStatus.VERIFIED
            val diagnostics = mutableListOf<ProofDiagnostic>()
            val summary: String

            when (kw) {
                "theory" -> {
                    summary = "Theory header initialized"
                }
                "definition", "fun", "function", "primrec", "datatype", "abbreviation", "type_synonym" -> {
                    summary = "Declared $kw"
                }
                "lemma", "theorem", "corollary", "proposition", "schematic_goal" -> {
                    if (currentGoal != null || pendingHaveGoals.isNotEmpty()) {
                        status = ProofStepStatus.ERROR
                        diagnostics += ProofDiagnostic(
                            DiagnosticSeverity.ERROR,
                            cmd.startLine,
                            "Previous proof was not completed before starting '$kw'"
                        )
                    }
                    fixedVars.clear()
                    assumptions.clear()
                    pendingHaveGoals.clear()
                    val formulas = extractFormulas(cmd.text)
                    currentGoal = formulas.lastOrNull() ?: cmd.text.lines().firstOrNull().orEmpty()
                    extractFixesFromHeader(cmd.text, fixedVars)
                    extractAssumesFromHeader(cmd.text, assumptions)
                    summary = "Goal opened: ${currentGoal.take(80)}"
                }
                "proof" -> {
                    proofDepth++
                    summary = "Entered Isar proof block (depth $proofDepth)"
                }
                "fix", "fixes" -> {
                    val vars = cmd.text.removePrefix(kw).trim().split(Regex("\\s+"))
                        .takeWhile { it != "::" && it != "and" }
                        .filter { it.isNotBlank() }
                    fixedVars += vars
                    summary = "Fixed variable(s): ${vars.joinToString(", ")}"
                }
                "assume", "assumes", "presume" -> {
                    val formulas = extractFormulas(cmd.text)
                    assumptions += if (formulas.isNotEmpty()) formulas else listOf(cmd.text)
                    summary = "Assumed ${assumptions.lastOrNull().orEmpty().take(60)}"
                }
                "have", "obtain", "consider" -> {
                    val formulas = extractFormulas(cmd.text)
                    val stmt = formulas.lastOrNull() ?: cmd.text
                    pendingHaveGoals += stmt
                    summary = "Subgoal: ${stmt.take(60)}"
                }
                "show", "thus", "hence" -> {
                    val formulas = extractFormulas(cmd.text)
                    val stmt = formulas.lastOrNull() ?: cmd.text
                    summary = "Showing: ${stmt.take(60)}"
                }
                "by", "done" -> {
                    if (pendingHaveGoals.isNotEmpty()) {
                        pendingHaveGoals.removeLast()
                        summary = "Subgoal discharged ($kw)"
                    } else if (currentGoal != null && proofDepth == 0) {
                        currentGoal = null
                        summary = "Theorem proved ($kw)"
                    } else {
                        summary = "Step discharged ($kw)"
                    }
                }
                "qed" -> {
                    if (proofDepth > 0) proofDepth--
                    if (pendingHaveGoals.isNotEmpty()) {
                        status = ProofStepStatus.ERROR
                        diagnostics += ProofDiagnostic(
                            DiagnosticSeverity.ERROR,
                            cmd.startLine,
                            "Failed to finish proof: ${pendingHaveGoals.size} uncompleted subgoal(s) remaining"
                        )
                        summary = "Proof failed: uncompleted subgoal(s)"
                    } else if (proofDepth == 0) {
                        currentGoal = null
                        fixedVars.clear()
                        assumptions.clear()
                        pendingHaveGoals.clear()
                        summary = "No subgoals! Proof completed (qed)"
                    } else {
                        summary = "Closed inner proof block (depth $proofDepth)"
                    }
                }
                "end" -> {
                    if (currentGoal != null || pendingHaveGoals.isNotEmpty()) {
                        status = ProofStepStatus.ERROR
                        diagnostics += ProofDiagnostic(
                            DiagnosticSeverity.ERROR,
                            cmd.startLine,
                            "Theory ended with uncompleted proof goal(s)"
                        )
                        summary = "Theory ended with uncompleted subgoal(s)"
                    } else {
                        summary = "Theory ended cleanly"
                    }
                }
                "sorry" -> {
                    status = ProofStepStatus.SORRY
                    diagnostics += ProofDiagnostic(
                        DiagnosticSeverity.WARNING,
                        cmd.startLine,
                        "Proof uses 'sorry' (cheating / incomplete proof)"
                    )
                    if (pendingHaveGoals.isNotEmpty()) {
                        pendingHaveGoals.removeLast()
                    } else if (proofDepth == 0) {
                        currentGoal = null
                    }
                    summary = "Accepted with 'sorry' (unverified)"
                }
                "oops" -> {
                    status = ProofStepStatus.ERROR
                    diagnostics += ProofDiagnostic(
                        DiagnosticSeverity.WARNING,
                        cmd.startLine,
                        "Proof abandoned with 'oops'"
                    )
                    currentGoal = null
                    proofDepth = 0
                    fixedVars.clear()
                    assumptions.clear()
                    pendingHaveGoals.clear()
                    summary = "Proof abandoned (oops)"
                }
                "next" -> {
                    summary = "Moved to next proof case"
                }
                else -> {
                    summary = "Processed '$kw'"
                }
            }

            val goals = buildList {
                pendingHaveGoals.forEachIndexed { idx, g ->
                    add(ProofGoal(idx + 1, g, assumptions.toList(), fixedVars.toList()))
                }
                currentGoal?.let { g ->
                    add(ProofGoal(size + 1, g, assumptions.toList(), fixedVars.toList()))
                }
            }

            results += ProofStepResult(
                command = cmd,
                status = status,
                goals = goals,
                diagnostics = diagnostics,
                summary = summary
            )
        }

        return results
    }

    private fun extractFormulas(text: String): List<String> =
        quotedFormulaRegex.findAll(text).map { match ->
            match.groupValues[1].ifEmpty { match.groupValues[2] }
        }.toList()

    private fun extractFixesFromHeader(text: String, out: MutableList<String>) {
        val fixesMatch = Regex("""\bfixes\s+([A-Za-z_][A-Za-z0-9_']*)""").find(text)
        fixesMatch?.groupValues?.getOrNull(1)?.let { out += it }
    }

    private fun extractAssumesFromHeader(text: String, out: MutableList<String>) {
        val assumesIdx = text.indexOf("assumes")
        if (assumesIdx >= 0) {
            val showsIdx = text.indexOf("shows", assumesIdx).let { if (it < 0) text.length else it }
            out += extractFormulas(text.substring(assumesIdx, showsIdx))
        }
    }
}
