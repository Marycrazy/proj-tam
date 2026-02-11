package estgoh.mariana.tam_proj

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import estgoh.mariana.tam_proj.api.MyApiService
import estgoh.mariana.tam_proj.api.RetrofitClient
import estgoh.mariana.tam_proj.models.Question
import kotlinx.coroutines.launch

class GereQuestionActivity : BaseActivity() {
    lateinit var apiService: MyApiService

    private var quiz_id: Long = -1


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_question)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        val tf_question = findViewById<EditText>(R.id.tf_question)

        var selected_answer_num = findViewById<RadioButton>(R.id.rb_two_questions)
        var selected_correct_answer = findViewById<RadioButton>(R.id.rb_one_correct)

        val group_num_answer = findViewById<RadioGroup>(R.id.group_num_answers)
        val group_correct_answer = findViewById<RadioGroup>(R.id.group_correct_answer)

        val tf_answer_one = findViewById<EditText>(R.id.tf_answer_one)
        val tf_answer_two = findViewById<EditText>(R.id.tf_answer_two)
        val tf_answer_three = findViewById<EditText>(R.id.tf_answer_three)
        val tf_answer_four = findViewById<EditText>(R.id.tf_answer_four)

        val tf_image_url = findViewById<EditText>(R.id.tf_image_url)

        var btn_add = findViewById<Button>(R.id.btn_add_question)

        val question_id = intent.getLongExtra("questionId", -1)
        quiz_id = intent.getLongExtra("quizId", -1)

        // Verificar se é para editar ou adicionar
        val isedit = intent.getBooleanExtra("isEdit", false)

        //https://stackoverflow.com/a/37362772
        group_num_answer.setOnCheckedChangeListener { group, checkedId ->
            selected_answer_num = findViewById<View?>(checkedId) as RadioButton

            val num_answers = selected_answer_num.text.toString().toInt()
            if(num_answers ==2 ){
                tf_answer_three.isEnabled = false
                tf_answer_four.isEnabled = false
                tf_answer_three.setText("")
                tf_answer_four.setText("")

            }
            if (num_answers >= 3){
                tf_answer_three.isEnabled = true
                tf_answer_four.isEnabled = false
                tf_answer_four.setText("")
            }
            if (num_answers == 4){
                tf_answer_four.isEnabled = true
            }

        }

        group_correct_answer.setOnCheckedChangeListener { group, checkedId ->
            selected_correct_answer = findViewById<View?>(checkedId) as RadioButton
        }

        if (isedit){
            // Preencher os campos com o que já existia
            tf_question.setText(intent.getStringExtra("question"))
            tf_image_url.setText(intent.getStringExtra("imageUrl"))
            tf_answer_one.setText(intent.getStringExtra("answer1"))
            tf_answer_two.setText(intent.getStringExtra("answer2"))
            tf_answer_three.setText(intent.getStringExtra("answer3"))
            tf_answer_four.setText(intent.getStringExtra("answer4"))

            val corr = intent.getIntExtra("correct", 1)
            // Exemplo: se corr for 2, ele marca o RadioButton da resposta 2
            when(corr) {
                1 -> selected_correct_answer.isChecked = true
                2 -> findViewById<RadioButton>(R.id.rb_two_correct).isChecked = true
                3 -> findViewById<RadioButton>(R.id.rb_three_correct).isChecked = true
                4 -> findViewById<RadioButton>(R.id.rb_four_correct).isChecked = true
            }

            // Faz o mesmo para o número de questões para ativar/desativar os campos (tf_answer_three, etc)
            val total = intent.getIntExtra("totalAnswers", 2)
            when(total) {
                2 -> selected_answer_num.isChecked = true
                3 -> findViewById<RadioButton>(R.id.rb_three_questions).isChecked = true
                4 -> findViewById<RadioButton>(R.id.rb_four_questions).isChecked = true
            }

            // Mudar o texto do botão para o utilizador saber que está a editar
            btn_add.text = "Update"
        }

        var btn_cancel = findViewById<Button>(R.id.btn_cancel_question)
        btn_cancel.setOnClickListener {
            this.finish()
        }

        btn_add.setOnClickListener {

            val question = tf_question.text.toString()
            val imageUrl = tf_image_url.text.toString()

            val answer_one = tf_answer_one.text.toString()
            val answer_two = tf_answer_two.text.toString()
            val answer_three = tf_answer_three.text.toString()
            val answer_four = tf_answer_four.text.toString()

            val num_answers = selected_answer_num.text.toString().toInt()
            val correct_answer = selected_correct_answer.text.toString().toInt()

            if(!question.trim().isEmpty()){
                if (correct_answer > num_answers){
                    showToast("Resposta Correta Inválida")
                    return@setOnClickListener

                } else if (num_answers == 2 && !answer_one.trim().isEmpty() && !answer_two.trim().isEmpty()){
                    enviarDados(
                        Question(
                            question_id,
                            question,
                            imageUrl,
                            correct_answer,
                            answer_one,
                            answer_two
                        ), isedit)

                }else if (num_answers == 3 && !answer_one.trim().isEmpty() && !answer_two.trim().isEmpty() && !answer_three.trim().isEmpty()){
                    enviarDados(
                        Question(
                            question_id,
                            question,
                            imageUrl,
                            correct_answer,
                            answer_one,
                            answer_two,
                            answer_three
                        ), isedit)

                }else if (num_answers == 4 && !answer_one.trim().isEmpty() && !answer_two.trim().isEmpty() && !answer_three.trim().isEmpty() && !answer_four.trim().isEmpty()){
                    enviarDados(
                        Question(
                            question_id,
                            question,
                            imageUrl,
                            correct_answer,
                            answer_one,
                            answer_two,
                            answer_three,
                            answer_four
                        ), isedit)

                }else{
                    showToast("Resposta(s) não Introduzidas")
                    return@setOnClickListener
                }
            } else{
                showToast("Questão não foi Introduzida")
                return@setOnClickListener
            }

        }
    }

    private fun enviarDados(question: Question, isEdit: Boolean) {
        val prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE)
        val token = prefs.getString("jwt_token", "") ?: ""
        apiService = RetrofitClient.instance
        lifecycleScope.launch {
            try {
                val response = if (isEdit) {
                    apiService.updateQuestion("Bearer $token", quiz_id, question.id, question)
                } else {
                    apiService.addQuestion("Bearer $token", quiz_id, question)
                }
                when (response.code()) {
                    200, 201 -> {
                        if (isEdit) {
                            showToast("Questãp atualizado com sucesso.")
                        }
                        else
                            showToast("Questão adicionado com sucesso.")
                        setResult(RESULT_OK)
                        finish()
                    }
                    401 -> {
                        val novoToken = renovarToken()
                        if (novoToken != null) enviarDados(question, isEdit)
                        else showToast("Sessão expirada")
                    }
                    402 -> showToast("Titulo do quizze já existe.")
                    else -> {
                        showToast("Erro: ${response.code()}")
                    }
                }
            } catch (e: Exception) {
                showToast("Falha de rede")
            }
        }
    }
}