package estgoh.mariana.tam_proj

data class Question(val id: Long, val question:String, val url: String, val correctAnswer: Int, val answers:List<String?>)