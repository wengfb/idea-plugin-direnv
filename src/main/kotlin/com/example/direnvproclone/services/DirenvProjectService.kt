package com.example.direnvproclone.services

import com.example.direnvproclone.model.DirenvLoadResult
import com.example.direnvproclone.notifications.DirenvNotifier
import com.example.direnvproclone.util.EnvMergeUtil
import com.intellij.execution.CommonProgramRunConfigurationParameters
import com.intellij.execution.RunManager
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.StoragePathMacros
import com.intellij.openapi.project.Project
import java.nio.file.Path
import java.nio.file.Paths

@State(name = "DirenvProjectServiceState", storages = [Storage(StoragePathMacros.WORKSPACE_FILE)])
@Service(Service.Level.PROJECT)
class DirenvProjectService(private val project: Project) : PersistentStateComponent<DirenvProjectService.StateData> {
    private val direnvCli = DirenvCli()

    private var currentEnvironment: Map<String, String> = emptyMap()
    private var lastImportedEnvironment: Map<String, String> = emptyMap()
    private var state = StateData()

    fun currentEnvironment(): Map<String, String> = currentEnvironment

    override fun getState(): StateData {
        state.lastImportedEnvironment = LinkedHashMap(lastImportedEnvironment)
        return state
    }

    override fun loadState(state: StateData) {
        this.state = state
        lastImportedEnvironment = LinkedHashMap(state.lastImportedEnvironment)
    }

    fun reloadFromRootEnvrc(showSuccessNotification: Boolean): DirenvLoadResult {
        val rootEnvrc = rootEnvrcPath() ?: return DirenvLoadResult.Failure("Project root .envrc was not found.")
        return reloadFromEnvrc(rootEnvrc, showSuccessNotification)
    }

    fun reloadFromRootEnvrcAsync(showSuccessNotification: Boolean) {
        val rootEnvrc = rootEnvrcPath() ?: run {
            DirenvNotifier.error(project, "Project root .envrc was not found.")
            return
        }
        reloadFromEnvrcAsync(rootEnvrc, showSuccessNotification)
    }

    fun reloadFromEnvrc(envrcPath: Path, showSuccessNotification: Boolean): DirenvLoadResult {
        val result = direnvCli.load(envrcPath.parent)
        applyLoadResult(envrcPath, result, showSuccessNotification)
        return result
    }

    fun reloadFromEnvrcAsync(envrcPath: Path, showSuccessNotification: Boolean) {
        ApplicationManager.getApplication().executeOnPooledThread {
            val result = direnvCli.load(envrcPath.parent)
            ApplicationManager.getApplication().invokeLater {
                if (!project.isDisposed) {
                    applyLoadResult(envrcPath, result, showSuccessNotification)
                }
            }
        }
    }

    private fun applyLoadResult(
        envrcPath: Path,
        result: DirenvLoadResult,
        showSuccessNotification: Boolean,
    ) {
        when (result) {
            is DirenvLoadResult.Success -> {
                currentEnvironment = LinkedHashMap(result.environment)
                syncRunConfigurations(result.environment)
                lastImportedEnvironment = LinkedHashMap(result.environment)
                if (showSuccessNotification) {
                    DirenvNotifier.info(project, "Loaded ${result.environment.size} direnv variables from ${envrcPath.fileName}.")
                }
            }

            is DirenvLoadResult.Failure -> {
                if (result.blocked) {
                    DirenvNotifier.warning(project, result.message, result.details)
                } else {
                    DirenvNotifier.error(project, result.message, result.details)
                }
            }
        }
    }

    private fun syncRunConfigurations(imported: Map<String, String>) {
        val runManager = RunManager.getInstance(project)
        for (settings in runManager.allSettings) {
            val configuration = settings.configuration
            if (configuration is CommonProgramRunConfigurationParameters) {
                val existing = configuration.envs
                configuration.setEnvs(EnvMergeUtil.merge(existing, lastImportedEnvironment, imported))
            }
        }
    }

    fun rootEnvrcPath(): Path? {
        val root = project.basePath?.let { Paths.get(it) } ?: return null
        val envrc = root.resolve(".envrc")
        return if (envrc.toFile().isFile) envrc else null
    }

    data class StateData(
        var lastImportedEnvironment: MutableMap<String, String> = linkedMapOf(),
    )
}
