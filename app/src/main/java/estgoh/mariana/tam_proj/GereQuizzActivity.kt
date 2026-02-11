package estgoh.mariana.tam_proj

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import estgoh.mariana.tam_proj.api.MyApiService
import estgoh.mariana.tam_proj.api.RetrofitClient
import estgoh.mariana.tam_proj.models.Quizz
import kotlinx.coroutines.launch


class GereQuizzActivity : BaseActivity() {

    lateinit var apiService: MyApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_quizz)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val tf_title = findViewById<EditText>(R.id.tf_title)
        val tf_description = findViewById<EditText>(R.id.tf_description)
        val tf_time = findViewById<EditText>(R.id.tf_time)
        val btn_add = findViewById<Button>(R.id.btn_add_quizz)
        val btn_cancel = findViewById<Button>(R.id.btn_cancel_quizz)
        val isedit = intent.getBooleanExtra("isEdit", false)
        val quizId = intent.getLongExtra("id", -1)

        // Se for edição, preenchemos os campos logo no início
        if (isedit) {
            setTitle("Edit Quiz") // Mudar título da Toolbar
            tf_title.setText(intent.getStringExtra("title"))
            tf_description.setText(intent.getStringExtra("description"))
            tf_time.setText(intent.getIntExtra("time", 0).toString())
            btn_add.text = "Update"
        }

        btn_cancel.setOnClickListener {
            this.finish()
        }

        btn_add.setOnClickListener {
            val title = tf_title.text.toString()
            val description = tf_description.text.toString()
            val time = tf_time.text.toString().toIntOrNull()

            if (title.trim().isEmpty() || description.trim()
                    .isEmpty() || time == null || time <= 0
            ) {
                showToast("Campos Inválidos")
                return@setOnClickListener
            }
            enviarDados(Quizz(quizId, title, description, time), isedit)
        }
    }

    private fun enviarDados(quiz: Quizz, isEdit: Boolean) {
        val prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE)
        val token = prefs.getString("jwt_token", "") ?: ""
        apiService = RetrofitClient.instance
        lifecycleScope.launch {
            try {
                val response = if (isEdit) {
                    apiService.updateQuiz("Bearer $token", quiz.id, quiz)
                } else {
                    apiService.addQuiz("Bearer $token", quiz)
                }
                when (response.code()) {
                    200, 201 -> {
                        if (isEdit)
                            showToast("Quiz atualizado com sucesso.")
                        else
                            showToast("Quiz adicionado com sucesso.")
                        setResult(RESULT_OK)
                        finish()
                    }
                    401 -> {
                        val novoToken = renovarToken()
                        if (novoToken != null) enviarDados(quiz, isEdit)
                        else showToast("Sessão expirada")
                    }
                    402 -> showToast("Titulo do quizze já existe.")
                    else -> showToast("Erro: ${response.code()}")
                }
            } catch (e: Exception) {
                showToast("Falha de rede")
            }
        }
    }
}