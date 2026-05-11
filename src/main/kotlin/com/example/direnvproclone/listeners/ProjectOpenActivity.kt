package com.example.direnvproclone.listeners

import com.example.direnvproclone.notifications.DirenvNotifier
import com.example.direnvproclone.services.DirenvProjectService
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity

class ProjectOpenActivity : ProjectActivity {
    override suspend fun execute(project: Project) {
        val service = project.getService(DirenvProjectService::class.java)
        if (service.rootEnvrcPath() != null) {
            DirenvNotifier.rootEnvrcDetected(project) {
                service.reloadFromRootEnvrcAsync(showSuccessNotification = true)
            }
        }
    }
}
