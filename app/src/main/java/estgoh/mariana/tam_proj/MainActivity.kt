package estgoh.mariana.tam_proj

import androidx.activity.enableEdgeToEdge
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.EditText
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import android.widget.Button
import estgoh.mariana.tam_proj.api.MyApiService
import estgoh.mariana.tam_proj.api.RetrofitClient
import estgoh.mariana.tam_proj.models.User

class MainActivity: BaseActivity() {

    // Variáveis para os campos do layout de login
    lateinit var inputUsername: EditText
    lateinit var inputPassword: EditText

    lateinit var apiService: MyApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 1. Antes de carregar o layout do login, verificamos o token
        val prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE)
        val token = prefs.getString("jwt_token", null)
        apiService = RetrofitClient.instance
        if (token != null) {
            vereficarToken(token)
        }
        enableEdgeToEdge()
        setContentView(R.layout.login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        apiService = RetrofitClient.instance

        val btnSobre = findViewById<Button>(R.id.sobre)
        btnSobre.setOnClickListener {
            // Chamamos a função que está na BaseActivity
            onClickSobreButton()
        }

    }

    fun onClickLoginButton(view: View) {
        inputUsername = findViewById(R.id.input_username)
        inputPassword = findViewById(R.id.input_password)
        val username = inputUsername.text.toString()
        val password = inputPassword.text.toString()

        if (username.isEmpty() || password.isEmpty()) {
            showToast("Username ou password vazios")
            return
        }
        // Criamos o objeto User para enviar (id 0 porque o Flask não precisa dele no login)
        val loginUser = User(username, password)
        // Usamos coroutines para fazer a chamada de rede
        lifecycleScope.launch {
            try {
                val response = apiService.login(loginUser)

                when (response.code()) {
                    200 -> {
                        val userReceived = response.body()
                        if (userReceived?.token == null) {
                            showToast("Erro: Token não recebido")
                        } else {
                            // 1. Guardar o token (podes usar SharedPreferences aqui)
                            salvarToken(userReceived.token, username, password)

                            showToast("Login com sucesso!")

                            // 2. Mudar para a QuizActivity (antiga MainActivity)
                            val intent = Intent(this@MainActivity, QuizzActivity::class.java)
                            startActivity(intent)
                            finish()
                        }
                    }
                    401 -> showToast("Credenciais inválidas.")
                    400 -> showToast("Erro no pedido (Bad Request).")
                    else -> showToast("Código de resposta: ${response.code()}")
                }
            } catch (e: Exception) {
                showToast("Erro de ligação: ${e.message}")
            }
        }
    }

    fun onClickRegisterButton(view: View) {
        val intent = Intent(this, RegisterActivity::class.java)
        startActivity(intent)
    }

    fun vereficarToken (token: String) {
        lifecycleScope.launch {
            try {
                val response = apiService.autoLogin("Bearer $token")
                when (response.code()) {
                    200 -> {
                        val intent = Intent(this@MainActivity, QuizzActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                    401 -> {
                        return@launch
                    }
                    else -> {
                        showToast("Erro: ${response.code()}")
                        return@launch
                    }
                }
            } catch (e: Exception) {
                showToast("Falha de rede")
                return@launch
            }
        }
    }
}