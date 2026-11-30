package com.kavacon.isabelle.resolve

import com.intellij.openapi.project.Project
import com.intellij.openapi.util.TextRange
import com.intellij.psi.*
import com.intellij.psi.search.FilenameIndex
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.util.ProcessingContext
import com.kavacon.isabelle.lang.*

/**
 * Resolves Isabelle identifiers (both outer-syntax references and inner-syntax
 * variables/constants inside "..." and ‹...›) to their local or theory-level declarations.
 */
class IsabelleReference(
    element: PsiElement,
    rangeInElement: TextRange,
    private val targetName: String
) : PsiReferenceBase<PsiElement>(element, rangeInElement, true) {

    override fun resolve(): PsiElement? {
        val file = element.containingFile as? IsabelleFile ?: return null
        return IsabelleResolver.resolveName(file, element, targetName)
    }

    override fun getVariants(): Array<Any> {
        val file = element.containingFile as? IsabelleFile ?: return emptyArray()
        return IsabelleResolver.collectVisibleDeclarations(file, element)
            .mapNotNull { it.name }
            .distinct()
            .toTypedArray()
    }
}

object IsabelleResolver {
    fun resolveName(file: IsabelleFile, context: PsiElement, name: String): IsabelleDeclarationElement? {
        // Handle Isabelle's automatic "_def" suffix for definitions (e.g. double_def -> double)
        val baseName = if (name.endsWith("_def") && name.length > 4) {
            name.removeSuffix("_def")
        } else {
            null
        }

        // 1. Check local proof-block declarations (fix, assume, have, obtain, let) preceding context
        val enclosingProof = PsiTreeUtil.getParentOfType(context, IsabelleProofBlock::class.java)
        if (enclosingProof != null) {
            val localDecls = PsiTreeUtil.findChildrenOfType(enclosingProof, IsabelleDeclarationElement::class.java)
                .filter { it.textOffset <= context.textOffset }
                .sortedByDescending { it.textOffset }
            localDecls.firstOrNull { it.name == name }?.let { return it }
        }

        // 2. Check enclosing lemma's fixes/assumes
        val enclosingLemma = PsiTreeUtil.getParentOfType(context, IsabelleLemmaDecl::class.java)
        if (enclosingLemma != null) {
            val lemmaLocal = PsiTreeUtil.findChildrenOfType(enclosingLemma, IsabelleDeclarationElement::class.java)
                .firstOrNull { it != enclosingLemma && it.name == name }
            if (lemmaLocal != null) return lemmaLocal
        }

        // 3. Check top-level declarations in the current file
        val fileDecls = file.getDeclarations()
        fileDecls.firstOrNull { it.name == name }?.let { return it }
        if (baseName != null) {
            fileDecls.firstOrNull { it is IsabelleDefinitionDecl && it.name == baseName }?.let { return it }
        }

        // 4. Search other .thy files in the project
        return resolveInProject(file.project, file, name, baseName)
    }

    private fun resolveInProject(
        project: Project,
        currentFile: IsabelleFile,
        name: String,
        baseName: String?
    ): IsabelleDeclarationElement? {
        val psiManager = PsiManager.getInstance(project)
        val scope = GlobalSearchScope.projectScope(project)
        val thyFiles = FilenameIndex.getAllFilesByExt(project, "thy", scope)
        for (vFile in thyFiles) {
            if (vFile == currentFile.virtualFile) continue
            val psiFile = psiManager.findFile(vFile) as? IsabelleFile ?: continue
            val decls = psiFile.getDeclarations()
            decls.firstOrNull { it.name == name }?.let { return it }
            if (baseName != null) {
                decls.firstOrNull { it is IsabelleDefinitionDecl && it.name == baseName }?.let { return it }
            }
        }
        return null
    }

    fun collectVisibleDeclarations(file: IsabelleFile, context: PsiElement): List<IsabelleDeclarationElement> {
        val result = mutableListOf<IsabelleDeclarationElement>()
        val enclosingProof = PsiTreeUtil.getParentOfType(context, IsabelleProofBlock::class.java)
        if (enclosingProof != null) {
            result += PsiTreeUtil.findChildrenOfType(enclosingProof, IsabelleDeclarationElement::class.java)
                .filter { it.textOffset <= context.textOffset }
        }
        result += file.getDeclarations()
        return result
    }
}

class IsabelleReferenceContributor : PsiReferenceContributor() {
    private val identRegex = Regex("""[A-Za-z_][A-Za-z0-9_']*""")

    override fun registerReferenceProviders(registrar: PsiReferenceRegistrar) {
        registrar.registerReferenceProvider(
            com.intellij.patterns.PlatformPatterns.psiElement(IsabelleReferenceElement::class.java),
            object : PsiReferenceProvider() {
                override fun getReferencesByElement(
                    element: PsiElement,
                    context: ProcessingContext
                ): Array<PsiReference> {
                    val name = element.text
                    if (name.isBlank()) return PsiReference.EMPTY_ARRAY
                    return arrayOf(IsabelleReference(element, TextRange(0, name.length), name))
                }
            }
        )

        registrar.registerReferenceProvider(
            com.intellij.patterns.PlatformPatterns.psiElement(IsabelleInnerSyntaxElement::class.java),
            object : PsiReferenceProvider() {
                override fun getReferencesByElement(
                    element: PsiElement,
                    context: ProcessingContext
                ): Array<PsiReference> {
                    val text = element.text
                    val refs = mutableListOf<PsiReference>()
                    for (match in identRegex.findAll(text)) {
                        val word = match.value
                        if (word in INNER_KEYWORDS) continue
                        val range = TextRange(match.range.first, match.range.last + 1)
                        refs += IsabelleReference(element, range, word)
                    }
                    return refs.toTypedArray()
                }
            }
        )
    }

    companion object {
        private val INNER_KEYWORDS = setOf(
            "nat", "int", "bool", "real", "list", "set", "option",
            "True", "False", "if", "then", "else", "let", "in", "case", "of",
            "and", "or", "not", "ALL", "EX", "THE", "SOME"
        )
    }
}
