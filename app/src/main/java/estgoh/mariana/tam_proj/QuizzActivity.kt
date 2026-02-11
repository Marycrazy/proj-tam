package estgoh.mariana.tam_proj

import androidx.activity.enableEdgeToEdge
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import estgoh.mariana.tam_proj.api.MyApiService
import estgoh.mariana.tam_proj.api.RetrofitClient
import estgoh.mariana.tam_proj.models.Quizz
import kotlinx.coroutines.launch

class QuizzActivity : BaseActivity() {

    private val quizz = ArrayList<Quizz>()
    private lateinit var quizz_Adapter: QuizzAdapter
    private lateinit var quizz_size: TextView

    lateinit var apiService: MyApiService

    private lateinit var checkbox_my_quizzes: CheckBox

    private var isFiltered: Boolean = false

    private val getQuizzActivity = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            refresh()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_view_quizzes)

        // Inicializa o serviço API
        apiService = RetrofitClient.instance

        // 1. Configurar RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.rv_quizzes)
        quizz_Adapter = QuizzAdapter(quizz, this) // Passa 'this' (Context) e a lista
        recyclerView.adapter = quizz_Adapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 2. Configurar restantes views
        quizz_size = findViewById(R.id.quizz_number)
        val btnAdd = findViewById<Button>(R.id.btn_add_quiz)
        val btnLogout = findViewById<Button>(R.id.btn_logout)

        btnAdd.setOnClickListener {
            val intent = Intent(this, GereQuizzActivity::class.java)
            getQuizzActivity.launch(intent)
        }

        btnLogout.setOnClickListener {
            onClickLogoutButton()
        }

        val btnSobre = findViewById<Button>(R.id.sobre)
        btnSobre.setOnClickListener {
            // Chamamos a função que está na BaseActivity
            onClickSobreButton()
        }

        val profileButton = findViewById<Button>(R.id.profile)
        profileButton.setOnClickListener {
            onClickProfileButton()
        }

        checkbox_my_quizzes = findViewById(R.id.my_quizzes)
        checkbox_my_quizzes.setOnCheckedChangeListener { _, isChecked ->
            isFiltered = isChecked
            refresh()
        }
        refresh()
    }

    fun refresh() {
        val prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE)
        val token = prefs.getString("jwt_token", "") ?: ""

        lifecycleScope.launch {
            try {
                val response = apiService.getAllQuizzes("Bearer $token", isFiltered)

                when (response.code()) {
                    200 -> {
                        val lista=response.body()
                        if (lista!=null){
                            quizz.clear()
                            quizz.addAll(lista)
                            quizz_Adapter.notifyDataSetChanged()
                            quizz_size.text = quizz.size.toString()
                        }
                    }
                    401 -> {
                        // caso o token tenha expirado, tentamos renovar
                        renovarToken()
                    }
                    403 -> {
                        showToast("Sessão inválida. Faça login novamente.")
                        val intent = Intent(this@QuizzActivity, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                    else -> showToast("Erro: ${response.code()}")
                }
            } catch (e: Exception) {
                showToast("Falha de rede")

            }
        }
    }

    fun deleteQuizz(id: Long) {
        // Criar o construtor do Diálogo
        val builder = AlertDialog.Builder(this)
        // Configurar o Título e a Mensagem
        builder.setTitle("Eliminar Quiz")
        builder.setMessage("Tem a certeza que deseja eliminar o quiz '$title'? Esta ação não pode ser desfeita.")
        // Botão de Confirmação (Sim)
        builder.setPositiveButton("Sim") { dialog, which ->
            // Ação de eliminar o quiz
            val prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE)
            val token = prefs.getString("jwt_token", "") ?: ""
            lifecycleScope.launch {
                try {
                    val response = apiService.deleteQuiz("Bearer $token", id)
                    when (response.code()) {
                        200 -> {
                            showToast("Quiz eliminado com sucesso.")
                            refresh() // Atualiza a lista após eliminar
                        }
                        401 -> {
                            // caso o token tenha expirado, tentamos renovar
                            renovarToken()
                        }
                        403 -> {
                            showToast("Sessão inválida. Faça login novamente.")
                            val intent = Intent(this@QuizzActivity, MainActivity::class.java)
                            startActivity(intent)
                            finish()
                        }
                        404 -> showToast("Quiz não encontrado.")
                        405 -> showToast("Não pode apagar: há utilizadores a jogar este quiz.")
                        else -> showToast("Erro ao eliminar o quiz: ${response.code()}")
                    }
                } catch (e: Exception) {
                    showToast("Falha de rede")
                }
            }
        }

        // Botão de Cancelar (Não)
        builder.setNegativeButton("Não") { dialog, which ->
            // Não faz nada, apenas fecha o diálogo
            dialog.dismiss()
        }

        // Mostrar o diálogo no ecrã
        val alert = builder.create()
        alert.show()
    }

    fun editQuizz(quizz: Quizz) {
        val intent = Intent(this, GereQuizzActivity::class.java)
        intent.putExtra("id", quizz.id) // Fundamental para o SQL saber quem editar
        intent.putExtra("title", quizz.title)
        intent.putExtra("description", quizz.description)
        intent.putExtra("time", quizz.time)
        intent.putExtra("isEdit", true) // Um "flag" para a Activity saber que é edição
        getQuizzActivity.launch(intent)
    }
}