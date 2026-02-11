package estgoh.mariana.tam_proj.models

data class Question(val id: Long, val question:String, val url: String, val correctAnswer: Int, val answer1: String, val answer2: String, val answer3: String?=null, val answer4: String?=null, val e_meu: Boolean?=null)