package com.kavacon.isabelle.actions

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.kavacon.isabelle.lang.IsabelleFileType
import com.kavacon.isabelle.proof.IsabelleProofSessionService

abstract class BaseIsabelleProofAction : AnAction() {
    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE)
        val editor = e.getData(CommonDataKeys.EDITOR)
        e.presentation.isEnabledAndVisible =
            editor != null && file != null && file.fileType == IsabelleFileType
    }
}

class StepForwardAction : BaseIsabelleProofAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        project.getService(IsabelleProofSessionService::class.java).stepForward(editor)
    }
}

class StepBackAction : BaseIsabelleProofAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        project.getService(IsabelleProofSessionService::class.java).stepBack(editor)
    }
}

class StepToCaretAction : BaseIsabelleProofAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        project.getService(IsabelleProofSessionService::class.java).stepToCaret(editor)
    }
}

class ResetProofAction : BaseIsabelleProofAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        project.getService(IsabelleProofSessionService::class.java).reset(editor)
    }
}
