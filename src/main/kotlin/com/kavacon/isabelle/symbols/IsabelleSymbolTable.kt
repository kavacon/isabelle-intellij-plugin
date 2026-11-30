package com.kavacon.isabelle.symbols

data class IsabelleSymbol(
    val escape: String,
    val unicode: String,
    val description: String,
    val aliases: List<String> = emptyList()
)

/**
 * Standard Isabelle/HOL symbol table mapping `\<name>` escapes to their
 * mathematical Unicode glyphs and human-readable aliases for discovery.
 */
object IsabelleSymbolTable {
    val ALL_SYMBOLS: List<IsabelleSymbol> = listOf(
        // Logic & Quantifiers
        IsabelleSymbol("\\<forall>", "∀", "Universal quantifier (for all)", listOf("all", "forall")),
        IsabelleSymbol("\\<exists>", "∃", "Existential quantifier (exists)", listOf("ex", "exists")),
        IsabelleSymbol("\\<nexists>", "∄", "Does not exist", listOf("nexists")),
        IsabelleSymbol("\\<and>", "∧", "Logical conjunction (and)", listOf("and", "/\\")),
        IsabelleSymbol("\\<or>", "∨", "Logical disjunction (or)", listOf("or", "\\/")),
        IsabelleSymbol("\\<not>", "¬", "Logical negation (not)", listOf("not", "~")),
        IsabelleSymbol("\\<longrightarrow>", "⟶", "HOL implication", listOf("implies", "-->")),
        IsabelleSymbol("\\<longleftarrow>", "⟵", "Reverse HOL implication", listOf("<--")),
        IsabelleSymbol("\\<longleftrightarrow>", "⟷", "HOL equivalence (iff)", listOf("iff", "<-->")),
        IsabelleSymbol("\\<Longrightarrow>", "⟹", "Meta-implication", listOf("==>")),
        IsabelleSymbol("\\<Longleftarrow>", "⟸", "Reverse meta-implication", listOf("<==")),
        IsabelleSymbol("\\<Longleftrightarrow>", "⟺", "Meta-equivalence", listOf("<==>")),
        IsabelleSymbol("\\<Rightarrow>", "⇒", "Function type / implication", listOf("=>")),
        IsabelleSymbol("\\<rightarrow>", "→", "Right arrow", listOf("->")),
        IsabelleSymbol("\\<leftarrow>", "←", "Left arrow", listOf("<-")),
        IsabelleSymbol("\\<leftrightarrow>", "↔", "Double arrow", listOf("<->")),
        IsabelleSymbol("\\<mapsto>", "↦", "Maps to", listOf("|->")),
        IsabelleSymbol("\\<equiv>", "≡", "Meta-equality / equivalence", listOf("==")),
        IsabelleSymbol("\\<noteq>", "≠", "Not equal", listOf("~=", "!=")),
        IsabelleSymbol("\\<le>", "≤", "Less than or equal", listOf("<=")),
        IsabelleSymbol("\\<ge>", "≥", "Greater than or equal", listOf(">=")),
        IsabelleSymbol("\\<turnstile>", "⊢", "Turnstile / entails", listOf("|-", "entails")),
        IsabelleSymbol("\\<models>", "⊨", "Models / semantic entailment", listOf("|=", "models")),
        IsabelleSymbol("\\<top>", "⊤", "Top / True", listOf("top")),
        IsabelleSymbol("\\<bottom>", "⊥", "Bottom / False", listOf("bot", "bottom")),

        // Lambda & Brackets
        IsabelleSymbol("\\<lambda>", "λ", "Lambda abstraction", listOf("lam", "lambda")),
        IsabelleSymbol("\\<open>", "‹", "Left cartouche", listOf("cartouche")),
        IsabelleSymbol("\\<close>", "›", "Right cartouche", listOf("cartouche")),
        IsabelleSymbol("\\<lbrakk>", "⟦", "Left meta-bracket", listOf("[|")),
        IsabelleSymbol("\\<rbrakk>", "⟧", "Right meta-bracket", listOf("|]")),
        IsabelleSymbol("\\<langle>", "⟨", "Left angle bracket", listOf("<")),
        IsabelleSymbol("\\<rangle>", "⟩", "Right angle bracket", listOf(">")),

        // Sets & Relations
        IsabelleSymbol("\\<in>", "∈", "Set membership", listOf("in", "member")),
        IsabelleSymbol("\\<notin>", "∉", "Not a member of set", listOf("notin")),
        IsabelleSymbol("\\<subseteq>", "⊆", "Subset or equal", listOf("subset")),
        IsabelleSymbol("\\<subset>", "⊂", "Proper subset", listOf("psubset")),
        IsabelleSymbol("\\<supseteq>", "⊇", "Superset or equal", listOf("supset")),
        IsabelleSymbol("\\<union>", "∪", "Set union", listOf("Un", "union")),
        IsabelleSymbol("\\<inter>", "∩", "Set intersection", listOf("Int", "inter")),
        IsabelleSymbol("\\<Union>", "⋃", "Big union", listOf("Union")),
        IsabelleSymbol("\\<Inter>", "⋂", "Big intersection", listOf("Inter")),
        IsabelleSymbol("\\<emptyset>", "∅", "Empty set", listOf("empty", "{}")),

        // Operators & Numbers
        IsabelleSymbol("\\<times>", "×", "Product / Cartesian product", listOf("times", "*")),
        IsabelleSymbol("\\<cdot>", "⋅", "Center dot", listOf("cdot")),
        IsabelleSymbol("\\<circ>", "∘", "Function composition", listOf("comp", "o")),
        IsabelleSymbol("\\<oplus>", "⊕", "Direct sum / XOR", listOf("oplus")),
        IsabelleSymbol("\\<otimes>", "⊗", "Tensor product", listOf("otimes")),
        IsabelleSymbol("\\<infinity>", "∞", "Infinity", listOf("inf")),
        IsabelleSymbol("\\<nat>", "ℕ", "Natural numbers", listOf("nat")),
        IsabelleSymbol("\\<int>", "ℤ", "Integers", listOf("int")),
        IsabelleSymbol("\\<rat>", "ℚ", "Rationals", listOf("rat")),
        IsabelleSymbol("\\<real>", "ℝ", "Reals", listOf("real")),
        IsabelleSymbol("\\<complex>", "ℂ", "Complex numbers", listOf("complex")),
        IsabelleSymbol("\\<bool>", "𝔹", "Booleans", listOf("bool")),

        // Greek letters
        IsabelleSymbol("\\<alpha>", "α", "Greek alpha"),
        IsabelleSymbol("\\<beta>", "β", "Greek beta"),
        IsabelleSymbol("\\<gamma>", "γ", "Greek gamma"),
        IsabelleSymbol("\\<delta>", "δ", "Greek delta"),
        IsabelleSymbol("\\<epsilon>", "ε", "Greek epsilon"),
        IsabelleSymbol("\\<zeta>", "ζ", "Greek zeta"),
        IsabelleSymbol("\\<eta>", "η", "Greek eta"),
        IsabelleSymbol("\\<theta>", "θ", "Greek theta"),
        IsabelleSymbol("\\<iota>", "ι", "Greek iota"),
        IsabelleSymbol("\\<kappa>", "κ", "Greek kappa"),
        IsabelleSymbol("\\<mu>", "μ", "Greek mu"),
        IsabelleSymbol("\\<nu>", "ν", "Greek nu"),
        IsabelleSymbol("\\<xi>", "ξ", "Greek xi"),
        IsabelleSymbol("\\<pi>", "π", "Greek pi"),
        IsabelleSymbol("\\<rho>", "ρ", "Greek rho"),
        IsabelleSymbol("\\<sigma>", "σ", "Greek sigma"),
        IsabelleSymbol("\\<tau>", "τ", "Greek tau"),
        IsabelleSymbol("\\<phi>", "φ", "Greek phi"),
        IsabelleSymbol("\\<chi>", "χ", "Greek chi"),
        IsabelleSymbol("\\<psi>", "ψ", "Greek psi"),
        IsabelleSymbol("\\<omega>", "ω", "Greek omega"),
        IsabelleSymbol("\\<Gamma>", "Γ", "Greek capital Gamma"),
        IsabelleSymbol("\\<Delta>", "Δ", "Greek capital Delta"),
        IsabelleSymbol("\\<Sigma>", "Σ", "Greek capital Sigma"),
        IsabelleSymbol("\\<Phi>", "Φ", "Greek capital Phi"),
        IsabelleSymbol("\\<Psi>", "Ψ", "Greek capital Psi"),
        IsabelleSymbol("\\<Omega>", "Ω", "Greek capital Omega")
    )

    val ESCAPE_TO_UNICODE: Map<String, String> =
        ALL_SYMBOLS.associate { it.escape to it.unicode }

    private val escapeRegex = Regex("""\\<[A-Za-z_^]+>""")

    fun renderUnicode(text: String): String =
        escapeRegex.replace(text) { match ->
            ESCAPE_TO_UNICODE[match.value] ?: match.value
        }

    fun search(query: String): List<IsabelleSymbol> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return ALL_SYMBOLS
        return ALL_SYMBOLS.filter { sym ->
            sym.escape.lowercase().contains(q) ||
                sym.unicode.contains(q) ||
                sym.description.lowercase().contains(q) ||
                sym.aliases.any { it.lowercase().contains(q) }
        }
    }
}
