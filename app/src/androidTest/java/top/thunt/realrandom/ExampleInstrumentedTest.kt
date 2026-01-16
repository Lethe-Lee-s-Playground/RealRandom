package top.thunt.realrandom

import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*
import uniffi.realrandom.getRandomU64
import uniffi.realrandom.pushEntrophy

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("top.thunt.realrandom", appContext.packageName)

        pushEntrophy(1234u,36u,243523u, System.nanoTime().toULong())

        for(i in 0..10){
            Log.d("FFiRandom", "random: ${getRandomU64()}")
        }
    }
}