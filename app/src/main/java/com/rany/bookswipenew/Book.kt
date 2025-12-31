package com.rany.bookswipenew

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Book(
    val title: String,
    val author: String,
    val description: String = "",
    val genre: String = "",
    val coverId: Int? = null
) : Parcelable {

    fun getCoverUrl(): String? {
        return coverId?.let { "https://covers.openlibrary.org/b/id/$it-L.jpg" }
    }
}
