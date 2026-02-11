package estgoh.mariana.tam_proj

import android.os.Bundle
import android.widget.ImageButton

class AboutActivity: BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        val btnLeave = findViewById<ImageButton>(R.id.btn_back_about)
        btnLeave.setOnClickListener {
            // Fecha a QuestionsActivity e volta para o ecrã anterior (MainActivity)
            finish()
        }

    }
}