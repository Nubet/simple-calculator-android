package norbertfila.com

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class ApplicationIdTest {
    @Test
    fun applicationIdMatchesPackage() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("norbertfila.com", appContext.packageName)
    }
}
