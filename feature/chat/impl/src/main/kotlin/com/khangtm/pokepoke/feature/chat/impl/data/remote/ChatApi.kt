package com.khangtm.pokepoke.feature.chat.impl.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/** Backend `docs/api.md` §17. */
internal interface ChatApi {
    @GET("v1/chat/intro")
    suspend fun intro(): ChatIntroDto

    @POST("v1/chat")
    suspend fun send(@Body body: ChatMessageBody): ChatReplyDto
}
