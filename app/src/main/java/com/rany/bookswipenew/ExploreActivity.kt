package com.rany.bookswipenew

import OpenLibraryApi
import OpenLibraryResponse
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import toBook

class ExploreActivity : AppCompatActivity() {

    private lateinit var adapter: BookAdapter
    private lateinit var api: OpenLibraryApi
    private var allBooks: List<Book> = emptyList()

    private var currentPage = 1
    private var isLoading = false
    private var isLastPage = false
    private var currentQuery = "fiction"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_explore)

        setupBackButton()
        setupRecyclerView()
        setupRetrofit()
        setupSearch()

        loadBooks(currentQuery, currentPage)
    }

    private fun setupRecyclerView() {
        val rvBooks = findViewById<RecyclerView>(R.id.rvBooks)
        val layoutManager = LinearLayoutManager(this)
        rvBooks.layoutManager = layoutManager

        // 🔥 INI YANG TADI ERROR — SEKARANG AMAN
        adapter = BookAdapter(
            books = mutableListOf(),
            onClick = { clickedBook ->
                val intent = Intent(this, BookDetailActivity::class.java)
                intent.putExtra("book", clickedBook)
                intent.putExtra("from_liked", false)
                startActivity(intent)
            }
        )


        rvBooks.adapter = adapter

        rvBooks.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition =
                    layoutManager.findFirstVisibleItemPosition()

                if (!isLoading && !isLastPage) {
                    if (firstVisibleItemPosition + visibleItemCount >= totalItemCount - 5) {
                        currentPage++
                        loadBooks(currentQuery, currentPage)
                    }
                }
            }
        })
    }

    private fun setupRetrofit() {
        api = Retrofit.Builder()
            .baseUrl("https://openlibrary.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenLibraryApi::class.java)
    }

    private fun loadBooks(query: String, page: Int = 1) {
        isLoading = true
        currentQuery = query

        api.searchBooks(query, page)
            .enqueue(object : Callback<OpenLibraryResponse> {

                override fun onResponse(
                    call: Call<OpenLibraryResponse>,
                    response: Response<OpenLibraryResponse>
                ) {
                    if (response.isSuccessful) {
                        val newBooks = response.body()?.docs?.map { it.toBook() } ?: emptyList()

                        // 🔥 Tambahkan log ini
                        Log.d("EXPLORE_API", "Jumlah buku dari API: ${newBooks.size}")
                        newBooks.forEach { Log.d("EXPLORE_API", it.title) }

                        allBooks = if (page == 1) newBooks else allBooks + newBooks
                        adapter.setBooks(allBooks)

                        if (newBooks.isEmpty()) isLastPage = true
                        isLoading = false
                    } else {
                        Log.d("EXPLORE_API", "Response gagal: ${response.errorBody()?.string()}")
                        isLoading = false
                    }
                }

                override fun onFailure(call: Call<OpenLibraryResponse>, t: Throwable) {
                    Log.e("EXPLORE_API", "Gagal panggil API: ${t.message}")
                    isLoading = false
                }
            })
    }

    private fun setupSearch() {
        val etSearch = findViewById<EditText>(R.id.etSearch)

        etSearch.addTextChangedListener {
            val keyword = it.toString().trim()

            if (keyword.length >= 3) {
                currentPage = 1
                isLastPage = false
                loadBooks(keyword, currentPage)
            } else if (keyword.isEmpty()) {
                adapter.setBooks(allBooks)
            }
        }
    }

    private fun setupBackButton() {
        val ivBack = findViewById<ImageView>(R.id.ivBack)
        ivBack.setOnClickListener { finish() }
    }
}
