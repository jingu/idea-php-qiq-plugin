package io.github.jingu.idea_qiq_plugin.testutil

import com.intellij.testFramework.LoggedErrorProcessor
import org.junit.platform.launcher.TestExecutionListener
import org.junit.platform.launcher.TestPlan

/**
 * Keeps one known test-environment error from failing the suite on 2026.3.
 *
 * In the 2026.3 test runtime the bundled JavaScript plugin derives its install
 * folder from the location of its module jars (now under `lib/modules/`) and
 * cannot find or refresh its bundled type libraries, so its bundled-library
 * folder logs `[jsLanguageServicesImpl] ...` errors while files and projects
 * open. The installed IDE resolves the folder correctly. Only errors with that
 * prefix are downgraded to log entries; every other logged error still fails
 * the test.
 *
 * Registered via META-INF/services. The process-wide
 * `LoggedErrorProcessor.executeWith(processor): AccessToken` exists only from
 * 2026.x, so it is looked up reflectively; 2024.2 does not need the workaround.
 */
class IgnoreJsBundledLibraryErrors : TestExecutionListener {

    override fun testPlanExecutionStarted(testPlan: TestPlan) {
        val install = runCatching {
            LoggedErrorProcessor::class.java.getMethod("executeWith", LoggedErrorProcessor::class.java)
        }.getOrNull() ?: return
        install.invoke(null, Processor)
    }

    private object Processor : LoggedErrorProcessor() {
        override fun processError(
            category: String,
            message: String,
            details: Array<out String>,
            t: Throwable?,
        ): Set<Action> =
            if (message.startsWith("[jsLanguageServicesImpl] ")) {
                setOf(Action.LOG)
            } else {
                super.processError(category, message, details, t)
            }
    }
}
