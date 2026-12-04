
package com.example.larelar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun TelaCadastroUsuario(
    onVoltar: () -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var mensagem by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bege)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Criar conta",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Verde
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Branco
            ),
            shape = RoundedCornerShape(20.dp)
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    label = { Text("Nome") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("E-mail") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = senha,
                    onValueChange = { senha = it },
                    label = { Text("Senha") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (mensagem.isNotEmpty()) {
                    Text(
                        text = mensagem,
                        color = Marrom
                    )
                }

                Button(
                    onClick = {
                        if (nome.isBlank() || email.isBlank() || senha.isBlank()) {
                            mensagem = "Preencha todos os campos."
                        } else if (senha.length < 8) {
                            mensagem = "A senha precisa ter pelo menos 8 caracteres."
                        } else {
                            scope.launch {
                                carregando = true
                                mensagem = ""

                                try {
                                    val resposta = ApiConfig.api.autenticarUsuario(
                                        DadosUsuario(
                                            acao = "cadastrar",
                                            nome = nome.trim(),
                                            email = email.trim(),
                                            senha = senha
                                        )
                                    )

                                    if (!resposta.erro.isNullOrBlank()) {
                                        mensagem = resposta.erro
                                    } else if (resposta.mensagem != null) {
                                        mensagem = "Conta criada com sucesso!"
                                    } else {
                                        mensagem = "Não foi possível criar a conta."
                                    }

                                } catch (e: Exception) {
                                    mensagem = "Erro: ${e.toString()}"
                                } finally {
                                    carregando = false
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = !carregando,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Verde
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (carregando) {
                        CircularProgressIndicator(
                            color = Branco,
                            modifier = Modifier.height(24.dp)
                        )
                    } else {
                        Text("Cadastrar")
                    }
                }

                Button(
                    onClick = onVoltar,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !carregando,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Marrom
                    )
                ) {
                    Text("Voltar")
                }
            }
        }
    }
}
