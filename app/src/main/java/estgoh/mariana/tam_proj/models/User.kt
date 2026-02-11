package estgoh.mariana.tam_proj.models

data class User(val username: String, val password: String, val token: String? = null, val mgs: String? = null)