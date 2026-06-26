package id.duta.pertolonganpertama

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Animasi logo muncul dengan efek scale up
        val logo = findViewById<ImageView>(R.id.iv_splash_logo)
        val appName = findViewById<TextView>(R.id.tv_app_name)
        val tagline = findViewById<TextView>(R.id.tv_tagline)

        val scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up)
        val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade)

        logo.startAnimation(scaleUp)
        appName.startAnimation(slideUp)
        tagline.startAnimation(slideUp)

        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            // Animasi transisi halus saat pindah ke MainActivity
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 2500)
    }
}
