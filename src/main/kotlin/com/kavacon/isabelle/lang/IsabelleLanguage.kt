package com.kavacon.isabelle.lang

import com.intellij.lang.Language

object IsabelleLanguage : Language("Isabelle") {
    override fun getDisplayName(): String = "Isabelle/HOL"
    override fun isCaseSensitive(): Boolean = true
}
