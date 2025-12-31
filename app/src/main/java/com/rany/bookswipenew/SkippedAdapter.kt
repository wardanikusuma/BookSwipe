package com.rany.bookswipenew

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class SkippedAdapter(
    private val list: MutableList<Book>,
    private val onClick: (Book) -> Unit
) : RecyclerView.Adapter<SkippedAdapter.ViewHolder>() {

    inner class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val cover: ImageView = v.findViewById(R.id.ivCover)
        val title: TextView = v.findViewById(R.id.tvTitle)
        val author: TextView = v.findViewById(R.id.tvAuthor)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book_skipped, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val book = list[position]
        holder.title.text = book.title
        holder.author.text = book.author

        // Glide dengan URL dari coverId Open Library
        val coverUrl = book.coverId?.let { "https://covers.openlibrary.org/b/id/$it-L.jpg" }
        Glide.with(holder.itemView.context)
            .load(coverUrl)
            .placeholder(R.drawable.ic_book_placeholder)
            .error(R.drawable.ic_book_placeholder)
            .into(holder.cover)

        holder.itemView.setOnClickListener { onClick(book) }
    }

    override fun getItemCount() = list.size
}
