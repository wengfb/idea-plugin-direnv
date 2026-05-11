package com.example.direnvproclone.notifications

import com.intellij.notification.NotificationAction
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.project.Project

object DirenvNotifier {
    private const val GROUP_ID = "Direnv IntelliJ Plugin"

    fun info(project: Project, message: String) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup(GROUP_ID)
            .createNotification(message, NotificationType.INFORMATION)
            .notify(project)
    }

    fun warning(project: Project, message: String, details: String? = null) {
        val content = details?.takeIf { it.isNotBlank() }?.let { "$message\n$it" } ?: message
        NotificationGroupManager.getInstance()
            .getNotificationGroup(GROUP_ID)
            .createNotification(content, NotificationType.WARNING)
            .notify(project)
    }

    fun error(project: Project, message: String, details: String? = null) {
        val content = details?.takeIf { it.isNotBlank() }?.let { "$message\n$it" } ?: message
        NotificationGroupManager.getInstance()
            .getNotificationGroup(GROUP_ID)
            .createNotification(content, NotificationType.ERROR)
            .notify(project)
    }

    fun rootEnvrcDetected(project: Project, onLoad: () -> Unit) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup(GROUP_ID)
            .createNotification("Detected .envrc in the project root.", NotificationType.INFORMATION)
            .addAction(NotificationAction.createSimpleExpiring("Load now") { onLoad() })
            .notify(project)
    }
}
