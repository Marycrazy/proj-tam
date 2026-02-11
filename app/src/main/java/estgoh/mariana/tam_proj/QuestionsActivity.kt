package estgoh.mariana.tam_proj

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import estgoh.mariana.tam_proj.api.MyApiService
import estgoh.mariana.tam_proj.api.RetrofitClient
import estgoh.mariana.tam_proj.models.Question
import kotlinx.coroutines.launch

class QuestionsActivity (): BaseActivity() {

    lateinit var apiService: MyApiService
    private val questions = ArrayList<Question>()
    private lateinit var question_Adapter: QuestionsAdapter

    private lateinit var questions_size: TextView

    private lateinit var btnAdd : Button
    private var idQuiz: Long = -1
    private var timer: Int = 0

    // Este código deve ficar dentro da classe QuestionsActivity, antes do onCreate
    private val getQuestionActivity = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            // A GereQuestionActivity tratou de salvar na API
            // Nós só precisamos de atualizar a lista
            refresh()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_questions)

        // Inicializa o serviço API
        apiService = RetrofitClient.instance

        // Obter o ID do quiz a partir do Intent
        idQuiz = intent.getLongExtra("quizId", -1)
        timer = intent.getIntExtra("timer", 0)
        val tituloQuiz = intent.getStringExtra("quizzTitle")

        findViewById<TextView>(R.id.tv_main_title).text = "$tituloQuiz:"
        // 2. Configurar a RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.rv_quizzes)
        question_Adapter = QuestionsAdapter(questions, this)
        recyclerView.adapter = question_Adapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        questions_size = findViewById(R.id.question_number)

        val btnLeave = findViewById<ImageButton>(R.id.btn_leave_quizz)
        btnLeave.setOnClickListener {
            // Fecha a QuestionsActivity e volta para o ecrã anterior (MainActivity)
            finish()
        }
        val btnquiz = findViewById<Button>(R.id.Quizzes_button)
        btnquiz.setOnClickListener {
            val intent = Intent(this, Resolve::class.java)
            intent.putExtra("QUIZ_ID", idQuiz)
            intent.putExtra("timer", timer)
            startActivity(intent)
        }

        val btnSobre = findViewById<Button>(R.id.sobre)
        btnSobre.setOnClickListener {
            // Chamamos a função que está na BaseActivity
            onClickSobreButton()
        }
        btnAdd= findViewById(R.id.btn_add_question)
        val e_meu =intent.getBooleanExtra("e_meu", false)
        if (e_meu) {
            btnAdd.visibility = Button.VISIBLE
        } else {
            btnAdd.visibility = Button.GONE
        }

        btnAdd.setOnClickListener {
            val intent = Intent(this, GereQuestionActivity::class.java)
            intent.putExtra("quizId", idQuiz)
            getQuestionActivity.launch(intent)
        }

        val profileButton = findViewById<Button>(R.id.profile)
        profileButton.setOnClickListener {
            onClickProfileButton()
        }

        refresh()
    }

    fun viewQuestion(question: Question) {
        val intent = Intent(this, Resolve::class.java)
        intent.putExtra("idquestion", question.id)
        intent.putExtra("OneQuestion", true)
        intent.putExtra("QUIZ_ID", idQuiz)
        startActivity(intent)
    }

    fun deleteQuestions(question: Question) {
        // Criar o construtor do Diálogo
        val builder = AlertDialog.Builder(this)

        // Configurar o Título e a Mensagem
        builder.setTitle("Eliminar Quiz")
        builder.setMessage("Tem a certeza que deseja eliminar a questão '${question.question}'? Esta ação não pode ser desfeita.")

        // Botão de Confirmação (Sim)
        builder.setPositiveButton("Sim") { dialog, which ->
            // Ação de eliminar o quiz
            val prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE)
            val token = prefs.getString("jwt_token", "") ?: ""
            lifecycleScope.launch {
                try {
                    val response = apiService.deleteQuestion("Bearer $token",idQuiz, question.id)
                    when (response.code()) {
                        200 -> {
                            showToast("Questão eliminado com sucesso.")
                            refresh() // Atualiza a lista após eliminar
                        }

                        401 -> {
                            // caso o token tenha expirado, tentamos renovar
                            renovarToken()
                        }

                        403 -> {
                            showToast("Sessão inválida. Faça login novamente.")
                            val intent = Intent(this@QuestionsActivity, MainActivity::class.java)
                            startActivity(intent)
                            finish()
                        }

                        404 -> showToast("Questão não encontrado.")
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

    fun editQuestions(question: Question) {
        val intent = Intent(this, GereQuestionActivity::class.java)
        intent.putExtra("questionId", question.id)
        intent.putExtra("question", question.question)
        intent.putExtra("imageUrl", question.url)
        intent.putExtra("answer1", question.answer1)
        intent.putExtra("answer2", question.answer2)
        intent.putExtra("answer3", question.answer3)
        intent.putExtra("answer4", question.answer4)
        //https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.sequences/filter-not-null.html
        val totalAnswers = listOfNotNull(
            question.answer1,
            question.answer2,
            question.answer3,
            question.answer4
        )
        intent.putExtra("totalAnswers", totalAnswers.size)
        intent.putExtra("correct", question.correctAnswer)
        intent.putExtra("isEdit", true)
        intent.putExtra("quizId", idQuiz)

        getQuestionActivity.launch(intent)
    }

    fun refresh() {
        val prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE)
        val token = prefs.getString("jwt_token", "") ?: ""

        lifecycleScope.launch {
            try {
                val response = apiService.getQuestionsByQuiz("Bearer $token", idQuiz)

                when (response.code()) {
                    200 -> {
                        val lista=response.body()
                        if (lista!=null){
                            questions.clear()
                            questions.addAll(lista)
                            question_Adapter.notifyDataSetChanged()
                            questions_size.text = questions.size.toString()
                        }
                    }
                    401 -> {
                        // caso o token tenha expirado, tentamos renovar
                        renovarToken()
                    }
                    403 -> {
                        showToast("Sessão inválida. Faça login novamente.")
                        val intent = Intent(this@QuestionsActivity, MainActivity::class.java)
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
}