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

class LikedBooksActivity : AppCompatActivity() {

    private lateinit var adapter: BookAdapter
    private val gson = Gson()
    private lateinit var books: MutableList<Book>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_liked_book)

        val rvBooks = findViewById<RecyclerView>(R.id.rvLikedBooks)
        rvBooks.layoutManager = LinearLayoutManager(this)

        books = getLikedBooks().toMutableList()

        adapter = BookAdapter(
            books = books,
            onClick = { book ->
                val intent = Intent(this, BookDetailActivity::class.java)
                intent.putExtra("book", book)
                intent.putExtra("from_liked", true)
                startActivity(intent)
            }
        )

        rvBooks.adapter = adapter

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }
    }

    private fun getLikedBooks(): List<Book> {
        val prefs = getSharedPreferences("liked_books", Context.MODE_PRIVATE)
        val json = prefs.getString("books", null) ?: return emptyList()

        val type = object : TypeToken<List<Book>>() {}.type
        return gson.fromJson(json, type)
    }

    override fun onResume() {
        super.onResume()

        books.clear()
        books.addAll(getLikedBooks())
        adapter.notifyDataSetChanged()
    }

    val likedList = BookStorage.likedBooks





}
