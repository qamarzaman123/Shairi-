package com.example

import com.example.data.Shayari
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExampleUnitTest {

    @Test
    fun shayariDataset_hasExactly2000UniqueEntries_andLastHasQamarZaman() {
        val assetFile = File("src/main/assets/shayari_2000.json").takeIf { it.exists() }
            ?: File("app/src/main/assets/shayari_2000.json")
        assertTrue("shayari_2000.json must exist", assetFile.exists())

        val jsonText = assetFile.readText(Charsets.UTF_8)
        val entryRegex = Regex(
            """\{"id":(\d+),"category":"((?:[^"\\]|\\.)*)","text":"((?:[^"\\]|\\.)*)","poet":"((?:[^"\\]|\\.)*)"\}"""
        )
        val shayariList = entryRegex.findAll(jsonText).map { match ->
            Shayari(
                id = match.groupValues[1].toInt(),
                category = match.groupValues[2],
                text = match.groupValues[3].replace("\\n", "\n"),
                poet = match.groupValues[4]
            )
        }.toList()

        assertEquals(2000, shayariList.size)
        assertEquals(1, shayariList.first().id)
        assertEquals(2000, shayariList.last().id)
        assertEquals(2000, shayariList.map { it.id }.toSet().size)
        assertEquals(2000, shayariList.map { it.text }.toSet().size)
        assertTrue(shayariList.all { it.text.isNotBlank() && it.category.isNotBlank() })

        val lastShayari = shayariList.last()
        assertTrue(lastShayari.isFinale)
        assertTrue(lastShayari.text.contains("قمر زمان"))
        assertEquals("قمر زمان", lastShayari.poet)
    }
}
