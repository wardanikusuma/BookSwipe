package com.rany.bookswipenew

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.google.android.material.imageview.ShapeableImageView

class BookKolodaAdapter(
    private val context: Context,
    private val list: List<Book>
) : BaseAdapter() {

    override fun getCount() = list.size
    override fun getItem(position: Int) = list[position]
    override fun getItemId(position: Int) = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_card_book, parent, false)

        val title = view.findViewById<TextView>(R.id.title)
        val author = view.findViewById<TextView>(R.id.author)
        val image = view.findViewById<ShapeableImageView>(R.id.image)

        val book = list[position]

        title.text = book.title
        author.text = book.author

        // LOAD COVER DARI OPENLIBRARY
        val coverUrl = book.getCoverUrl()
        Glide.with(context)
            .load(coverUrl)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(image)

        return view
    }
}
