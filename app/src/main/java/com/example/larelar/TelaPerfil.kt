
package com.example.larelar

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TelaPerfil(
    nomeUsuario: String,
    emailUsuario: String,
    onSalvar: (String, String) -> Unit,
    onVoltar: () -> Unit
) {

    var nome by remember(nomeUsuario) {
        mutableStateOf(nomeUsuario)
    }

    var email by remember(emailUsuario) {
        mutableStateOf(emailUsuario)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Meu Perfil",
            style = MaterialTheme.typography.headlineMedium,
            color = Marrom
        )

        OutlinedTextField(
            value = nome,
            onValueChange = { nome = it },
            label = { Text("Nome") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("E-mail") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                onSalvar(nome, email)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Verde
            )
        ) {
            Text("Salvar alterações")
        }

        OutlinedButton(
            onClick = onVoltar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Voltar")
        }
    }
}
