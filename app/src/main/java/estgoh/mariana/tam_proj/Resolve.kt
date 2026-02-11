package estgoh.mariana.tam_proj

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import estgoh.mariana.tam_proj.api.MyApiService
import estgoh.mariana.tam_proj.api.RetrofitClient
import estgoh.mariana.tam_proj.models.Question
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class Resolve : BaseActivity() {

    private var questionsList = ArrayList<Question>()
    private var currentQuestionIndex = 0
    private var score = 0
    private var idQuiz: Long = -1

    private var timeSeconds = 0
    private var timerRunning = false

    private lateinit var tv_question: TextView
    private lateinit var iv_question_image: ImageView
    private lateinit var btn_op_1: Button
    private lateinit var btn_op_2: Button
    private lateinit var btn_op_3: Button
    private lateinit var btn_op_4: Button

    lateinit var apiService: MyApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_quizz)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 2. Inicializar aqui, DEPOIS do setContentView
        tv_question = findViewById(R.id.tv_question)
        iv_question_image = findViewById(R.id.tv_question_image)
        btn_op_1 = findViewById(R.id.btn_option_1)
        btn_op_2 = findViewById(R.id.btn_option_2)
        btn_op_3 = findViewById(R.id.btn_option_3)
        btn_op_4 = findViewById(R.id.btn_option_4)

        idQuiz = intent.getLongExtra("QUIZ_ID", -1)

        val isVerificationMode = intent.getBooleanExtra("OneQuestion", false)

        loadQuestions(isVerificationMode, intent.getLongExtra("idquestion", -1))


        // Listener para o botão de sair
        findViewById<ImageButton>(R.id.btn_leave_quizz).setOnClickListener {
            timerRunning = false
            showFinalDialog()
        }

        //https://stackoverflow.com/questions/75462234/proper-usage-of-onbackpresseddispatcher
        //para o botao back do telemovel
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showFinalDialog()
            }
        })
    }

    // vai buscar a questao/questoes a base de dados
    fun loadQuestions(isVerificationMode: Boolean, idquestion: Long) {
        val prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE)
        val token = prefs.getString("jwt_token", "") ?: ""
        apiService = RetrofitClient.instance
        lifecycleScope.launch {
            try {
                val response = apiService.startQuiz("Bearer $token", idQuiz)
                when (response.code()) {
                    200 -> {
                        val lista=response.body()
                        if (lista!=null){
                            questionsList.clear()
                            if(isVerificationMode){
                                // Se for modo de verificação (só ver uma pergunta), filtramos a lista para só ter a questão com o ID dado
                                val question = lista.find { q -> q.id == idquestion }
                                if (question != null) {
                                    questionsList.add(question)
                                } else {
                                    showToast("Questão não encontrada!")
                                    finish()
                                }
                            } else {
                                // Modo normal: adicionamos todas as questões
                                questionsList.addAll(lista)
                            }
                            //Se houver questões, mostra a primeira
                            if (questionsList.isNotEmpty()) {
                                timeSeconds = intent.getIntExtra("timer", 0)
                                displayQuestion()
                                startTimer(isVerificationMode)
                            } else {
                                showToast("Este quiz não tem perguntas!")
                                finish()
                            }
                        }
                    }
                    401 -> {
                        // caso o token tenha expirado, tentamos renovar
                        renovarToken()
                    }
                    403 -> {
                        showToast("Sessão inválida. Faça login novamente.")
                        val intent = Intent(this@Resolve, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                    else -> showToast("Erro: ${response.code()} mensagem: ${response.message()}")
                }
            } catch (e: Exception) {
                showToast("Falha de rede")
            }
        }
    }

    // Mostrar a pergunta atual
    fun displayQuestion() {
        val currentQuestion = questionsList[currentQuestionIndex]
        // Reset de cores e ativação (para quando passar da 1ª para a 2ª pergunta)
        resetButtons()

        // Atribuir valores aos elementos da UI
        tv_question.text = currentQuestion.question
        btn_op_1.text = currentQuestion.answer1
        btn_op_2.text = currentQuestion.answer2

        // Tratar respostas 3 e 4 (agora verificamos se são vazias ou nulas)
        // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.text/is-null-or-blank.html
        if (currentQuestion.answer3.isNullOrBlank()) {
            //https://www.geeksforgeeks.org/kotlin/how-to-make-a-button-invisible-in-android
            btn_op_3.visibility = View.GONE
        } else {
            btn_op_3.visibility = View.VISIBLE
            btn_op_3.text = currentQuestion.answer3
        }

        if (currentQuestion.answer4.isNullOrBlank()) {
            btn_op_4.visibility = View.GONE
        } else {
            btn_op_4.visibility = View.VISIBLE
            btn_op_4.text = currentQuestion.answer4
        }

        // Lógica da imagem que adicionámos ao layout
        if (currentQuestion.url.isNullOrBlank()) {
            iv_question_image.visibility = View.GONE
        } else {
            // Carregar a imagem usando Glide
            //https://github.com/bumptech/glide
            //https://pt.stackoverflow.com/questions/330021/como-carregar-a-imagem-de-um-url-em-um-imageview
            //https://www.youtube.com/watch?v=5FJLyFbTsZQ
            iv_question_image.visibility = View.VISIBLE
            Glide.with(this)
                .load(currentQuestion.url)
                .placeholder(android.R.drawable.ic_menu_report_image) // Imagem temporária
                .error(android.R.drawable.stat_notify_error) // Mostra um ícone de erro em vez de nada
                .into(iv_question_image)
        }

        btn_op_1.setOnClickListener { checkAnswer(1) }
        btn_op_2.setOnClickListener { checkAnswer(2) }
        btn_op_3.setOnClickListener { checkAnswer(3) }
        btn_op_4.setOnClickListener { checkAnswer(4) }
    }

    //cronometro
    fun startTimer(isVerificationMode: Boolean) {
        if( timerRunning ) {
            return// Evita múltiplas corrotinas
        }
        timerRunning = true
        val timer = findViewById<TextView>(R.id.tv_timer)
        if (isVerificationMode) {
            timer.visibility = View.GONE
        }
        else{
            // lifecycleScope garante que o timer morre se a Activity fechar
            //https://devharshmittal.medium.com/mastering-lifecyclescope-in-modern-android-development-with-kotlin-2025-guide-f088b46a4b0e
            lifecycleScope.launch(Dispatchers.Main) {
                while (timeSeconds > 0 && timerRunning) {
                    timer.text = "Tempo: $timeSeconds s"

                    delay(1000) // Espera 1 segundo
                    timeSeconds--

                    if (timeSeconds <= 0) {
                        timer.text = "Tempo esgotado!"
                        showFinalDialog()
                    }
                }
            }
        }
    }

    // Verificar a resposta selecionada é a correta
    fun checkAnswer(selected: Int) {
        val correct = questionsList[currentQuestionIndex].correctAnswer
        disableButtons()

        val correctColor = ContextCompat.getColor(this, R.color.correct)
        val wrongColor = ContextCompat.getColor(this, R.color.wrong)
        val white = ContextCompat.getColor(this, R.color.white)

        // 1. Validar a resposta
        if (selected == correct) {
            score++
            paintButton(selected, correctColor, white)
        } else {
            paintButton(selected, wrongColor, white)
            showCorrect(correct) // Mostra a verde a que era certa
        }

        // 2. Agendar a próxima pergunta ou o fim do Quiz
        // Usamos um Handler para o utilizador ver a cor antes de mudar
        //https://developer.android.com/reference/android/os/Handler
        //https://www.patreon.com/posts/how-to-call-in-104510303?l=fr
        Handler(Looper.getMainLooper()).postDelayed({
            if (currentQuestionIndex < questionsList.size - 1) {
                currentQuestionIndex++
                displayQuestion()
            } else {
                timerRunning = false
                showFinalDialog()
            }
        }, 1000) // Espera 1 segundos
    }

    // Mostrar o diálogo final com o resultado
    fun showFinalDialog() {
        val prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE)
        val token = prefs.getString("jwt_token", "") ?: ""
        apiService = RetrofitClient.instance
        lifecycleScope.launch {
            try {
                // Se for modo de verificação (apenas 1 pergunta), talvez precises de uma rota específica
                // Mas para o Quiz normal, usamos a que já temos:
                val response = apiService.endQuiz("Bearer $token", idQuiz)
                when (response.code()) {
                    200 -> {
                        // Quiz terminado com sucesso, podemos mostrar o resultado
                        val builder = AlertDialog.Builder(this@Resolve)
                        builder.setTitle("Quiz Terminado!")

                        // Mostra o resultado como o stor pediu (ex: 7/10)
                        builder.setMessage("Resultado: $score / ${questionsList.size}")

                        builder.setPositiveButton("Voltar ao Menu") { _, _ ->
                            // Quando clica no botão, fecha esta activity e volta para a lista
                            finish()
                        }
                        // Impede que o utilizador feche o dialog clicando fora dele
                        builder.setCancelable(false)
                        builder.show()
                    }
                    401 -> {
                        // caso o token tenha expirado, tentamos renovar
                        renovarToken()
                    }
                    403 -> {
                        showToast("Sessão inválida. Faça login novamente.")
                        val intent = Intent(this@Resolve, MainActivity::class.java)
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

    //desativa os botoes apos escolher uma resposta
    fun disableButtons(){
        btn_op_1.isEnabled = false
        btn_op_2.isEnabled = false
        btn_op_3.isEnabled = false
        btn_op_4.isEnabled = false

    }

    //reseta os botoes para o estado inicial
    fun resetButtons() {
        // Definir as cores originais (podes usar as do teu T1 ou as do sistema)
        val defaultBgColor = ContextCompat.getColor(this, R.color.light_gray)
        val defaultTextColor = ContextCompat.getColor(this, R.color.black)

        val buttons = listOf(btn_op_1, btn_op_2, btn_op_3, btn_op_4)

        for (btn in buttons) {
            btn.isEnabled = true
            btn.backgroundTintList = ColorStateList.valueOf(defaultBgColor)
            btn.setTextColor(defaultTextColor)
        }
    }

    // Pinta o botão com as cores dadas
    fun paintButton(index: Int, backgroundColor: Int, textColor: Int) {
        // 1. Identificar qual é o botão com base no índice
        val btn = when (index) {
            1 -> btn_op_1
            2 -> btn_op_2
            3 -> btn_op_3
            else -> btn_op_4
        }

        // 2. Aplicar as cores ao botão encontrado
        btn.backgroundTintList = ColorStateList.valueOf(backgroundColor)
        btn.setTextColor(ColorStateList.valueOf(textColor))
    }

    //mostra a resposta correta a verde
    fun showCorrect(correct:Int){

        val correct_color = ContextCompat.getColor(this, R.color.correct)
        val new_text_color = ContextCompat.getColor(this, R.color.white)

        val right_answer_button = when(correct){
            1 -> btn_op_1
            2 -> btn_op_2
            3 -> btn_op_3
            else -> btn_op_4
        }
        right_answer_button.backgroundTintList = ColorStateList.valueOf(correct_color)
        right_answer_button.setTextColor(ColorStateList.valueOf(new_text_color))
    }
}