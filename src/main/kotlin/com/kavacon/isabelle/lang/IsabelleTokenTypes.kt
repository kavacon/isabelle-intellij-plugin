package com.kavacon.isabelle.lang

import com.intellij.psi.tree.IElementType
import com.intellij.psi.tree.TokenSet

class IsabelleTokenType(debugName: String) : IElementType(debugName, IsabelleLanguage) {
    override fun toString(): String = "IsabelleTokenType.${super.toString()}"
}

class IsabelleElementType(debugName: String) : IElementType(debugName, IsabelleLanguage)

object IsabelleTokenTypes {
    // Structure & outer syntax keywords
    @JvmField val THEORY = IsabelleTokenType("THEORY")
    @JvmField val IMPORTS = IsabelleTokenType("IMPORTS")
    @JvmField val BEGIN = IsabelleTokenType("BEGIN")
    @JvmField val END = IsabelleTokenType("END")

    // Declarations
    @JvmField val DEFINITION = IsabelleTokenType("DEFINITION")
    @JvmField val FUN = IsabelleTokenType("FUN")
    @JvmField val FUNCTION = IsabelleTokenType("FUNCTION")
    @JvmField val PRIMREC = IsabelleTokenType("PRIMREC")
    @JvmField val INDUCTIVE = IsabelleTokenType("INDUCTIVE")
    @JvmField val COINDUCTIVE = IsabelleTokenType("COINDUCTIVE")
    @JvmField val DATATYPE = IsabelleTokenType("DATATYPE")
    @JvmField val RECORD = IsabelleTokenType("RECORD")
    @JvmField val TYPE_SYNONYM = IsabelleTokenType("TYPE_SYNONYM")
    @JvmField val ABBREVIATION = IsabelleTokenType("ABBREVIATION")
    @JvmField val LOCALE = IsabelleTokenType("LOCALE")
    @JvmField val INTERPRETATION = IsabelleTokenType("INTERPRETATION")
    @JvmField val AXIOMATIZATION = IsabelleTokenType("AXIOMATIZATION")
    @JvmField val CONSTS = IsabelleTokenType("CONSTS")

    // Theorems & proof commands
    @JvmField val LEMMA = IsabelleTokenType("LEMMA")
    @JvmField val THEOREM = IsabelleTokenType("THEOREM")
    @JvmField val COROLLARY = IsabelleTokenType("COROLLARY")
    @JvmField val PROPOSITION = IsabelleTokenType("PROPOSITION")
    @JvmField val SCHEMATIC_GOAL = IsabelleTokenType("SCHEMATIC_GOAL")
    @JvmField val PROOF = IsabelleTokenType("PROOF")
    @JvmField val QED = IsabelleTokenType("QED")
    @JvmField val BY = IsabelleTokenType("BY")
    @JvmField val APPLY = IsabelleTokenType("APPLY")
    @JvmField val DONE = IsabelleTokenType("DONE")
    @JvmField val OOPS = IsabelleTokenType("OOPS")
    @JvmField val SORRY = IsabelleTokenType("SORRY")

    // Isar structured proof keywords
    @JvmField val FIX = IsabelleTokenType("FIX")
    @JvmField val FIXES = IsabelleTokenType("FIXES")
    @JvmField val ASSUME = IsabelleTokenType("ASSUME")
    @JvmField val ASSUMES = IsabelleTokenType("ASSUMES")
    @JvmField val PRESUME = IsabelleTokenType("PRESUME")
    @JvmField val DEFINE = IsabelleTokenType("DEFINE")
    @JvmField val LET = IsabelleTokenType("LET")
    @JvmField val HAVE = IsabelleTokenType("HAVE")
    @JvmField val SHOW = IsabelleTokenType("SHOW")
    @JvmField val SHOWS = IsabelleTokenType("SHOWS")
    @JvmField val THUS = IsabelleTokenType("THUS")
    @JvmField val HENCE = IsabelleTokenType("HENCE")
    @JvmField val OBTAIN = IsabelleTokenType("OBTAIN")
    @JvmField val OBTAINS = IsabelleTokenType("OBTAINS")
    @JvmField val CONSIDER = IsabelleTokenType("CONSIDER")
    @JvmField val NEXT = IsabelleTokenType("NEXT")
    @JvmField val MOREOVER = IsabelleTokenType("MOREOVER")
    @JvmField val ULTIMATELY = IsabelleTokenType("ULTIMATELY")
    @JvmField val ALSO = IsabelleTokenType("ALSO")
    @JvmField val FINALLY = IsabelleTokenType("FINALLY")
    @JvmField val FROM = IsabelleTokenType("FROM")
    @JvmField val WITH = IsabelleTokenType("WITH")
    @JvmField val USING = IsabelleTokenType("USING")
    @JvmField val UNFOLDING = IsabelleTokenType("UNFOLDING")
    @JvmField val THEN = IsabelleTokenType("THEN")
    @JvmField val WHERE = IsabelleTokenType("WHERE")
    @JvmField val AND = IsabelleTokenType("AND")
    @JvmField val FOR = IsabelleTokenType("FOR")
    @JvmField val IF = IsabelleTokenType("IF")
    @JvmField val ELSE = IsabelleTokenType("ELSE")
    @JvmField val CASE = IsabelleTokenType("CASE")
    @JvmField val IN = IsabelleTokenType("IN")

    // Literals & identifiers
    @JvmField val IDENTIFIER = IsabelleTokenType("IDENTIFIER")
    @JvmField val SCHEMATIC_VAR = IsabelleTokenType("SCHEMATIC_VAR")
    @JvmField val NUMBER = IsabelleTokenType("NUMBER")
    @JvmField val STRING = IsabelleTokenType("STRING")
    @JvmField val CARTOUCHE = IsabelleTokenType("CARTOUCHE")
    @JvmField val SYMBOL = IsabelleTokenType("SYMBOL")

    // Comments
    @JvmField val BLOCK_COMMENT = IsabelleTokenType("BLOCK_COMMENT")
    @JvmField val LINE_COMMENT = IsabelleTokenType("LINE_COMMENT")

    // Punctuation & operators
    @JvmField val LPAREN = IsabelleTokenType("LPAREN")
    @JvmField val RPAREN = IsabelleTokenType("RPAREN")
    @JvmField val LBRACK = IsabelleTokenType("LBRACK")
    @JvmField val RBRACK = IsabelleTokenType("RBRACK")
    @JvmField val LBRACE = IsabelleTokenType("LBRACE")
    @JvmField val RBRACE = IsabelleTokenType("RBRACE")
    @JvmField val COLON = IsabelleTokenType("COLON")
    @JvmField val DOUBLE_COLON = IsabelleTokenType("DOUBLE_COLON")
    @JvmField val EQUALS = IsabelleTokenType("EQUALS")
    @JvmField val OPERATOR = IsabelleTokenType("OPERATOR")
    @JvmField val DOT = IsabelleTokenType("DOT")
    @JvmField val COMMA = IsabelleTokenType("COMMA")
    @JvmField val SEMICOLON = IsabelleTokenType("SEMICOLON")

    // PSI composite element types
    @JvmField val THEORY_DECL = IsabelleElementType("THEORY_DECL")
    @JvmField val IMPORT_CLAUSE = IsabelleElementType("IMPORT_CLAUSE")
    @JvmField val LEMMA_DECL = IsabelleElementType("LEMMA_DECL")
    @JvmField val DEFINITION_DECL = IsabelleElementType("DEFINITION_DECL")
    @JvmField val FIX_DECL = IsabelleElementType("FIX_DECL")
    @JvmField val ASSUME_DECL = IsabelleElementType("ASSUME_DECL")
    @JvmField val HAVE_DECL = IsabelleElementType("HAVE_DECL")
    @JvmField val PROOF_BLOCK = IsabelleElementType("PROOF_BLOCK")
    @JvmField val PROOF_STEP = IsabelleElementType("PROOF_STEP")
    @JvmField val IDENTIFIER_REF = IsabelleElementType("IDENTIFIER_REF")
    @JvmField val INNER_SYNTAX = IsabelleElementType("INNER_SYNTAX")

    val KEYWORDS: Map<String, IElementType> = mapOf(
        "theory" to THEORY,
        "imports" to IMPORTS,
        "begin" to BEGIN,
        "end" to END,
        "definition" to DEFINITION,
        "fun" to FUN,
        "function" to FUNCTION,
        "primrec" to PRIMREC,
        "inductive" to INDUCTIVE,
        "coinductive" to COINDUCTIVE,
        "datatype" to DATATYPE,
        "record" to RECORD,
        "type_synonym" to TYPE_SYNONYM,
        "abbreviation" to ABBREVIATION,
        "locale" to LOCALE,
        "interpretation" to INTERPRETATION,
        "axiomatization" to AXIOMATIZATION,
        "consts" to CONSTS,
        "lemma" to LEMMA,
        "theorem" to THEOREM,
        "corollary" to COROLLARY,
        "proposition" to PROPOSITION,
        "schematic_goal" to SCHEMATIC_GOAL,
        "proof" to PROOF,
        "qed" to QED,
        "by" to BY,
        "apply" to APPLY,
        "done" to DONE,
        "oops" to OOPS,
        "sorry" to SORRY,
        "fix" to FIX,
        "fixes" to FIXES,
        "assume" to ASSUME,
        "assumes" to ASSUMES,
        "presume" to PRESUME,
        "define" to DEFINE,
        "let" to LET,
        "have" to HAVE,
        "show" to SHOW,
        "shows" to SHOWS,
        "thus" to THUS,
        "hence" to HENCE,
        "obtain" to OBTAIN,
        "obtains" to OBTAINS,
        "consider" to CONSIDER,
        "next" to NEXT,
        "moreover" to MOREOVER,
        "ultimately" to ULTIMATELY,
        "also" to ALSO,
        "finally" to FINALLY,
        "from" to FROM,
        "with" to WITH,
        "using" to USING,
        "unfolding" to UNFOLDING,
        "then" to THEN,
        "where" to WHERE,
        "and" to AND,
        "for" to FOR,
        "if" to IF,
        "else" to ELSE,
        "case" to CASE,
        "in" to IN
    )

    val KEYWORD_SET: TokenSet = TokenSet.create(*KEYWORDS.values.toTypedArray())
    val COMMENT_SET: TokenSet = TokenSet.create(BLOCK_COMMENT, LINE_COMMENT)
    val STRING_SET: TokenSet = TokenSet.create(STRING, CARTOUCHE)

    val DECLARATION_KEYWORDS: TokenSet = TokenSet.create(
        DEFINITION, FUN, FUNCTION, PRIMREC, INDUCTIVE, COINDUCTIVE,
        DATATYPE, RECORD, TYPE_SYNONYM, ABBREVIATION, LOCALE, AXIOMATIZATION, CONSTS
    )

    val THEOREM_KEYWORDS: TokenSet = TokenSet.create(
        LEMMA, THEOREM, COROLLARY, PROPOSITION, SCHEMATIC_GOAL
    )
}
