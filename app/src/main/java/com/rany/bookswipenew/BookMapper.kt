import com.rany.bookswipenew.Book

fun BookDoc.toBook(): Book {
    return Book(
        title = title ?: "Unknown Title",
        author = author_name?.joinToString(", ") ?: "Unknown Author",
        description = first_sentence?.toString() ?: "",
        genre = subject?.firstOrNull() ?: "",
        coverId = cover_i // pastikan Book.coverId: Int? & BookDoc.cover_i: Int?
    )
}

