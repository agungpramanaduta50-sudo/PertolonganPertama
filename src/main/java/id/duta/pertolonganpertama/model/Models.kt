package id.duta.pertolonganpertama.model

data class Contact(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val phone: String,
    val relation: String
)

data class SearchRecord(
    val id: String = java.util.UUID.randomUUID().toString(),
    val query: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class Guide(
    val id: String,
    val title: String,
    val category: String,
    val steps: List<String>,
    val imageResName: String? = null
)
