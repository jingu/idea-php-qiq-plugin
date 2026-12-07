package io.github.jingu.idea_qiq_plugin.testutil

import com.intellij.openapi.project.Project
import com.intellij.testFramework.fixtures.IdeaProjectTestFixture
import com.intellij.testFramework.fixtures.IdeaTestFixtureFactory
import com.intellij.testFramework.runInEdtAndWait
import org.junit.jupiter.api.extension.AfterAllCallback
import org.junit.jupiter.api.extension.BeforeAllCallback
import org.junit.jupiter.api.extension.ExtensionContext
import org.junit.jupiter.api.extension.ParameterContext
import org.junit.jupiter.api.extension.ParameterResolver

/**
 * Class-scoped project resolved as a `Project` test-method parameter.
 *
 * Stands in for the platform's `ProjectExtension`, which was removed in 2026.3.
 * Its replacement (`projectFixture()`) needs `TestFixtureExtension`, which is
 * internal in 2024.2 and no longer part of `@TestApplication` in 2026.3, so no
 * single declaration works on both. `IdeaTestFixtureFactory` is stable across
 * that range. A heavy fixture is used because a light project is kept for reuse
 * and is reported as leaked by the JUnit 5 test application.
 *
 * Register as a static field after `TestApplicationExtension`.
 */
class TestProjectExtension : BeforeAllCallback, AfterAllCallback, ParameterResolver {

    private var fixture: IdeaProjectTestFixture? = null

    override fun beforeAll(context: ExtensionContext) {
        val created = IdeaTestFixtureFactory.getFixtureFactory()
            .createFixtureBuilder(context.displayName)
            .fixture
        runInEdtAndWait { created.setUp() }
        fixture = created
    }

    override fun afterAll(context: ExtensionContext) {
        val created = fixture ?: return
        fixture = null
        runInEdtAndWait { created.tearDown() }
    }

    override fun supportsParameter(parameterContext: ParameterContext, extensionContext: ExtensionContext): Boolean =
        parameterContext.parameter.type == Project::class.java

    override fun resolveParameter(parameterContext: ParameterContext, extensionContext: ExtensionContext): Any =
        checkNotNull(fixture) { "TestProjectExtension is not set up" }.project
}
