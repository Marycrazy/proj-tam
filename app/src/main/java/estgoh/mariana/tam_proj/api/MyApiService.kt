package estgoh.mariana.tam_proj.api

import estgoh.mariana.tam_proj.models.Question
import estgoh.mariana.tam_proj.models.Quizz
import estgoh.mariana.tam_proj.models.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface MyApiService {
    @Headers("Accept: application/json")
    @POST("auth/login")
    suspend fun login(@Body user: User): Response<User>

    @Headers("Accept: application/json")
    @POST("auth/register")
    suspend fun register(@Body user: User): Response<User>

    @Headers("Accept: application/json")
    @POST("auth/login/auto")
    suspend fun autoLogin(@Header("Authorization") token: String): Response<String>

    @Headers("Accept: application/json")
    @GET("quizzes")
    suspend fun getAllQuizzes(@Header("Authorization") token: String, @Query("my_quizzes") myQuizzes: Boolean): Response<List<Quizz>>

    @Headers("Accept: application/json")
    @DELETE("/quizzes/delete/{id}")
    suspend fun deleteQuiz(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Response<Void>

    @Headers("Accept: application/json")
    @POST("quizzes/register")
    suspend fun addQuiz(@Header("Authorization") token: String, @Body quiz: Quizz): Response<Quizz>

    @Headers("Accept: application/json")
    @PUT("quizzes/edit/{id}")
    suspend fun updateQuiz(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body quiz: Quizz
    ): Response<Quizz>

    @GET("quizzes/{quiz_id}/questions") // Exemplo de URL: vai buscar as perguntas do quiz com um certo ID
    suspend fun getQuestionsByQuiz(
        @Header("Authorization") token: String,
        @Path("quiz_id") quizId: Long // O ID do quiz será inserido no URL
    ): Response<List<Question>>

    @Headers("Accept: application/json")
    @DELETE("quizzes/{quiz_id}/questions/delete/{question_id}")
    suspend fun deleteQuestion(
        @Header("Authorization") token: String,
        @Path("quiz_id") quizId: Long,
        @Path("question_id") questionId: Long
    ): Response<Void>

    @Headers("Accept: application/json")
    @POST("quizzes/{quiz_id}/questions/register")
    suspend fun addQuestion(@Header("Authorization") token: String, @Path("quiz_id") quizId: Long, @Body question: Question): Response<Question>

    @Headers("Accept: application/json")
    @PUT("quizzes/{quiz_id}/questions/edit/{question_id}")
    suspend fun updateQuestion(@Header("Authorization") token: String, @Path("quiz_id") quizId: Long, @Path("question_id") questionId: Long, @Body question: Question): Response<Question>

    @Headers("Accept: application/json")
    @GET("activities/start")
    suspend fun startQuiz(@Header("Authorization") token: String, @Query("quiz_id") quizId: Long): Response<List<Question>>

    @Headers("Accept: application/json")
    @DELETE("activities/end")
    suspend fun endQuiz(
        @Header("Authorization") token: String,
        @Query("quiz_id") quizId: Long
    ): Response<Void>
}