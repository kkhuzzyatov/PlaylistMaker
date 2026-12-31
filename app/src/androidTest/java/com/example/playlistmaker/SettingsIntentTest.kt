package com.example.playlistmaker

import android.content.ActivityNotFoundException
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.test.platform.app.InstrumentationRegistry
import com.example.playlistmaker.ui.settings.tryOpenExternal
import org.junit.Assert.assertFalse
import org.junit.Test

class SettingsIntentTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun handlesMissingEmailClientAndBrowser() {
        val noHandlers = object : ContextWrapper(context) {
            override fun startActivity(intent: Intent) = throw ActivityNotFoundException()
        }
        assertFalse(noHandlers.tryOpenExternal(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))))
        assertFalse(noHandlers.tryOpenExternal(Intent(Intent.ACTION_VIEW, Uri.parse("https://example.org"))))
    }

    @Test
    fun handlesBlockedIntent() {
        val restricted = object : ContextWrapper(context) {
            override fun startActivity(intent: Intent) = throw SecurityException()
        }
        assertFalse(restricted.tryOpenExternal(Intent(Intent.ACTION_SEND)))
    }
}
