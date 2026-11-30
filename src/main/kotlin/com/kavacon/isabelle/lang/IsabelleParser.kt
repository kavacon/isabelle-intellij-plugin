package com.kavacon.isabelle.lang

import com.intellij.lang.ASTNode
import com.intellij.lang.PsiBuilder
import com.intellij.lang.PsiParser
import com.intellij.psi.tree.IElementType

/**
 * Recursive-descent PSI parser for Isabelle/HOL theory files.
 * Builds structured nodes for theory headers, top-level definitions/lemmas,
 * Isar proof blocks, fixes/assumes/haves, proof steps, and identifier references.
 */
class IsabelleParser : PsiParser {
    override fun parse(root: IElementType, builder: PsiBuilder): ASTNode {
        val rootMarker = builder.mark()
        while (!builder.eof()) {
            parseTopLevelItem(builder)
        }
        rootMarker.done(root)
        return builder.treeBuilt
    }

    private fun parseTopLevelItem(builder: PsiBuilder) {
        val token = builder.tokenType ?: return
        when {
            token == IsabelleTokenTypes.THEORY -> parseTheoryHeader(builder)
            token in IsabelleTokenTypes.THEOREM_KEYWORDS -> parseLemmaOrTheorem(builder)
            token in IsabelleTokenTypes.DECLARATION_KEYWORDS -> parseDefinition(builder)
            token == IsabelleTokenTypes.PROOF -> parseProofBlock(builder)
            token == IsabelleTokenTypes.FIX || token == IsabelleTokenTypes.FIXES -> parseFixDecl(builder)
            token == IsabelleTokenTypes.ASSUME || token == IsabelleTokenTypes.ASSUMES || token == IsabelleTokenTypes.PRESUME -> parseAssumeDecl(builder)
            token == IsabelleTokenTypes.HAVE || token == IsabelleTokenTypes.SHOW ||
                token == IsabelleTokenTypes.THUS || token == IsabelleTokenTypes.HENCE ||
                token == IsabelleTokenTypes.OBTAIN || token == IsabelleTokenTypes.LET ||
                token == IsabelleTokenTypes.DEFINE -> parseHaveDecl(builder)
            token == IsabelleTokenTypes.BY || token == IsabelleTokenTypes.APPLY ||
                token == IsabelleTokenTypes.DONE || token == IsabelleTokenTypes.SORRY ||
                token == IsabelleTokenTypes.OOPS -> parseProofStep(builder)
            token == IsabelleTokenTypes.IDENTIFIER -> parseIdentifierRef(builder)
            token == IsabelleTokenTypes.STRING || token == IsabelleTokenTypes.CARTOUCHE -> parseInnerSyntax(builder)
            else -> builder.advanceLexer()
        }
    }

    private fun parseTheoryHeader(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer() // theory
        if (builder.tokenType == IsabelleTokenTypes.IDENTIFIER) {
            builder.advanceLexer()
        }
        while (!builder.eof() && builder.tokenType != IsabelleTokenTypes.BEGIN) {
            if (builder.tokenType == IsabelleTokenTypes.IMPORTS) {
                val impMarker = builder.mark()
                builder.advanceLexer()
                while (!builder.eof() && builder.tokenType != IsabelleTokenTypes.BEGIN) {
                    if (builder.tokenType == IsabelleTokenTypes.IDENTIFIER) {
                        parseIdentifierRef(builder)
                    } else {
                        builder.advanceLexer()
                    }
                }
                impMarker.done(IsabelleTokenTypes.IMPORT_CLAUSE)
            } else {
                builder.advanceLexer()
            }
        }
        if (builder.tokenType == IsabelleTokenTypes.BEGIN) {
            builder.advanceLexer()
        }
        marker.done(IsabelleTokenTypes.THEORY_DECL)
    }

    private fun parseLemmaOrTheorem(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer() // lemma / theorem / corollary / proposition
        // Optional name before ':' or '['
        if (builder.tokenType == IsabelleTokenTypes.IDENTIFIER) {
            builder.advanceLexer()
        }
        // Consume statement until proof/by/apply/sorry/oops/next top-level command
        while (!builder.eof() && !isCommandStart(builder.tokenType)) {
            when (builder.tokenType) {
                IsabelleTokenTypes.FIX, IsabelleTokenTypes.FIXES -> parseFixDecl(builder)
                IsabelleTokenTypes.ASSUME, IsabelleTokenTypes.ASSUMES -> parseAssumeDecl(builder)
                else -> advanceTokenOrRef(builder)
            }
        }
        marker.done(IsabelleTokenTypes.LEMMA_DECL)
    }

    private fun parseDefinition(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer() // definition / fun / datatype / ...
        // Consume optional attributes in (...) or [...]
        if (builder.tokenType == IsabelleTokenTypes.IDENTIFIER) {
            builder.advanceLexer()
        }
        while (!builder.eof() && !isCommandStart(builder.tokenType)) {
            advanceTokenOrRef(builder)
        }
        marker.done(IsabelleTokenTypes.DEFINITION_DECL)
    }

    private fun parseProofBlock(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer() // proof
        // Optional method like (induct n) or - or standard
        while (!builder.eof() && !isCommandStart(builder.tokenType)) {
            advanceTokenOrRef(builder)
        }
        while (!builder.eof()) {
            val t = builder.tokenType
            if (t == IsabelleTokenTypes.QED || t == IsabelleTokenTypes.DONE ||
                t == IsabelleTokenTypes.OOPS || t == IsabelleTokenTypes.SORRY) {
                parseProofStep(builder)
                break
            }
            if (t == IsabelleTokenTypes.END || t in IsabelleTokenTypes.THEOREM_KEYWORDS ||
                t in IsabelleTokenTypes.DECLARATION_KEYWORDS) {
                break
            }
            parseTopLevelItem(builder)
        }
        marker.done(IsabelleTokenTypes.PROOF_BLOCK)
    }

    private fun parseFixDecl(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer() // fix / fixes
        if (builder.tokenType == IsabelleTokenTypes.IDENTIFIER) {
            builder.advanceLexer()
        }
        while (!builder.eof() && !isCommandStart(builder.tokenType) &&
            builder.tokenType != IsabelleTokenTypes.ASSUMES &&
            builder.tokenType != IsabelleTokenTypes.SHOWS) {
            advanceTokenOrRef(builder)
        }
        marker.done(IsabelleTokenTypes.FIX_DECL)
    }

    private fun parseAssumeDecl(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer() // assume / assumes / presume
        if (builder.tokenType == IsabelleTokenTypes.IDENTIFIER) {
            builder.advanceLexer()
        }
        while (!builder.eof() && !isCommandStart(builder.tokenType) &&
            builder.tokenType != IsabelleTokenTypes.SHOWS) {
            advanceTokenOrRef(builder)
        }
        marker.done(IsabelleTokenTypes.ASSUME_DECL)
    }

    private fun parseHaveDecl(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer() // have / show / thus / hence / obtain / let / define
        if (builder.tokenType == IsabelleTokenTypes.IDENTIFIER ||
            builder.tokenType == IsabelleTokenTypes.SCHEMATIC_VAR) {
            builder.advanceLexer()
        }
        while (!builder.eof() && !isCommandStart(builder.tokenType)) {
            advanceTokenOrRef(builder)
        }
        marker.done(IsabelleTokenTypes.HAVE_DECL)
    }

    private fun parseProofStep(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer() // by / apply / done / qed / sorry / oops
        while (!builder.eof() && !isCommandStart(builder.tokenType)) {
            advanceTokenOrRef(builder)
        }
        marker.done(IsabelleTokenTypes.PROOF_STEP)
    }

    private fun advanceTokenOrRef(builder: PsiBuilder) {
        when (builder.tokenType) {
            IsabelleTokenTypes.IDENTIFIER -> parseIdentifierRef(builder)
            IsabelleTokenTypes.STRING, IsabelleTokenTypes.CARTOUCHE -> parseInnerSyntax(builder)
            else -> builder.advanceLexer()
        }
    }

    private fun parseIdentifierRef(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer()
        marker.done(IsabelleTokenTypes.IDENTIFIER_REF)
    }

    private fun parseInnerSyntax(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer()
        marker.done(IsabelleTokenTypes.INNER_SYNTAX)
    }

    private fun isCommandStart(token: IElementType?): Boolean {
        if (token == null) return true
        return token == IsabelleTokenTypes.THEORY ||
            token == IsabelleTokenTypes.END ||
            token in IsabelleTokenTypes.THEOREM_KEYWORDS ||
            token in IsabelleTokenTypes.DECLARATION_KEYWORDS ||
            token == IsabelleTokenTypes.PROOF ||
            token == IsabelleTokenTypes.QED ||
            token == IsabelleTokenTypes.BY ||
            token == IsabelleTokenTypes.APPLY ||
            token == IsabelleTokenTypes.DONE ||
            token == IsabelleTokenTypes.OOPS ||
            token == IsabelleTokenTypes.SORRY ||
            token == IsabelleTokenTypes.FIX ||
            token == IsabelleTokenTypes.FIXES ||
            token == IsabelleTokenTypes.ASSUME ||
            token == IsabelleTokenTypes.ASSUMES ||
            token == IsabelleTokenTypes.PRESUME ||
            token == IsabelleTokenTypes.HAVE ||
            token == IsabelleTokenTypes.SHOW ||
            token == IsabelleTokenTypes.THUS ||
            token == IsabelleTokenTypes.HENCE ||
            token == IsabelleTokenTypes.OBTAIN ||
            token == IsabelleTokenTypes.LET ||
            token == IsabelleTokenTypes.DEFINE ||
            token == IsabelleTokenTypes.NEXT ||
            token == IsabelleTokenTypes.MOREOVER ||
            token == IsabelleTokenTypes.ULTIMATELY ||
            token == IsabelleTokenTypes.ALSO ||
            token == IsabelleTokenTypes.FINALLY
    }
}
