package com.example.direnvproclone.services

import com.example.direnvproclone.model.DirenvLoadResult
import com.example.direnvproclone.util.DirenvJsonParser
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.CapturingProcessHandler
import java.nio.file.Path
import java.util.concurrent.TimeUnit

class DirenvCli {
    fun load(workingDirectory: Path): DirenvLoadResult {
        val commandLine = GeneralCommandLine("direnv", "export", "json")
            .withWorkDirectory(workingDirectory.toString())

        return try {
            val processOutput = CapturingProcessHandler(commandLine).runProcess(TimeUnit.SECONDS.toMillis(10).toInt())
            when {
                processOutput.isTimeout -> DirenvLoadResult.Failure(
                    message = "Timed out while loading direnv environment.",
                )

                processOutput.exitCode != 0 -> {
                    val stderr = processOutput.stderr.trim()
                    DirenvLoadResult.Failure(
                        message = if (stderr.contains("blocked", ignoreCase = true) || stderr.contains("allow", ignoreCase = true)) {
                            "The selected .envrc is not allowed by direnv."
                        } else {
                            "direnv export json failed."
                        },
                        details = stderr.ifBlank { processOutput.stdout.trim() }.ifBlank { null },
                        blocked = stderr.contains("blocked", ignoreCase = true) || stderr.contains("allow", ignoreCase = true),
                    )
                }

                else -> {
                    val environment = DirenvJsonParser.parseEnvironment(processOutput.stdout)
                    DirenvLoadResult.Success(environment, workingDirectory.resolve(".envrc").toString())
                }
            }
        } catch (exception: Exception) {
            DirenvLoadResult.Failure(
                message = "Unable to execute direnv.",
                details = exception.message,
            )
        }
    }
}
