package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

interface ShayariRepository {
    suspend fun getAllShayari(): List<Shayari>
}

class AssetShayariRepository(
    private val context: Context
) : ShayariRepository {

    @Volatile
    private var cachedList: List<Shayari>? = null

    override suspend fun getAllShayari(): List<Shayari> {
        cachedList?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedList?.let { return@withContext it }
            val jsonString = context.assets.open(ASSET_FILE_NAME)
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            val result = ArrayList<Shayari>(jsonArray.length())
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                result.add(
                    Shayari(
                        id = obj.getInt("id"),
                        category = obj.getString("category"),
                        text = obj.getString("text"),
                        poet = obj.getString("poet")
                    )
                )
            }
            cachedList = result
            result
        }
    }

    companion object {
        const val ASSET_FILE_NAME = "shayari_2000.json"
    }
}
