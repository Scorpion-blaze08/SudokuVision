package com.sudoku.vision

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        findViewById<android.widget.Button>(R.id.btnStart).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
        findViewById<android.widget.Button>(R.id.btnLessons).setOnClickListener {
            startActivity(Intent(this, LessonsActivity::class.java))
            finish()
        }
    }
}