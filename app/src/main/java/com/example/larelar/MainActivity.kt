
package com.example.larelar

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {

                val navController = rememberNavController()
                val tarefas = remember { mutableStateListOf<Tarefa>() }
                val tarefasAtualizando = remember { mutableStateListOf<Int>() }
                val scope = rememberCoroutineScope()

                var carregando by remember { mutableStateOf(false) }
                var salvando by remember { mutableStateOf(false) }
                var nomePerfil by remember { mutableStateOf("Usuário") }
                var emailPerfil by remember { mutableStateOf("") }
                var idUsuario by remember { mutableStateOf<Int?>(null) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Bege
                ) {

                    NavHost(
                        navController = navController,
                        startDestination = "login"
                    ) {

                        composable("login") {
                            TelaLogin(
                                onCadastrar = {
                                    navController.navigate("cadastroUsuario")
                                },
                                onEntrar = { usuario ->

                                    val usuarioId = usuario.idUsuario ?: 0

                                    idUsuario = usuarioId
                                    nomePerfil = usuario.nome ?: "Usuário"
                                    emailPerfil = usuario.email ?: ""

                                    carregando = true

                                    scope.launch {
                                        try {
                                            val lista = ApiConfig.api.listarTarefas(
                                                idUsuario = usuarioId
                                            )

                                            tarefas.clear()
                                            tarefas.addAll(lista)

                                        } catch (erro: Exception) {
                                            Toast.makeText(
                                                this@MainActivity,
                                                "Não foi possível carregar as tarefas.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        } finally {
                                            carregando = false

                                            navController.navigate("tarefas") {
                                                popUpTo("login") {
                                                    inclusive = true
                                                }
                                            }
                                        }
                                    }
                                }
                            )
                        }

                        composable("cadastroUsuario") {
                            TelaCadastroUsuario(
                                onVoltar = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("tarefas") {
                            TelaTarefas(
                                tarefas = tarefas,
                                carregando = carregando,
                                tarefasAtualizando = tarefasAtualizando,

                                onVoltar = {
                                    idUsuario = null
                                    nomePerfil = "Usuário"
                                    emailPerfil = ""
                                    tarefas.clear()
                                    tarefasAtualizando.clear()

                                    navController.navigate("login") {
                                        popUpTo("tarefas") {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                },

                                onCadastrar = {
                                    navController.navigate("cadastro")
                                },

                                onConcluir = { indice, concluida ->

                                    val tarefa = tarefas.getOrNull(indice)

                                    if (tarefa != null &&
                                        tarefa.id !in tarefasAtualizando
                                    ) {
                                        tarefasAtualizando.add(tarefa.id)

                                        scope.launch {
                                            try {
                                                val resposta =
                                                    ApiConfig.api.atualizarTarefa(
                                                        AtualizacaoTarefa(
                                                            idTarefa = tarefa.id,
                                                            concluida = concluida,
                                                            idUsuario = idUsuario ?: 0
                                                        )
                                                    )

                                                verificarResposta(resposta)

                                                tarefas[indice] = tarefa.copy(
                                                    concluida = concluida
                                                )

                                            } catch (erro: Exception) {
                                                Toast.makeText(
                                                    this@MainActivity,
                                                    "Não foi possível atualizar a tarefa.",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } finally {
                                                tarefasAtualizando.remove(tarefa.id)
                                            }
                                        }
                                    }
                                },

                                onAbrirDetalhes = { tarefa ->
                                    navController.navigate("detalhes/${tarefa.id}")
                                },

                                onAbrirPerfil = {
                                    navController.navigate("perfil")
                                }
                            )
                        }

                        composable("detalhes/{id}") { entrada ->

                            val id = entrada.arguments
                                ?.getString("id")
                                ?.toIntOrNull()

                            val tarefa = tarefas.find { it.id == id }

                            if (tarefa != null) {

                                TelaDetalhesTarefa(
                                    tarefa = tarefa,
                                    processando = tarefa.id in tarefasAtualizando,

                                    onSalvar = { nome, responsavel ->

                                        if (tarefa.id !in tarefasAtualizando) {
                                            tarefasAtualizando.add(tarefa.id)

                                            scope.launch {
                                                try {
                                                    val resposta =
                                                        ApiConfig.api.atualizarTarefa(
                                                            AtualizacaoTarefa(
                                                                idTarefa = tarefa.id,
                                                                nome = nome,
                                                                responsavel = responsavel,
                                                                idUsuario = idUsuario ?: 0
                                                            )
                                                        )

                                                    verificarResposta(resposta)

                                                    val indice = tarefas.indexOfFirst {
                                                        it.id == tarefa.id
                                                    }

                                                    if (indice != -1) {
                                                        tarefas[indice] = tarefa.copy(
                                                            nome = nome,
                                                            responsavel = responsavel
                                                        )
                                                    }

                                                    navController.popBackStack()

                                                    Toast.makeText(
                                                        this@MainActivity,
                                                        "Tarefa atualizada!",
                                                        Toast.LENGTH_SHORT
                                                    ).show()

                                                } catch (erro: Exception) {
                                                    Toast.makeText(
                                                        this@MainActivity,
                                                        "Não foi possível editar a tarefa.",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                } finally {
                                                    tarefasAtualizando.remove(tarefa.id)
                                                }
                                            }
                                        }
                                    },

                                    onExcluir = {

                                        if (tarefa.id !in tarefasAtualizando) {
                                            tarefasAtualizando.add(tarefa.id)

                                            scope.launch {
                                                try {
                                                    val resposta =
                                                        ApiConfig.api.excluirTarefa(
                                                            tarefa.id,
                                                            idUsuario ?: 0
                                                        )

                                                    verificarResposta(resposta)

                                                    tarefas.removeAll {
                                                        it.id == tarefa.id
                                                    }

                                                    navController.navigate("tarefas") {
                                                        popUpTo("tarefas") {
                                                            inclusive = false
                                                        }
                                                        launchSingleTop = true
                                                    }

                                                    Toast.makeText(
                                                        this@MainActivity,
                                                        "Tarefa excluída!",
                                                        Toast.LENGTH_SHORT
                                                    ).show()

                                                } catch (erro: Exception) {
                                                    Toast.makeText(
                                                        this@MainActivity,
                                                        "Erro: ${erro.message}",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                } finally {
                                                    tarefasAtualizando.remove(tarefa.id)
                                                }
                                            }
                                        }
                                    },

                                    onAlterarConclusao = { concluida ->

                                        if (tarefa.id !in tarefasAtualizando) {
                                            tarefasAtualizando.add(tarefa.id)

                                            scope.launch {
                                                try {
                                                    val resposta =
                                                        ApiConfig.api.atualizarTarefa(
                                                            AtualizacaoTarefa(
                                                                idTarefa = tarefa.id,
                                                                concluida = concluida,
                                                                idUsuario = idUsuario ?: 0
                                                            )
                                                        )

                                                    verificarResposta(resposta)

                                                    val indice = tarefas.indexOfFirst {
                                                        it.id == tarefa.id
                                                    }

                                                    if (indice != -1) {
                                                        tarefas[indice] = tarefa.copy(
                                                            concluida = concluida
                                                        )
                                                    }

                                                } catch (erro: Exception) {
                                                    Toast.makeText(
                                                        this@MainActivity,
                                                        "Não foi possível alterar o status.",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                } finally {
                                                    tarefasAtualizando.remove(tarefa.id)
                                                }
                                            }
                                        }
                                    },

                                    onVoltar = {
                                        navController.popBackStack()
                                    }
                                )

                            } else {
                                LaunchedEffect(id) {
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Tarefa não encontrada.",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    navController.popBackStack()
                                }
                            }
                        }

                        composable("cadastro") {

                            TelaCadastroTarefa(
                                salvando = salvando,

                                onSalvar = { nome, responsavel ->

                                    if (!salvando) {
                                        salvando = true

                                        scope.launch {
                                            try {
                                                val resposta =
                                                    ApiConfig.api.cadastrarTarefa(
                                                        NovaTarefa(
                                                            nome = nome,
                                                            responsavel = responsavel,
                                                            idUsuario = idUsuario ?: 0
                                                        )
                                                    )

                                                verificarResposta(resposta)

                                                val lista =
                                                    ApiConfig.api.listarTarefas(
                                                        idUsuario = idUsuario ?: 0
                                                    )

                                                tarefas.clear()
                                                tarefas.addAll(lista)

                                                navController.popBackStack()

                                                Toast.makeText(
                                                    this@MainActivity,
                                                    "Tarefa cadastrada!",
                                                    Toast.LENGTH_SHORT
                                                ).show()

                                            } catch (erro: Exception) {
                                                Toast.makeText(
                                                    this@MainActivity,
                                                    "Não foi possível cadastrar a tarefa.",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } finally {
                                                salvando = false
                                            }
                                        }
                                    }
                                },

                                onVoltar = {
                                    if (!salvando) {
                                        navController.popBackStack()
                                    }
                                }
                            )
                        }

                        composable("perfil") {

                            TelaPerfil(
                                nomeUsuario = nomePerfil,
                                emailUsuario = emailPerfil,


                                onSalvar = { nome, email ->

                                    scope.launch {
                                        try {
                                            val resposta = ApiConfig.api.atualizarPerfil(
                                                AtualizacaoUsuario(
                                                    idUsuario = idUsuario ?: 0,
                                                    nome = nome,
                                                    email = email
                                                )
                                            )

                                            if (!resposta.erro.isNullOrBlank()) {
                                                throw IllegalStateException(resposta.erro)
                                            }

                                            nomePerfil = resposta.nome ?: nome
                                            emailPerfil = resposta.email ?: email

                                            Toast.makeText(
                                                this@MainActivity,
                                                "Perfil atualizado com sucesso!",
                                                Toast.LENGTH_SHORT
                                            ).show()

                                        } catch (erro: Exception) {
                                            Toast.makeText(
                                                this@MainActivity,
                                                erro.message ?: "Não foi possível atualizar o perfil.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                },


                                onVoltar = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun verificarResposta(resposta: RespostaApi) {
    if (!resposta.erro.isNullOrBlank()) {
        throw IllegalStateException(resposta.erro)
    }
}
