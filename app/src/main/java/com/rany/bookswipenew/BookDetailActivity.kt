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

class BookDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_detail)

        // 🔹 TOOLBAR
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.apply {
            title = "Detail Buku"
            setDisplayHomeAsUpEnabled(true)
        }

        val book = intent.getParcelableExtra<Book>("book") ?: return
        val fromLiked = intent.getBooleanExtra("from_liked", false)

        val ivCover = findViewById<ImageView>(R.id.ivCover)
        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        val tvAuthor = findViewById<TextView>(R.id.tvAuthor)
        val tvGenre = findViewById<TextView>(R.id.tvGenre)
        val tvDescription = findViewById<TextView>(R.id.tvDescription)
        val btnSave = findViewById<Button>(R.id.btnSave)

        tvTitle.text = book.title
        tvAuthor.text = "Author: ${book.author}"
        tvGenre.text = "Genre: ${book.genre.ifEmpty { "-" }}"
        tvDescription.text =
            if (book.description.isNotEmpty())
                book.description
            else
                "No description available."

        book.getCoverUrl()?.let {
            Glide.with(this)
                .load(it)
                .placeholder(R.drawable.ic_book_placeholder)
                .error(R.drawable.ic_book_placeholder)
                .centerInside()
                .into(ivCover)
        }

        // 🔥 BEDAIN TOMBOL
        if (fromLiked) {
            btnSave.text = "Hapus dari daftar suka"
            btnSave.setOnClickListener {
                removeBook(book)
                finish()
            }
        } else {
            btnSave.text = "Simpan"
            btnSave.setOnClickListener {
                saveBook(book)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    // 🔹 SIMPAN
    private fun saveBook(book: Book) {
        val prefs = getSharedPreferences("liked_books", Context.MODE_PRIVATE)
        val gson = Gson()
        val json = prefs.getString("books", null)
        val type = object : TypeToken<MutableList<Book>>() {}.type

        val books: MutableList<Book> =
            if (json != null) gson.fromJson(json, type) else mutableListOf()

        if (books.any { it.title == book.title }) {
            Toast.makeText(this, "Buku sudah disimpan", Toast.LENGTH_SHORT).show()
            return
        }

        books.add(book)
        prefs.edit().putString("books", gson.toJson(books)).apply()
        Toast.makeText(this, "Buku berhasil disimpan", Toast.LENGTH_SHORT).show()
    }

    // 🔹 HAPUS
    private fun removeBook(book: Book) {
        val prefs = getSharedPreferences("liked_books", Context.MODE_PRIVATE)
        val gson = Gson()
        val json = prefs.getString("books", null) ?: return
        val type = object : TypeToken<MutableList<Book>>() {}.type

        val books: MutableList<Book> = gson.fromJson(json, type)
        books.removeAll { it.title == book.title }

        prefs.edit().putString("books", gson.toJson(books)).apply()

        setResult(RESULT_OK) // 🔥 PENTING
        Toast.makeText(this, "Buku dihapus dari daftar suka", Toast.LENGTH_SHORT).show()
    }

}
