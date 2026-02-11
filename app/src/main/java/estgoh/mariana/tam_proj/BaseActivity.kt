package estgoh.mariana.tam_proj

import android.content.Intent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import estgoh.mariana.tam_proj.api.RetrofitClient
import estgoh.mariana.tam_proj.models.User

open class BaseActivity: AppCompatActivity() {

    fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    ////https://www.geeksforgeeks.org/android/shared-preferences-in-android-with-examples/
    fun salvarToken(token: String, user: String, pass: String) {
        val prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE)
        val editor = prefs.edit()
        editor.putString("jwt_token", token)
        editor.putString("username", user)
        editor.putString("password", pass)
        editor.apply()
    }

    open suspend fun renovarToken(): String? {
        val prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE)
        val user = prefs.getString("username", "") ?: ""
        val pass = prefs.getString("password", "") ?: ""

        return try {
            val response = RetrofitClient.instance.login(User(user, pass))
            if (response.isSuccessful) {
                val novoToken = response.body()?.token
                if (novoToken != null) {
                    // Reutiliza a função de salvar
                    salvarToken(novoToken, user, pass)
                    novoToken
                } else null
            } else null
        } catch (e: Exception) {
            null
        }
    }

    fun onClickSobreButton() {
        val intent = Intent(this, AboutActivity::class.java)
        startActivity(intent)
    }

    fun onClickProfileButton(){
        val intent = Intent(this, ProfileActivity::class.java)
        startActivity(intent)
    }

    fun onClickLogoutButton() {
        val prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE)
        prefs.edit().clear().apply() // Apaga tudo
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

}