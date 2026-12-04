package com.example.larelar

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TelaCadastroTarefa(
    salvando: Boolean,
    onSalvar: (String, String) -> Unit,
    onVoltar: () -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var responsavel by remember { mutableStateOf("") }
    var mensagem by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Text(
            text = "Nova tarefa",
            fontSize = 26.sp,
            color = Verde
        )

        OutlinedTextField(
            value = nome,
            onValueChange = { nome = it },
            label = { Text("Nome da tarefa") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !salvando,
            singleLine = true
        )

        OutlinedTextField(
            value = responsavel,
            onValueChange = { responsavel = it },
            label = { Text("Responsável") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !salvando,
            singleLine = true
        )

        if (mensagem.isNotEmpty()) {
            Text(mensagem, color = Marrom)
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
            enabled = !salvando,
            colors = ButtonDefaults.buttonColors(containerColor = Verde)
        ) {
            if (salvando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Branco,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Salvando...")
            } else {
                Text("Salvar tarefa")
            }
        }

        OutlinedButton(
            onClick = onVoltar,
            modifier = Modifier.fillMaxWidth(),
            enabled = !salvando
        ) {
            Text("Voltar")
        }
    }
}
