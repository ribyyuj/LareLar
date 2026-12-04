
package com.example.larelar

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TelaDetalhesTarefa(
    tarefa: Tarefa,
    processando: Boolean,
    onSalvar: (String, String) -> Unit,
    onExcluir: () -> Unit,
    onAlterarConclusao: (Boolean) -> Unit,
    onVoltar: () -> Unit
) {

    var nome by remember(tarefa.id) {
        mutableStateOf(tarefa.nome)
    }

    var responsavel by remember(tarefa.id) {
        mutableStateOf(tarefa.responsavel)
    }

    var mensagem by remember {
        mutableStateOf("")
    }

    var confirmarExclusao by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Detalhes da tarefa",
            fontSize = 26.sp,
            color = Verde
        )

        OutlinedTextField(
            value = nome,
            onValueChange = { nome = it },
            label = { Text("Nome da tarefa") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !processando
        )

        OutlinedTextField(
            value = responsavel,
            onValueChange = { responsavel = it },
            label = { Text("Responsável") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !processando
        )

        Text(
            text = if (tarefa.concluida) {
                "Status: Concluída"
            } else {
                "Status: Pendente"
            },
            color = Verde,
            fontSize = 16.sp
        )

        Button(
            onClick = {
                onAlterarConclusao(!tarefa.concluida)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !processando,
            colors = ButtonDefaults.buttonColors(
                containerColor = Verde
            )
        ) {
            Text(
                if (tarefa.concluida) {
                    "Marcar como pendente"
                } else {
                    "Marcar como concluída"
                }
            )
        }

        Button(
            onClick = {
                if (nome.isBlank() || responsavel.isBlank()) {
                    mensagem = "Preencha todos os campos."
                } else {
                    mensagem = ""
                    onSalvar(nome.trim(), responsavel.trim())
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !processando,
            colors = ButtonDefaults.buttonColors(
                containerColor = Verde
            )
        ) {
            Text("Salvar alterações")
        }

        OutlinedButton(
            onClick = {
                confirmarExclusao = true
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !processando
        ) {
            Text("Excluir tarefa")
        }

        OutlinedButton(
            onClick = onVoltar,
            modifier = Modifier.fillMaxWidth(),
            enabled = !processando
        ) {
            Text("Voltar")
        }

        if (mensagem.isNotEmpty()) {
            Text(
                text = mensagem,
                color = Marrom
            )
        }
    }

    if (confirmarExclusao) {
        AlertDialog(
            onDismissRequest = {
                confirmarExclusao = false
            },
            title = {
                Text("Excluir tarefa")
            },
            text = {
                Text("Deseja realmente excluir esta tarefa?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarExclusao = false
                        onExcluir()
                    }
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmarExclusao = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}
