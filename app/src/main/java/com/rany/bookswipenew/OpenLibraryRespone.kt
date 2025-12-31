data class OpenLibraryResponse(
    val docs: List<BookDoc>
)

data class BookDoc(
    val title: String?,
    val author_name: List<String>?,
    val first_sentence: Any?,
    val subject: List<String>?,
    val cover_i: Int?
) {
    fun getAuthor(): String = author_name?.joinToString(", ") ?: "Unknown"
    fun getFirstSentence(): String = when (first_sentence) {
        is String -> first_sentence
        is Map<*, *> -> (first_sentence as Map<*, *>)["value"] as? String ?: ""
        else -> ""
    }
    fun getCoverUrl(): String? = cover_i?.let { "https://covers.openlibrary.org/b/id/$it-L.jpg" }
}
