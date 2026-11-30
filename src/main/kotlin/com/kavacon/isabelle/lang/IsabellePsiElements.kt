package com.kavacon.isabelle.lang

import com.intellij.extapi.psi.ASTWrapperPsiElement
import com.intellij.extapi.psi.PsiFileBase
import com.intellij.lang.ASTNode
import com.intellij.openapi.fileTypes.FileType
import com.intellij.psi.ContributedReferenceHost
import com.intellij.psi.FileViewProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiNameIdentifierOwner
import com.intellij.psi.PsiReference
import com.intellij.psi.impl.source.resolve.reference.ReferenceProvidersRegistry
import com.intellij.psi.impl.source.tree.LeafPsiElement
import com.intellij.psi.util.PsiTreeUtil

class IsabelleFile(viewProvider: FileViewProvider) : PsiFileBase(viewProvider, IsabelleLanguage) {
    override fun getFileType(): FileType = IsabelleFileType
    override fun toString(): String = "Isabelle Theory File"

    fun getTheoryDeclaration(): IsabelleTheoryDecl? =
        PsiTreeUtil.findChildOfType(this, IsabelleTheoryDecl::class.java)

    fun getDeclarations(): List<IsabelleDeclarationElement> =
        PsiTreeUtil.findChildrenOfType(this, IsabelleDeclarationElement::class.java).toList()
}

open class IsabellePsiElement(node: ASTNode) : ASTWrapperPsiElement(node)

abstract class IsabelleDeclarationElement(node: ASTNode) : IsabellePsiElement(node), PsiNameIdentifierOwner {
    override fun getNameIdentifier(): PsiElement? {
        var child = node.firstChildNode
        while (child != null) {
            if (child.elementType == IsabelleTokenTypes.IDENTIFIER ||
                child.elementType == IsabelleTokenTypes.SCHEMATIC_VAR) {
                return child.psi
            }
            child = child.treeNext
        }
        return null
    }

    override fun getName(): String? = nameIdentifier?.text

    override fun setName(name: String): PsiElement {
        val id = nameIdentifier
        if (id is LeafPsiElement) {
            id.replaceWithText(name)
        }
        return this
    }

    abstract fun getKindLabel(): String
}

class IsabelleTheoryDecl(node: ASTNode) : IsabelleDeclarationElement(node) {
    override fun getKindLabel(): String = "theory"
}

class IsabelleLemmaDecl(node: ASTNode) : IsabelleDeclarationElement(node) {
    override fun getKindLabel(): String {
        val first = node.firstChildNode?.text ?: "lemma"
        return first
    }
}

class IsabelleDefinitionDecl(node: ASTNode) : IsabelleDeclarationElement(node) {
    override fun getKindLabel(): String = node.firstChildNode?.text ?: "definition"
}

class IsabelleFixDecl(node: ASTNode) : IsabelleDeclarationElement(node) {
    override fun getKindLabel(): String = "fix"
}

class IsabelleAssumeDecl(node: ASTNode) : IsabelleDeclarationElement(node) {
    override fun getKindLabel(): String = "assume"
}

class IsabelleHaveDecl(node: ASTNode) : IsabelleDeclarationElement(node) {
    override fun getKindLabel(): String = node.firstChildNode?.text ?: "have"
}

class IsabelleProofBlock(node: ASTNode) : IsabellePsiElement(node)

class IsabelleProofStep(node: ASTNode) : IsabellePsiElement(node)

class IsabelleImportClause(node: ASTNode) : IsabellePsiElement(node)

class IsabelleReferenceElement(node: ASTNode) : IsabellePsiElement(node), ContributedReferenceHost {
    override fun getReferences(): Array<PsiReference> =
        ReferenceProvidersRegistry.getReferencesFromProviders(this)
}

class IsabelleInnerSyntaxElement(node: ASTNode) : IsabellePsiElement(node), ContributedReferenceHost {
    override fun getReferences(): Array<PsiReference> =
        ReferenceProvidersRegistry.getReferencesFromProviders(this)
}
