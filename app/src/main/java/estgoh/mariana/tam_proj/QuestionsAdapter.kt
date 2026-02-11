package estgoh.mariana.tam_proj

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import estgoh.mariana.tam_proj.models.Question

class QuestionsAdapter (val question: ArrayList<Question>, val activity: QuestionsActivity):

    RecyclerView.Adapter<QuestionsAdapter.QuestionsViewHolder>() {

        // Serve para guardar as referências dos elementos em memória.
        inner class QuestionsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tituloItemView: TextView = itemView.findViewById(R.id.tv_title)
            val btnEdit: ImageButton = itemView.findViewById(R.id.btn_edit_quizz)
            val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete_quizz)
        }

        //cria as caixas vazias (os layouts) onde vamos por os dados.
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuestionsViewHolder {
            //transforma o layout XML num objeto View
            val mItemView = LayoutInflater.from(parent.context).inflate(R.layout.item_quiz, parent, false)
            return QuestionsViewHolder(mItemView)
        }

        //preenche os TextViews com os dados do quizz
        override fun onBindViewHolder(holder: QuestionsViewHolder, position: Int) {
            //obtem a questão para a posição atual
            val mCurrent = question[position]
            //preenche os TextViews com os dados da questão
            holder.tituloItemView.text = mCurrent.question
            if (mCurrent.e_meu == true) {
                holder.btnEdit.visibility = View.VISIBLE
                holder.btnDelete.visibility = View.VISIBLE
            } else {
                holder.btnEdit.visibility = View.GONE
                holder.btnDelete.visibility = View.GONE
            }
            holder.btnEdit.setOnClickListener{
                activity.editQuestions(mCurrent)
            }
            holder.btnDelete.setOnClickListener {
                activity.deleteQuestions(mCurrent)
            }
            holder.itemView.setOnClickListener {
                activity.viewQuestion(mCurrent)
            }
        }

        //Diz à RecyclerView quantos itens existem no total para ela saber até onde pode fazer.
        override fun getItemCount(): Int {
            return question.size
        }

}