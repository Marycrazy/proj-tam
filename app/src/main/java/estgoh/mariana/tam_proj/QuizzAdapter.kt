package estgoh.mariana.tam_proj

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import estgoh.mariana.tam_proj.models.Quizz

class QuizzAdapter(val quizz: ArrayList<Quizz>, private val activity: QuizzActivity) :

    RecyclerView.Adapter<QuizzAdapter.QuizzViewHolder>() {

    // Serve para guardar as referências dos elementos (títulos, descrições) em memória.
    inner class QuizzViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tituloItemView: TextView = itemView.findViewById(R.id.tv_title)
        val descItemView: TextView = itemView.findViewById(R.id.tv_desc)
        val btnEdit: ImageButton = itemView.findViewById(R.id.btn_edit_quizz)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete_quizz)
    }

    //cria as caixas vazias (os layouts) onde vamos por os dados.
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuizzViewHolder {
        //transforma o layout XML num objeto View
        val mItemView = LayoutInflater.from(parent.context).inflate(R.layout.item_quiz, parent, false)
        return QuizzViewHolder(mItemView)
    }

    //preenche os TextViews com os dados do quizz
    override fun onBindViewHolder(holder: QuizzViewHolder, position: Int) {
        //obtem o quizz para a posição atual
        val mCurrent = quizz[position]
        //preenche os TextViews com os dados do quizz
        holder.tituloItemView.text = mCurrent.title
        holder.descItemView.text = mCurrent.description

        if (mCurrent.e_meu == true) {
            holder.btnEdit.visibility = View.VISIBLE
            holder.btnDelete.visibility = View.VISIBLE
        } else {
            holder.btnEdit.visibility = View.GONE
            holder.btnDelete.visibility = View.GONE
        }
        holder.btnEdit.setOnClickListener {
            activity.editQuizz(mCurrent)
        }
        holder.btnDelete.setOnClickListener {
            activity.deleteQuizz(mCurrent.id)
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(activity, QuestionsActivity::class.java)
            intent.putExtra("quizId", mCurrent.id) // Passa o ID para filtrar as perguntas
            intent.putExtra("quizzTitle", mCurrent.title)
            intent.putExtra("timer", mCurrent.time)
            intent.putExtra("e_meu", mCurrent.e_meu)
            activity.startActivity(intent)
        }
    }

    //Diz à RecyclerView quantos itens existem no total para ela saber até onde pode fazer.
    override fun getItemCount(): Int {
        return quizz.size
    }
}