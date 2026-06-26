package id.duta.pertolonganpertama.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import id.duta.pertolonganpertama.model.Guide
import java.io.InputStreamReader

object GuideRepository {
    private var guides: List<Guide> = emptyList()

    fun loadGuides(context: Context) {
        if (guides.isNotEmpty()) return
        try {
            val inputStream = context.assets.open("guides.json")
            val reader = InputStreamReader(inputStream)
            val type = object : TypeToken<List<Guide>>() {}.type
            guides = Gson().fromJson(reader, type) ?: emptyList()
            reader.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getAllGuides(): List<Guide> = guides

    fun searchGuides(query: String): List<Guide> {
        if (query.isBlank()) return guides
        val lowerQuery = query.lowercase()
        return guides.filter {
            it.title.lowercase().contains(lowerQuery) || it.category.lowercase().contains(lowerQuery)
        }
    }

    fun getGuideById(id: String): Guide? {
        return guides.find { it.id == id }
    }
}
