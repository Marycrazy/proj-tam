package estgoh.mariana.tam_proj

import android.content.Intent
import androidx.activity.enableEdgeToEdge
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView

class ProfileActivity: BaseActivity() {
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            enableEdgeToEdge()
            setContentView(R.layout.activity_profile)

            val btnSobre = findViewById<Button>(R.id.sobre)
            btnSobre.setOnClickListener {
                // Chamamos a função que está na BaseActivity
                onClickSobreButton()
            }
            val btnLeave = findViewById<ImageButton>(R.id.btn_back_about)
            btnLeave.setOnClickListener {
                finish()
            }

            val btnLogout = findViewById<Button>(R.id.btn_logout)
            btnLogout.setOnClickListener {
                onClickLogoutButton()
            }
            val user = findViewById<TextView>(R.id.input_username_profile)
            val prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE)
            val username = prefs.getString("username", "Utilizador")
            user.text=username
        }

    fun onClickRegisterButton(view: View) {
        val intent = Intent(this, RegisterActivity::class.java)
        startActivity(intent)
    }
}