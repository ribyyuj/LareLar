package com.example.larelar

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface ApiService {

    @GET("tarefas.php")
    suspend fun listarTarefas(): List<Tarefa>

    @POST("tarefas.php")
    suspend fun cadastrarTarefa(
        @Body tarefa: NovaTarefa
    ): RespostaApi

    @PUT("tarefas.php")
    suspend fun atualizarTarefa(
        @Body tarefa: AtualizacaoTarefa
    ): RespostaApi
}

data class NovaTarefa(
    val nome: String,
    val responsavel: String
)

data class AtualizacaoTarefa(
    @com.google.gson.annotations.SerializedName("id_tarefa")
    val idTarefa: Int,
    val concluida: Boolean
)

data class RespostaApi(
    val mensagem: String? = null,
    @com.google.gson.annotations.SerializedName("id_tarefa")
    val idTarefa: Int? = null,
    val erro: String? = null
)