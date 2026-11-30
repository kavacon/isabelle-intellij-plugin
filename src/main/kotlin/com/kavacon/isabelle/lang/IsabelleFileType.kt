package com.kavacon.isabelle.lang

import com.intellij.openapi.fileTypes.LanguageFileType
import javax.swing.Icon

object IsabelleFileType : LanguageFileType(IsabelleLanguage) {
    override fun getName(): String = "Isabelle Theory"
    override fun getDescription(): String = "Isabelle/HOL theory file"
    override fun getDefaultExtension(): String = "thy"
    override fun getIcon(): Icon = IsabelleIcons.FILE
}
