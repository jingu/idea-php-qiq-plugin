package io.github.jingu.idea_qiq_plugin.fixture

import com.intellij.injected.editor.EditorWindow
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.jetbrains.php.lang.PhpLanguage

/**
 * An empty tag must already host the PHP injection. Otherwise completion sees
 * the injection only in the dummy-identifier copy and hands contributors the
 * host editor together with an offset inside the injected file.
 */
class QiqEmptyTagInjectionFixtureTest : BasePlatformTestCase() {

    private fun assertCaretInPhpInjection(text: String) {
        // The fixture opens the injected editor when the caret sits inside an
        // injection, using the same lookup completion relies on.
        myFixture.configureByText("page.qiq", text)
        val editor = myFixture.editor
        assertTrue("caret is not inside a PHP injection in: $text", editor is EditorWindow)
        assertEquals(PhpLanguage.INSTANCE, (editor as EditorWindow).injectedFile.language)
    }

    fun testEmptyCodeTag() = assertCaretInPhpInjection("{{ <caret> }}")

    fun testEmptyRawEchoTag() = assertCaretInPhpInjection("{{= <caret> }}")

    fun testEmptyEscapeTag() = assertCaretInPhpInjection("{{h <caret> }}")
}
