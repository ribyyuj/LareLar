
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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

                val tarefas = remember {
                    mutableStateListOf<Tarefa>()
                }

                val scope = rememberCoroutineScope()

                LaunchedEffect(Unit) {
                    try {
                        val lista = ApiConfig.api.listarTarefas()

                        tarefas.clear()
                        tarefas.addAll(lista)

                    } catch (erro: Exception) {

                        Toast.makeText(
                            this@MainActivity,
                            "Erro ao carregar tarefas. Verifique o servidor.",
                            Toast.LENGTH_LONG
                        ).show()

                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Bege
                ) {

                    NavHost(
                        navController = navController,
                        startDestination = "login"
                    ) {

                        // TELA DE LOGIN
                        composable("login") {
                            TelaLogin(
                                onEntrar = {
                                    navController.navigate("tarefas")
                                }
                            )
                        }

                        // TELA DE TAREFAS
                        composable("tarefas") {
                            TelaTarefas(
                                tarefas = tarefas,

                                onVoltar = {
                                    navController.popBackStack()
                                },

                                onCadastrar = {
                                    navController.navigate("cadastro")
                                },

                                onConcluir = { indice, concluida ->

                                    val tarefa = tarefas.getOrNull(indice)

                                    if (tarefa != null) {

                                        scope.launch {
                                            try {

                                                ApiConfig.api.atualizarTarefa(
                                                    AtualizacaoTarefa(
                                                        idTarefa = tarefa.id,
                                                        concluida = concluida
                                                    )
                                                )


                                                tarefas[indice] = tarefa.copy(
                                                    concluida = concluida
                                                )

                                            } catch (erro: Exception) {

                                                Toast.makeText(
                                                    this@MainActivity,
                                                    "Erro ao atualizar tarefa.",
                                                    Toast.LENGTH_SHORT
                                                ).show()

                                            }
                                        }
                                    }
                                }
                            )
                        }

                        // TELA DE CADASTRO
                        composable("cadastro") {
                            TelaCadastroTarefa(

                                onSalvar = { nome, responsavel ->

                                    scope.launch {
                                        try {

                                            ApiConfig.api.cadastrarTarefa(
                                                NovaTarefa(
                                                    nome = nome,
                                                    responsavel = responsavel
                                                )
                                            )

                                            val lista = ApiConfig.api.listarTarefas()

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
                                                "Erro ao cadastrar tarefa.",
                                                Toast.LENGTH_SHORT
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
