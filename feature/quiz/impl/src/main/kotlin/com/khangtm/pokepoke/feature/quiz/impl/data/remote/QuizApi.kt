package com.khangtm.pokepoke.feature.quiz.impl.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** Backend `docs/api.md` §16. */
internal interface QuizApi {
    @GET("v1/quizzes/random")
    suspend fun random(@Query("limit") limit: Int): QuizBatchDto

    /** A [Response]: `409 quiz_daily_limit` carries `resetsAt` in its error body. */
    @POST("v1/quizzes/{id}/answer")
    suspend fun answer(@Path("id") id: Long, @Body body: AnswerBody): Response<QuizAnswerDto>
}
