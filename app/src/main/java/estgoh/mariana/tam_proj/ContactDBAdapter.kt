package estgoh.mariana.tam_proj

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class ContactDBAdapter(ctx: Context) {
    val TAG = "mariana"

    val DB_NAME = "proj_tam_mariana"
    val TABLE_QUIZZ = "quizz"
    val TABLE_QUESTIONS = "questions"
    val DB_VERSION = 1
    //https://pt.stackoverflow.com/questions/169829/cria%C3%A7%C3%A3o-de-mais-de-uma-tabela-android-studio-sqlite
    //https://stackoverflow.com/questions/5289861/sqlite-android-foreign-key-syntax
    val SQL_CREATE =
        "CREATE TABLE $TABLE_QUIZZ " +
                "(idQuiz INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "titulo TEXT UNIQUE NOT NULL, descricao TEXT NOT NULL, time INTEGER); "

    val SQL_CREATE_QUESTIONS =
        "CREATE TABLE $TABLE_QUESTIONS (" +
                "idQuestion INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "idQuizz INTEGER, " +
                "question TEXT NOT NULL, " +
                "URLImage TEXT, " +
                "resp1 TEXT NOT NULL, " +
                "resp2 TEXT NOT NULL, " +
                "resp3 TEXT, " +
                "resp4 TEXT, " +
                "correct_num INTEGER NOT NULL, " +
                "FOREIGN KEY (idQuizz) REFERENCES $TABLE_QUIZZ(idQuiz) ON DELETE CASCADE);"

    val SQL_DROP = "DROP TABLE IF EXISTS $TABLE_QUIZZ"
    val SQL_DROP_QUESTIONS = "DROP TABLE IF EXISTS $TABLE_QUESTIONS"

    val dbHelper: DatabaseHelper = DatabaseHelper(ctx)

    private val db: SQLiteDatabase by lazy { dbHelper.writableDatabase }

    inner class DatabaseHelper(context: Context) :
        SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(SQL_CREATE)
            db.execSQL(SQL_CREATE_QUESTIONS)
            Log.d(TAG, "tabela quizz e questions criadas")
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            db.execSQL(SQL_DROP_QUESTIONS)
            db.execSQL(SQL_DROP)
            onCreate(db)
            Log.d(TAG, "Tabelas quizz e questions recriadas")
        }

        override fun onOpen(db: SQLiteDatabase) {
            super.onOpen(db)
            // Ativa o suporte para Foreign Keys para o ON DELETE CASCADE funcionar
            //https://developer.android.com/reference/android/database/sqlite/SQLiteOpenHelper#onOpen(android.database.sqlite.SQLiteDatabase)
            if (!db.isReadOnly) {
                db.execSQL("PRAGMA foreign_keys=ON;")
            }
        }
    }

    fun insertQuizz(quizz: Quizz): Long {
        val values = ContentValues()
        values.put("titulo", quizz.title)
        values.put("descricao", quizz.description)
        values.put("time", quizz.time)

        val result = db.insert(TABLE_QUIZZ, null, values)
        return result
    }

    fun getAllQuizzes(): Cursor {
        return db.query(
            TABLE_QUIZZ,
            arrayOf("idQuiz","titulo","descricao","time"),
            null,
            null,
            null,
            null,
            null
        )
    }

    fun titleExists (title: String): Boolean {
        val cursor = db.query(
            TABLE_QUIZZ,
            arrayOf("titulo"),
            "titulo = ? COLLATE NOCASE",
            arrayOf(title),
            null,
            null,
            null
        )

        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun updateQuizz(quizz: Quizz): Int {
        val values = ContentValues()
        values.put("titulo", quizz.title)
        values.put("descricao", quizz.description)
        values.put("time", quizz.time)

        return db.update(
            TABLE_QUIZZ,
            values,
            "idQuiz = ?",
            arrayOf(quizz.id.toString())
        )
    }

    //retorna o número de linhas eliminadas
    fun deleteQuizz(title: String): Int {
        return db.delete(
            TABLE_QUIZZ,
            "titulo = ? COLLATE NOCASE",
            arrayOf(title)
        )
    }
    /*insersao, editar buscar e eliminar questões*/
    fun getQuestionsByQuizId(idQuiz: Long): Cursor {
        return db.query(
            TABLE_QUESTIONS,
            arrayOf("idQuestion", "question", "URLImage", "correct_num",
                "resp1", "resp2", "resp3", "resp4"),
            "idQuizz = ?",
            arrayOf(idQuiz.toString()),
            null,
            null,
            null
        )
    }

    fun insertQuestion(idQuiz: Long, question: Question): Long {
        val values = ContentValues()
        values.put("idQuizz", idQuiz)
        values.put("question", question.question)
        values.put("URLImage", question.url)
        values.put("correct_num", question.correctAnswer)
        values.put("resp1", question.answers[0])
        values.put("resp2", question.answers[1])
        values.put("resp3", question.answers[2])
        values.put("resp4", question.answers[3])

        return db.insert(TABLE_QUESTIONS, null, values)
    }

    fun deleteQuestion(idQuestion: Long): Int {
        return db.delete(
            TABLE_QUESTIONS,
            "idQuestion = ?",
            arrayOf(idQuestion.toString())
        )
    }

    fun updateQuestion(question: Question): Int {
        val values = ContentValues()
        values.put("question", question.question)
        values.put("URLImage", question.url)
        values.put("correct_num", question.correctAnswer)
        values.put("resp1", question.answers[0])
        values.put("resp2", question.answers[1])
        values.put("resp3", question.answers[2])
        values.put("resp4", question.answers[3])

        return db.update(
            TABLE_QUESTIONS,
            values,
            "idQuestion = ?",
            arrayOf(question.id.toString())
        )
    }

    fun getOneQuestionByQuizId(idQuestion: Long): Cursor {
        return db.query(
            TABLE_QUESTIONS,
            arrayOf("idQuestion", "question", "URLImage", "correct_num",
                "resp1", "resp2", "resp3", "resp4"),
            "idQuestion = ?",
            arrayOf(idQuestion.toString()),
            null,
            null,
            null
        )
    }

}