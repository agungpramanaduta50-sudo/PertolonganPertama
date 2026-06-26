package id.duta.pertolonganpertama.util

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import id.duta.pertolonganpertama.model.Contact
import id.duta.pertolonganpertama.model.SearchRecord

class StorageUtil(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("first_aid_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveContacts(contacts: List<Contact>) {
        val json = gson.toJson(contacts)
        prefs.edit().putString("emergency_contacts", json).apply()
    }

    fun getContacts(): List<Contact> {
        val json = prefs.getString("emergency_contacts", "[]")
        val type = object : TypeToken<List<Contact>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun addSearchRecord(query: String) {
        if (query.isBlank()) return
        val records = getSearchHistory().toMutableList()
        // Remove existing identical query if any, to put it at the top
        records.removeAll { it.query.equals(query, ignoreCase = true) }
        records.add(0, SearchRecord(query = query))
        
        // keep only last 20
        val limited = if (records.size > 20) records.take(20) else records
        val json = gson.toJson(limited)
        prefs.edit().putString("search_history", json).apply()
    }

    fun getSearchHistory(): List<SearchRecord> {
        val json = prefs.getString("search_history", "[]")
        val type = object : TypeToken<List<SearchRecord>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
}
