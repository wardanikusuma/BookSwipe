package com.rany.bookswipenew

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)

        // Atur padding sesuai systemBars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Pastikan semua ID ada di layout
        val cardSwipe = findViewById<View>(R.id.cardSwipe)
        val cardLiked = findViewById<View>(R.id.cardLiked)
        val cardExplore = findViewById<View>(R.id.cardExplore)
        val cardProfile = findViewById<View>(R.id.cardProfile)
        val cardSkipped = findViewById<View>(R.id.cardSkipped)

        cardSwipe.setOnClickListener {
            startActivity(Intent(this, SwipeActivity::class.java))
        }

        cardLiked.setOnClickListener {
            startActivity(Intent(this, LikedBooksActivity::class.java))
        }

        cardExplore.setOnClickListener {
            startActivity(Intent(this, ExploreActivity::class.java))
        }

        cardProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        cardSwipe.setOnClickListener {
            val intent = Intent(this, SwipeActivity::class.java)
            startActivity(intent)
        }

        cardSkipped.setOnClickListener {
            startActivity(Intent(this, SkippedActivity::class.java))
        }

    }
}
