package com.kavacon.isabelle.resolve

import com.intellij.navigation.ChooseByNameContributorEx
import com.intellij.navigation.ItemPresentation
import com.intellij.navigation.NavigationItem
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiManager
import com.intellij.psi.search.FilenameIndex
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.util.Processor
import com.intellij.util.indexing.FindSymbolParameters
import com.intellij.util.indexing.IdFilter
import com.kavacon.isabelle.lang.IsabelleDeclarationElement
import com.kavacon.isabelle.lang.IsabelleFile
import com.kavacon.isabelle.lang.IsabelleIcons
import javax.swing.Icon

class IsabelleChooseByNameContributor : ChooseByNameContributorEx {
    override fun processNames(processor: Processor<in String>, scope: GlobalSearchScope, filter: IdFilter?) {
        val project = scope.project ?: return
        val psiManager = PsiManager.getInstance(project)
        for (vFile in FilenameIndex.getAllFilesByExt(project, "thy", scope)) {
            val file = psiManager.findFile(vFile) as? IsabelleFile ?: continue
            for (decl in file.getDeclarations()) {
                val name = decl.name ?: continue
                if (!processor.process(name)) return
            }
        }
    }

    override fun processElementsWithName(
        name: String,
        processor: Processor<in NavigationItem>,
        parameters: FindSymbolParameters
    ) {
        val project = parameters.project
        val psiManager = PsiManager.getInstance(project)
        for (vFile in FilenameIndex.getAllFilesByExt(project, "thy", parameters.searchScope)) {
            val file = psiManager.findFile(vFile) as? IsabelleFile ?: continue
            for (decl in file.getDeclarations()) {
                if (decl.name == name) {
                    if (!processor.process(IsabelleNavigationItem(decl))) return
                }
            }
        }
    }
}

private class IsabelleNavigationItem(
    private val decl: IsabelleDeclarationElement
) : NavigationItem, PsiElement by decl {
    override fun getName(): String? = decl.name
    override fun navigate(requestFocus: Boolean) = decl.navigate(requestFocus)
    override fun canNavigate(): Boolean = decl.canNavigate()
    override fun canNavigateToSource(): Boolean = decl.canNavigateToSource()

    override fun getPresentation(): ItemPresentation = object : ItemPresentation {
        override fun getPresentableText(): String = "${decl.getKindLabel()} ${decl.name ?: "<unnamed>"}"
        override fun getLocationString(): String = decl.containingFile?.name ?: ""
        override fun getIcon(unused: Boolean): Icon = IsabelleIcons.FILE
    }
}
