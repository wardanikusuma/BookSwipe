package com.rany.bookswipenew

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SkippedActivity : AppCompatActivity() {

    private lateinit var adapter: SkippedAdapter
    private val gson = Gson()
    private lateinit var books: MutableList<Book>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_skipped_book)

        val rvBooks = findViewById<RecyclerView>(R.id.rvSkippedBooks)
        rvBooks.layoutManager = LinearLayoutManager(this)

        books = getSkippedBooks().toMutableList()

        adapter = SkippedAdapter(
            list = books,
            onClick = { book ->
                val intent = Intent(this, BookDetailActivity2::class.java)
                intent.putExtra("book", book)
                intent.putExtra("from_skipped", true) // ⚡ penting
                startActivity(intent)
            }
        )

        rvBooks.adapter = adapter

        // tombol back
        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }
    }

    private fun getSkippedBooks(): List<Book> {
        val prefs = getSharedPreferences("skipped_books", Context.MODE_PRIVATE)
        val json = prefs.getString("books", null) ?: return emptyList()
        val type = object : TypeToken<List<Book>>() {}.type
        return gson.fromJson(json, type)
    }

    override fun onResume() {
        super.onResume()
        books.clear()
        books.addAll(getSkippedBooks())
        adapter.notifyDataSetChanged()
    }

    val skippedList = BookStorage.skippedBooks
}
