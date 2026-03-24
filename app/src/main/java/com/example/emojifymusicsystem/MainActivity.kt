package com.example.emojifymusicsystem

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupButtons()
    }

    private fun setupButtons() {
        findViewById<MaterialButton>(R.id.btnLogin)?.setOnClickListener {
            safeStartActivity { Intent(this, LoginActivity::class.java) }
        }

        findViewById<MaterialButton>(R.id.btnSignup)?.setOnClickListener {
            safeStartActivity { Intent(this, SignupActivity::class.java) }
        }

        findViewById<MaterialButton>(R.id.btnEmotionDetection)?.setOnClickListener {
            safeStartActivity { Intent(this, EmotionDetectionActivity::class.java) }
        }
    }

    private fun safeStartActivity(intentCreator: () -> Intent) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val intent = intentCreator()
                withContext(Dispatchers.Main) {
                    startActivity(intent)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Handle error appropriately
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Clean up any resources if needed
    }
} 