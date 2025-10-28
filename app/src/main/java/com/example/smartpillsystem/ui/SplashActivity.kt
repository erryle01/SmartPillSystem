package com.example.smartpillsystem.ui

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.smartpillsystem.ui.R
import com.example.smartpillsystem.ui.auth.LoginActivity
import com.example.smartpillsystem.ui.main.MainActivity
import com.example.smartpillsystem.ui.main.PermissionActivity
import com.example.smartpillsystem.ui.utils.PermissionHelper
import com.example.smartpillsystem.ui.utils.SessionManager

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val loadingText = findViewById<TextView>(R.id.loadingText)
        val parent = findViewById<LinearLayout>(R.id.rootLayout)
        val session = SessionManager(this)

        // 🎨 Create spinner container dynamically
        val spinnerContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(350, 350)
        }
        parent.addView(spinnerContainer, 1)

        spinnerContainer.post {
            val dotCount = 12
            val radius = 140f
            val cx = spinnerContainer.width / 2f
            val cy = spinnerContainer.height / 2f
            val dots = mutableListOf<ImageView>()

            for (i in 0 until dotCount) {
                val size = 48 - (i * 2)
                val drawable = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.parseColor("#FF69B4")) // 💗 Solid pink
                }

                val dot = ImageView(this).apply {
                    setImageDrawable(drawable)
                    alpha = 0.2f
                    layoutParams = FrameLayout.LayoutParams(size, size)
                }

                val angle = 2 * Math.PI * i / dotCount
                dot.translationX = cx + (radius * Math.cos(angle)).toFloat() - size / 2
                dot.translationY = cy + (radius * Math.sin(angle)).toFloat() - size / 2

                spinnerContainer.addView(dot)
                dots.add(dot)
            }

            // ✨ Animate each dot’s alpha
            val duration = 1200L
            dots.forEachIndexed { index, dot ->
                val anim = ObjectAnimator.ofFloat(dot, "alpha", 0.2f, 1f, 0.2f)
                anim.duration = duration
                anim.repeatCount = ValueAnimator.INFINITE
                anim.startDelay = (duration / dotCount) * index
                anim.start()
            }

            // 🔁 Rotate the entire spinner
            val rotateAnim = ObjectAnimator.ofFloat(spinnerContainer, "rotation", 0f, 360f)
            rotateAnim.duration = 2000L
            rotateAnim.repeatCount = ValueAnimator.INFINITE
            rotateAnim.start()
        }

        // 💬 Animate "Loading..." text
        val handlerText = Handler(Looper.getMainLooper())
        val dotsArray = arrayOf("Loading", "Loading.", "Loading..", "Loading...")
        var index = 0
        handlerText.post(object : Runnable {
            override fun run() {
                loadingText.text = dotsArray[index % dotsArray.size]
                index++
                handlerText.postDelayed(this, 500)
            }
        })

        // 🕒 Navigate after delay
        Handler(Looper.getMainLooper()).postDelayed({
            when {
                !PermissionHelper.hasAllPermissions(this) -> {
                    startActivity(Intent(this, PermissionActivity::class.java))
                }
                session.isLoggedIn() -> {
                    startActivity(Intent(this, MainActivity::class.java))
                }
                else -> {
                    startActivity(Intent(this, LoginActivity::class.java))
                }
            }
            finish()
        }, 1000)
    }
}
