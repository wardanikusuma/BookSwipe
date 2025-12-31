package com.rany.bookswipenew

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ProfileActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etBio: EditText
    private lateinit var btnEdit: Button
    private lateinit var tvLiked: TextView
    private lateinit var tvSkipped: TextView
    private lateinit var tvSwipes: TextView
    private lateinit var ivBack: ImageView

    private val gson = Gson()
    private var isEdit = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        etName = findViewById(R.id.etName)
        etBio = findViewById(R.id.etBio)
        btnEdit = findViewById(R.id.btnEdit)
        tvLiked = findViewById(R.id.tvLiked)
        tvSkipped = findViewById(R.id.tvSkipped)
        tvSwipes = findViewById(R.id.tvSwipes)
        ivBack = findViewById(R.id.ivBack)

        loadProfile()
        loadStats()
        enableEdit(false)

        btnEdit.setOnClickListener {
            if (!isEdit) {
                enableEdit(true)
                btnEdit.text = "Save"
            } else {
                saveProfile()
                enableEdit(false)
                btnEdit.text = "Edit Profile"
            }
            isEdit = !isEdit
        }

        ivBack.setOnClickListener {
            finish()
        }
    }

    private fun enableEdit(status: Boolean) {
        etName.isEnabled = status
        etBio.isEnabled = status
    }

    private fun saveProfile() {
        val sp = getSharedPreferences("profile", Context.MODE_PRIVATE)
        sp.edit()
            .putString("name", etName.text.toString())
            .putString("bio", etBio.text.toString())
            .apply()
        loadProfile()
    }

    private fun loadProfile() {
        val sp = getSharedPreferences("profile", Context.MODE_PRIVATE)
        etName.setText(sp.getString("name", "BookSwipe User"))
        etBio.setText(sp.getString("bio", "Swipe books & discover new reads ✨"))
    }

    private fun loadStats() {
        val likedCount = getBookCount("liked_books")
        val skippedCount = getBookCount("skipped_books")
        val totalSwipes = likedCount + skippedCount

        tvLiked.text = "❤️ $likedCount"
        tvSkipped.text = "❌ $skippedCount"
        tvSwipes.text = "\uD83D\uDCD6 $totalSwipes"
    }

    private fun getBookCount(key: String): Int {
        val sp = getSharedPreferences(key, Context.MODE_PRIVATE)
        val json = sp.getString("books", null) ?: return 0
        val type = object : TypeToken<List<Book>>() {}.type
        val books: List<Book> = gson.fromJson(json, type)
        return books.size
    }
}
