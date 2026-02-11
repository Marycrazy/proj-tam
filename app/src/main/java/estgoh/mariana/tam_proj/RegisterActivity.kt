package estgoh.mariana.tam_proj

import androidx.activity.enableEdgeToEdge
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import estgoh.mariana.tam_proj.api.MyApiService
import estgoh.mariana.tam_proj.api.RetrofitClient
import estgoh.mariana.tam_proj.models.User
import kotlinx.coroutines.launch

class RegisterActivity: BaseActivity() {
    lateinit var inputUsername: EditText
    lateinit var inputPassword: EditText

    lateinit var apiService: MyApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.registar)

        apiService = RetrofitClient.instance
        inputUsername = findViewById(R.id.input_username_register)
        inputPassword = findViewById(R.id.input_password_register)
        val btnSobre = findViewById<Button>(R.id.sobre)
        btnSobre.setOnClickListener {
            // Chamamos a função que está na BaseActivity
            onClickSobreButton()
        }


    }

    fun onClickRegisterUserButton(view: View) {
        val username = inputUsername.text.toString()
        val password = inputPassword.text.toString()

        if (username.isEmpty() || password.isEmpty()) {
            showToast("Username ou password vazios")
            return
        }
        // Criamos o objeto User para enviar (id 0 porque o Flask não precisa dele no login)
        val registerUser = User(username, password)
        // Usamos coroutines para fazer a chamada de rede
        lifecycleScope.launch {
            try {
                val response = apiService.register(registerUser)
                when (response.code()) {
                    201 -> {
                        showToast("Registo bem sucedido! Faça login para continuar.")
                        val intent = Intent(this@RegisterActivity, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                    400 -> showToast("o Username já existe.")
                    409 -> showToast("${response.code()}")
                    else -> showToast("Erro no registo: ${response.code()}")
                }
            } catch (e: Exception) {
                showToast("Erro de rede: ${e.message}")
            }
        }
    }


    fun onClickCancelRegisterButton(view: View) {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

}