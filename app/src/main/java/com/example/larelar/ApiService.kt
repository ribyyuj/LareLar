
package com.example.larelar

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface ApiService {

    @GET("tarefas.php")
    suspend fun listarTarefas(
        @Query("id_usuario") idUsuario: Int
    ): List<Tarefa>

    @POST("tarefas.php")
    suspend fun cadastrarTarefa(
        @Body tarefa: NovaTarefa
    ): RespostaApi

    @PUT("tarefas.php")
    suspend fun atualizarTarefa(
        @Body tarefa: AtualizacaoTarefa
    ): RespostaApi

    @DELETE("tarefas.php")
    suspend fun excluirTarefa(
        @Query("id_tarefa") idTarefa: Int,
        @Query("id_usuario") idUsuario: Int
    ): RespostaApi

    @Headers("Content-Type: application/json")
    @POST("usuarios.php")
    suspend fun autenticarUsuario(
        @Body usuario: DadosUsuario
    ): RespostaUsuario

    @Headers("Content-Type: application/json")
    @PUT("usuarios.php")
    suspend fun atualizarPerfil(
        @Body usuario: AtualizacaoUsuario
    ): RespostaUsuario
}

data class NovaTarefa(
    val nome: String,
    val responsavel: String,
    @SerializedName("id_usuario")
    val idUsuario: Int
)

data class AtualizacaoTarefa(
    @SerializedName("id_tarefa")
    val idTarefa: Int,
    val nome: String? = null,
    val responsavel: String? = null,
    val concluida: Boolean? = null,
    @SerializedName("id_usuario")
    val idUsuario: Int
)

data class RespostaApi(
    val mensagem: String? = null,
    @SerializedName("id_tarefa")
    val idTarefa: Int? = null,
    val erro: String? = null
)

data class DadosUsuario(
    val acao: String,
    val nome: String? = null,
    val email: String,
    val senha: String
)

data class AtualizacaoUsuario(
    val acao: String = "atualizar",
    @SerializedName("id_usuario")
    val idUsuario: Int,
    val nome: String,
    val email: String
)

data class RespostaUsuario(
    val mensagem: String? = null,
    @SerializedName("id_usuario")
    val idUsuario: Int? = null,
    val nome: String? = null,
    val email: String? = null,
    val erro: String? = null
)
