package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AssetShayariRepository
import com.example.data.Shayari
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Urdu Shayari title`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("اردو شاعری", appName)
    }

    @Test
    fun `repository loads 2000 unique shayari and last shayari has Qamar Zaman`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = AssetShayariRepository(context)
        val allShayari = repository.getAllShayari()

        assertEquals(2000, allShayari.size)
        assertEquals(1, allShayari.first().id)
        assertEquals(2000, allShayari.last().id)

        val uniqueTexts = allShayari.map { it.text }.toSet()
        assertEquals(2000, uniqueTexts.size)

        val lastShayari = allShayari.last()
        assertTrue(lastShayari.isFinale)
        assertTrue(lastShayari.text.contains(Shayari.QAMAR_ZAMAN))
        assertEquals(Shayari.QAMAR_ZAMAN, lastShayari.poet)
    }
}
