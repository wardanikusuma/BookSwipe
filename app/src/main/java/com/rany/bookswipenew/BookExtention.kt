package com.rany.bookswipenew

fun Book.getCoverUrl(): String? {
    return coverId?.let {
        "https://covers.openlibrary.org/b/id/$it-M.jpg"
    }
}
