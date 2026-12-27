package com.khangtm.pokepoke.feature.chatbot.impl.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/** Backend `docs/api.md` §17. */
internal interface ChatbotApi {
    @GET("v1/chatbot/intro")
    suspend fun intro(): ChatbotIntroDto

    @POST("v1/chatbot")
    suspend fun send(@Body body: ChatbotMessageBody): ChatbotReplyDto
}
