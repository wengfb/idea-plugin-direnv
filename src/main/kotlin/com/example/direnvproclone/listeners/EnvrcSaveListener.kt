package com.example.direnvproclone.listeners

import com.example.direnvproclone.services.DirenvProjectService
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.editor.Document
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.fileEditor.FileDocumentManagerListener
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.vfs.VirtualFile

class EnvrcSaveListener : FileDocumentManagerListener {
    override fun beforeDocumentSaving(document: Document) {
        val file = FileDocumentManager.getInstance().getFile(document) ?: return
        if (file.name != ".envrc") {
            return
        }

        ApplicationManager.getApplication().invokeLater {
            reloadIfProjectRootEnvrc(file)
        }
    }

    private fun reloadIfProjectRootEnvrc(file: VirtualFile) {
        for (project in ProjectManager.getInstance().openProjects) {
            val service = project.getService(DirenvProjectService::class.java)
            val rootEnvrc = service.rootEnvrcPath() ?: continue
            if (file.path == rootEnvrc.toString()) {
                service.reloadFromRootEnvrcAsync(showSuccessNotification = true)
            }
        }
    }
}
