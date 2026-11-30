package com.kavacon.isabelle.symbols

data class IsabelleSymbol(
    val escape: String,
    val unicode: String,
    val description: String,
    val aliases: List<String> = emptyList()
)

/**
 * Comprehensive Isabelle/HOL symbol table mapping `\<name>` escapes to their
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
        IsabelleSymbol("\\<top>", "⊤", "Top / True", listOf("top")),
        IsabelleSymbol("\\<bottom>", "⊥", "Bottom / False", listOf("bot", "bottom")),
        IsabelleSymbol("\\<turnstile>", "⊢", "Turnstile / entails", listOf("|-", "entails")),
        IsabelleSymbol("\\<nvdash>", "⊬", "Does not prove", listOf("nvdash")),
        IsabelleSymbol("\\<models>", "⊨", "Models / semantic entailment", listOf("|=", "models")),
        IsabelleSymbol("\\<nvDash>", "⊭", "Does not model", listOf("nvDash")),
        IsabelleSymbol("\\<dashv>", "⊣", "Reverse turnstile", listOf("-|")),

        // Arrows & Implications
        IsabelleSymbol("\\<longrightarrow>", "⟶", "HOL implication", listOf("implies", "-->")),
        IsabelleSymbol("\\<longleftarrow>", "⟵", "Reverse HOL implication", listOf("<--")),
        IsabelleSymbol("\\<longleftrightarrow>", "⟷", "HOL equivalence (iff)", listOf("iff", "<-->")),
        IsabelleSymbol("\\<Longrightarrow>", "⟹", "Meta-implication", listOf("==>")),
        IsabelleSymbol("\\<Longleftarrow>", "⟸", "Reverse meta-implication", listOf("<==")),
        IsabelleSymbol("\\<Longleftrightarrow>", "⟺", "Meta-equivalence", listOf("<==>")),
        IsabelleSymbol("\\<Rightarrow>", "⇒", "Function type / implication", listOf("=>")),
        IsabelleSymbol("\\<Leftarrow>", "⇐", "Left double arrow", listOf("<=")),
        IsabelleSymbol("\\<rightarrow>", "→", "Right arrow", listOf("->")),
        IsabelleSymbol("\\<leftarrow>", "←", "Left arrow", listOf("<-")),
        IsabelleSymbol("\\<leftrightarrow>", "↔", "Double arrow", listOf("<->")),
        IsabelleSymbol("\\<mapsto>", "↦", "Maps to", listOf("|->")),
        IsabelleSymbol("\\<longmapsto>", "⟼", "Long maps to", listOf("|-->")),
        IsabelleSymbol("\\<rightharpoonup>", "⇀", "Right harpoon up", listOf("harpoon")),
        IsabelleSymbol("\\<rightharpoondown>", "⇁", "Right harpoon down", listOf("harpoon")),
        IsabelleSymbol("\\<leftharpoonup>", "↼", "Left harpoon up", listOf("harpoon")),
        IsabelleSymbol("\\<leftharpoondown>", "↽", "Left harpoon down", listOf("harpoon")),
        IsabelleSymbol("\\<rightleftharpoons>", "⇌", "Equilibrium harpoons", listOf("harpoons")),
        IsabelleSymbol("\\<leadsto>", "↝", "Leads to / reduction", listOf("~>")),
        IsabelleSymbol("\\<hookrightarrow>", "↪", "Hook right arrow (injection)", listOf("inj")),
        IsabelleSymbol("\\<hookleftarrow>", "↩", "Hook left arrow"),
        IsabelleSymbol("\\<twoheadrightarrow>", "↠", "Two-headed right arrow (surjection)", listOf("->>")),
        IsabelleSymbol("\\<up>", "↑", "Up arrow", listOf("up")),
        IsabelleSymbol("\\<down>", "↓", "Down arrow", listOf("down")),
        IsabelleSymbol("\\<Up>", "⇑", "Double up arrow"),
        IsabelleSymbol("\\<Down>", "⇓", "Double down arrow"),
        IsabelleSymbol("\\<updown>", "↕", "Up-down arrow"),
        IsabelleSymbol("\\<Updown>", "⇕", "Double up-down arrow"),

        // Order & Lattice Operators
        IsabelleSymbol("\\<sqsubseteq>", "⊑", "Square subset or equal / refinement", listOf("sqsubseteq", "refine")),
        IsabelleSymbol("\\<sqsupseteq>", "⊒", "Square superset or equal", listOf("sqsupseteq")),
        IsabelleSymbol("\\<sqsubset>", "⊏", "Proper square subset", listOf("sqsubset")),
        IsabelleSymbol("\\<sqsupset>", "⊐", "Proper square superset", listOf("sqsupset")),
        IsabelleSymbol("\\<sqinter>", "⊓", "Square meet / infimum", listOf("sqinter", "inf")),
        IsabelleSymbol("\\<sqcup>", "⊔", "Square join / supremum", listOf("sqcup", "sup")),
        IsabelleSymbol("\\<Sqinter>", "⨅", "Big square meet", listOf("Sqinter", "Inf")),
        IsabelleSymbol("\\<Squnion>", "⨆", "Big square join", listOf("Squnion", "Sup")),
        IsabelleSymbol("\\<le>", "≤", "Less than or equal", listOf("<=")),
        IsabelleSymbol("\\<ge>", "≥", "Greater than or equal", listOf(">=")),
        IsabelleSymbol("\\<ll>", "≪", "Much less than", listOf("<<")),
        IsabelleSymbol("\\<gg>", "≫", "Much greater than", listOf(">>")),
        IsabelleSymbol("\\<lesssim>", "≲", "Less than or similar"),
        IsabelleSymbol("\\<gtrsim>", "≳", "Greater than or similar"),
        IsabelleSymbol("\\<prec>", "≺", "Precedes", listOf("prec")),
        IsabelleSymbol("\\<succ>", "≻", "Succeeds", listOf("succ")),
        IsabelleSymbol("\\<preceq>", "⪯", "Precedes or equal"),
        IsabelleSymbol("\\<succeq>", "⪰", "Succeeds or equal"),
        IsabelleSymbol("\\<parallel>", "∥", "Parallel", listOf("||")),
        IsabelleSymbol("\\<nparallel>", "∦", "Not parallel"),
        IsabelleSymbol("\\<bowtie>", "⋈", "Natural join / bowtie"),

        // Equality & Equivalence
        IsabelleSymbol("\\<equiv>", "≡", "Meta-equality / equivalence", listOf("==")),
        IsabelleSymbol("\\<noteq>", "≠", "Not equal", listOf("~=", "!=")),
        IsabelleSymbol("\\<approx>", "≈", "Approximately equal", listOf("approx")),
        IsabelleSymbol("\\<cong>", "≅", "Congruent / isomorphic", listOf("cong", "iso")),
        IsabelleSymbol("\\<simeq>", "≃", "Asymptotically equal"),
        IsabelleSymbol("\\<sim>", "∼", "Similar / equivalence relation", listOf("sim")),
        IsabelleSymbol("\\<propto>", "∝", "Proportional to"),
        IsabelleSymbol("\\<doteq>", "≐", "Approaches limit / dot equal"),
        IsabelleSymbol("\\<triangleq>", "≜", "Defined as (triangle equal)"),
        IsabelleSymbol("\\<asymp>", "≍", "Asymptotically equivalent"),
        IsabelleSymbol("\\<dvd>", "∣", "Divides", listOf("dvd")),
        IsabelleSymbol("\\<ndvd>", "∤", "Does not divide", listOf("ndvd")),

        // Sets & Relations
        IsabelleSymbol("\\<in>", "∈", "Set membership", listOf("in", "member")),
        IsabelleSymbol("\\<notin>", "∉", "Not a member of set", listOf("notin")),
        IsabelleSymbol("\\<ni>", "∋", "Contains as member"),
        IsabelleSymbol("\\<subseteq>", "⊆", "Subset or equal", listOf("subset")),
        IsabelleSymbol("\\<subset>", "⊂", "Proper subset", listOf("psubset")),
        IsabelleSymbol("\\<supseteq>", "⊇", "Superset or equal", listOf("supset")),
        IsabelleSymbol("\\<supset>", "⊃", "Proper superset"),
        IsabelleSymbol("\\<nsubseteq>", "⊈", "Not a subset or equal"),
        IsabelleSymbol("\\<nsupseteq>", "⊉", "Not a superset or equal"),
        IsabelleSymbol("\\<union>", "∪", "Set union", listOf("Un", "union")),
        IsabelleSymbol("\\<inter>", "∩", "Set intersection", listOf("Int", "inter")),
        IsabelleSymbol("\\<Union>", "⋃", "Big union", listOf("Union")),
        IsabelleSymbol("\\<Inter>", "⋂", "Big intersection", listOf("Inter")),
        IsabelleSymbol("\\<emptyset>", "∅", "Empty set", listOf("empty", "{}")),
        IsabelleSymbol("\\<setminus>", "∖", "Set difference"),
        IsabelleSymbol("\\<uplus>", "⊎", "Multiset / disjoint union", listOf("uplus")),
        IsabelleSymbol("\\<Uplus>", "⨄", "Big multiset union"),

        // Lambda & Brackets
        IsabelleSymbol("\\<lambda>", "λ", "Lambda abstraction", listOf("lam", "lambda")),
        IsabelleSymbol("\\<open>", "‹", "Left cartouche", listOf("cartouche")),
        IsabelleSymbol("\\<close>", "›", "Right cartouche", listOf("cartouche")),
        IsabelleSymbol("\\<lbrakk>", "⟦", "Left meta-bracket", listOf("[|")),
        IsabelleSymbol("\\<rbrakk>", "⟧", "Right meta-bracket", listOf("|]")),
        IsabelleSymbol("\\<langle>", "⟨", "Left angle bracket", listOf("<")),
        IsabelleSymbol("\\<rangle>", "⟩", "Right angle bracket", listOf(">")),
        IsabelleSymbol("\\<lceil>", "⌈", "Left ceiling bracket"),
        IsabelleSymbol("\\<rceil>", "⌉", "Right ceiling bracket"),
        IsabelleSymbol("\\<lfloor>", "⌊", "Left floor bracket"),
        IsabelleSymbol("\\<rfloor>", "⌋", "Right floor bracket"),
        IsabelleSymbol("\\<llangle>", "⟪", "Left double angle bracket"),
        IsabelleSymbol("\\<rrangle>", "⟫", "Right double angle bracket"),
        IsabelleSymbol("\\<lparr>", "⦇", "Left banana bracket"),
        IsabelleSymbol("\\<rparr>", "⦈", "Right banana bracket"),

        // Algebra, Operators & Numbers
        IsabelleSymbol("\\<times>", "×", "Product / Cartesian product", listOf("times", "*")),
        IsabelleSymbol("\\<divides>", "÷", "Division sign"),
        IsabelleSymbol("\\<plusminus>", "±", "Plus or minus"),
        IsabelleSymbol("\\<minusplus>", "∓", "Minus or plus"),
        IsabelleSymbol("\\<cdot>", "⋅", "Center dot", listOf("cdot")),
        IsabelleSymbol("\\<bullet>", "•", "Bullet operator"),
        IsabelleSymbol("\\<circ>", "∘", "Function composition", listOf("comp", "o")),
        IsabelleSymbol("\\<oplus>", "⊕", "Direct sum / XOR", listOf("oplus")),
        IsabelleSymbol("\\<ominus>", "⊖", "Circled minus"),
        IsabelleSymbol("\\<otimes>", "⊗", "Tensor product", listOf("otimes")),
        IsabelleSymbol("\\<oslash>", "⊘", "Circled slash"),
        IsabelleSymbol("\\<odot>", "⊙", "Circled dot"),
        IsabelleSymbol("\\<Oplus>", "⨁", "Big direct sum"),
        IsabelleSymbol("\\<Otimes>", "⨂", "Big tensor product"),
        IsabelleSymbol("\\<Sum>", "∑", "Summation", listOf("sum")),
        IsabelleSymbol("\\<Prod>", "∏", "Product", listOf("prod")),
        IsabelleSymbol("\\<Coprod>", "∐", "Coproduct"),
        IsabelleSymbol("\\<integral>", "∫", "Integral"),
        IsabelleSymbol("\\<partial>", "∂", "Partial derivative"),
        IsabelleSymbol("\\<nabla>", "∇", "Nabla / gradient"),
        IsabelleSymbol("\\<surd>", "√", "Square root"),
        IsabelleSymbol("\\<infinity>", "∞", "Infinity", listOf("inf")),
        IsabelleSymbol("\\<star>", "★", "Star operator"),
        IsabelleSymbol("\\<diamond>", "◇", "Diamond / modal possibility"),
        IsabelleSymbol("\\<triangle>", "△", "Triangle"),
        IsabelleSymbol("\\<triangledown>", "▽", "Inverted triangle"),
        IsabelleSymbol("\\<box>", "□", "Box / modal necessity"),
        IsabelleSymbol("\\<degree>", "°", "Degree"),
        IsabelleSymbol("\\<nat>", "ℕ", "Natural numbers", listOf("nat")),
        IsabelleSymbol("\\<int>", "ℤ", "Integers", listOf("int")),
        IsabelleSymbol("\\<rat>", "ℚ", "Rationals", listOf("rat")),
        IsabelleSymbol("\\<real>", "ℝ", "Reals", listOf("real")),
        IsabelleSymbol("\\<complex>", "ℂ", "Complex numbers", listOf("complex")),
        IsabelleSymbol("\\<bool>", "𝔹", "Booleans", listOf("bool")),
        IsabelleSymbol("\\<aleph>", "ℵ", "Aleph"),
        IsabelleSymbol("\\<wp>", "℘", "Weierstrass p / powerset"),
        IsabelleSymbol("\\<Re>", "ℜ", "Real part"),
        IsabelleSymbol("\\<Im>", "ℑ", "Imaginary part"),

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
        IsabelleSymbol("\\<upsilon>", "υ", "Greek upsilon"),
        IsabelleSymbol("\\<phi>", "φ", "Greek phi"),
        IsabelleSymbol("\\<chi>", "χ", "Greek chi"),
        IsabelleSymbol("\\<psi>", "ψ", "Greek psi"),
        IsabelleSymbol("\\<omega>", "ω", "Greek omega"),
        IsabelleSymbol("\\<Gamma>", "Γ", "Greek capital Gamma"),
        IsabelleSymbol("\\<Delta>", "Δ", "Greek capital Delta"),
        IsabelleSymbol("\\<Theta>", "Θ", "Greek capital Theta"),
        IsabelleSymbol("\\<Lambda>", "Λ", "Greek capital Lambda"),
        IsabelleSymbol("\\<Xi>", "Ξ", "Greek capital Xi"),
        IsabelleSymbol("\\<Pi>", "Π", "Greek capital Pi"),
        IsabelleSymbol("\\<Sigma>", "Σ", "Greek capital Sigma"),
        IsabelleSymbol("\\<Upsilon>", "Υ", "Greek capital Upsilon"),
        IsabelleSymbol("\\<Phi>", "Φ", "Greek capital Phi"),
        IsabelleSymbol("\\<Psi>", "Ψ", "Greek capital Psi"),
        IsabelleSymbol("\\<Omega>", "Ω", "Greek capital Omega")
    )

    val ESCAPE_TO_UNICODE: Map<String, String> =
        ALL_SYMBOLS.associate { it.escape to it.unicode }

    private val escapeRegex = Regex("""\\<[A-Za-z0-9_^]+>""")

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
