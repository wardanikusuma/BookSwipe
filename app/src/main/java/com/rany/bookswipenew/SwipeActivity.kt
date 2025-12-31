package com.rany.bookswipenew

import OpenLibraryResponse
import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.yalantis.library.Koloda
import com.yalantis.library.KolodaListener
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SwipeActivity : AppCompatActivity() {

    private lateinit var adapter: BookKolodaAdapter
    private val list = mutableListOf<Book>()
    private lateinit var koloda: Koloda
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_swipe)

        // TOOLBAR
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        // KOLODA
        koloda = findViewById(R.id.koloda)
        adapter = BookKolodaAdapter(this, list)
        koloda.adapter = adapter

        fetchBooks()

        koloda.kolodaListener = object : KolodaListener {
            override fun onNewTopCard(position: Int) {}
            override fun onCardDrag(position: Int, cardView: android.view.View, progress: Float) {}

            override fun onCardSwipedLeft(position: Int) {
                val book = list.firstOrNull() ?: return
                saveBook(book, "skipped_books")
                list.removeAt(0) // hapus dari list
                adapter.notifyDataSetChanged()
            }

            override fun onCardSwipedRight(position: Int) {
                val book = list.firstOrNull() ?: return
                saveBook(book, "liked_books")
                list.removeAt(0)
                adapter.notifyDataSetChanged()
            }

            override fun onClickRight(position: Int) {}
            override fun onClickLeft(position: Int) {}
            override fun onCardSingleTap(position: Int) {}
            override fun onCardDoubleTap(position: Int) {}
            override fun onCardLongPress(position: Int) {}
            override fun onEmptyDeck() {}
        }
    }

    private fun fetchBooks() {
        val randomQuery = listOf("fiction", "novel", "romance", "history", "fantasy", "science").random()

        OpenLibraryApiClient.api
            .searchBooks(randomQuery, 1)
            .enqueue(object : Callback<OpenLibraryResponse> {
                override fun onResponse(call: Call<OpenLibraryResponse>, response: Response<OpenLibraryResponse>) {
                    if (!response.isSuccessful) return
                    val docs = response.body()?.docs ?: return
                    val books = docs.mapNotNull { doc ->
                        doc.title?.let { title ->
                            Book(
                                title = title,
                                author = doc.getAuthor(),
                                description = doc.getFirstSentence() ?: "",
                                genre = doc.subject?.firstOrNull() ?: "",
                                coverId = doc.cover_i
                            )
                        }
                    }.filter { it.coverId != null } // hanya buku yg ada cover
                        .shuffled()

                    list.clear()
                    list.addAll(books)
                    adapter.notifyDataSetChanged()
                }

                override fun onFailure(call: Call<OpenLibraryResponse>, t: Throwable) {
                    t.printStackTrace()
                }
            })
    }

    private fun saveBook(book: Book, key: String) {
        val prefs = getSharedPreferences(key, Context.MODE_PRIVATE)
        val json = prefs.getString("books", null)
        val type = object : TypeToken<MutableList<Book>>() {}.type
        val books: MutableList<Book> = if (json != null) gson.fromJson(json, type) else mutableListOf()

        if (books.none { it.title == book.title }) {
            books.add(book)
            prefs.edit().putString("books", gson.toJson(books)).apply()
        }
    }
}
