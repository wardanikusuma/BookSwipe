package com.rany.bookswipenew

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlin.sequences.ifEmpty

class BookDetailActivity2 : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_detail2)

        val toolbar = findViewById<Toolbar>(R.id.toolbarSkipped)
        setSupportActionBar(toolbar)
        supportActionBar?.apply {
            title = "Detail Buku"
            setDisplayHomeAsUpEnabled(true)
        }

        val book = intent.getParcelableExtra<Book>("book") ?: return

        val ivCover = findViewById<ImageView>(R.id.ivCoverSkipped)
        val tvTitle = findViewById<TextView>(R.id.tvTitleSkipped)
        val tvAuthor = findViewById<TextView>(R.id.tvAuthorSkipped)
        val tvGenre = findViewById<TextView>(R.id.tvGenreSkipped)
        val tvDescription = findViewById<TextView>(R.id.tvDescriptionSkipped)
        val btnRemove = findViewById<Button>(R.id.btnRemoveSkipped)

        tvTitle.text = book.title
        tvAuthor.text = "Author: ${book.author}"
        tvGenre.text = "Genre: ${book.genre.ifEmpty { "-" }}"
        tvDescription.text = if (book.description.isNotEmpty()) book.description else "No description available."

        // Glide load cover dari coverId
        val coverUrl = book.coverId?.let { "https://covers.openlibrary.org/b/id/$it-L.jpg" }
        Glide.with(this)
            .load(coverUrl)
            .placeholder(R.drawable.ic_book_placeholder)
            .error(R.drawable.ic_book_placeholder)
            .centerInside()
            .into(ivCover)

        btnRemove.setOnClickListener {
            removeSkippedBook(book)
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun removeSkippedBook(book: Book) {
        val prefs = getSharedPreferences("skipped_books", Context.MODE_PRIVATE)
        val gson = Gson()
        val json = prefs.getString("books", null) ?: return
        val type = object : TypeToken<MutableList<Book>>() {}.type

        val books: MutableList<Book> = gson.fromJson(json, type)
        books.removeAll { it.title == book.title }

        prefs.edit().putString("books", gson.toJson(books)).apply()
        Toast.makeText(this, "Buku dihapus dari daftar skip", Toast.LENGTH_SHORT).show()
    }
}
