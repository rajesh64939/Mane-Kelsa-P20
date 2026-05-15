package com.manekelsa.app.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.manekelsa.app.R
import com.manekelsa.app.firebase.FirebaseManager

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Apply fade-in animation
        val splashContainer = findViewById<LinearLayout>(R.id.splashContainer)
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        splashContainer.startAnimation(fadeIn)

        // Navigate after 3 seconds (3000 ms) as requested
        Handler(Looper.getMainLooper()).postDelayed({
            val auth = FirebaseManager().auth
            if (auth.currentUser != null) {
                startActivity(Intent(this, MainActivity::class.java))
            } else {
                startActivity(Intent(this, LoginActivity::class.java))
            }
            finish()
        }, 3000)
    }
}
