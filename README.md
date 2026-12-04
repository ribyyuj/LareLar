# 🏡 LareLar — Aplicativo de Gerenciamento de Tarefas

O **LareLar** é um aplicativo Android desenvolvido como projeto final do curso técnico em Informática. Seu objetivo é facilitar a organização das tarefas domésticas, permitindo cadastrar, visualizar, atualizar e excluir tarefas.

O aplicativo também possui funcionalidades de cadastro e autenticação de usuários.

## 📌 Funcionalidades

- Cadastro de usuários.
- Login de usuários.
- Cadastro de tarefas.
- Listagem de tarefas.
- Identificação do responsável por cada tarefa.
- Atualização das informações das tarefas.
- Exclusão de tarefas.
- Marcação de tarefas como concluídas ou pendentes.

## 🛠️ Tecnologias utilizadas

### Aplicativo Android
- Kotlin
- Android Studio
- Jetpack Compose
- Retrofit
- Gson

### Back-end e banco de dados
- PHP
- MySQL
- Apache
- USBWebServer

## 📂 Organização do projeto

A estrutura principal do projeto Android está organizada da seguinte maneira:

```text
LareLar/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/example/larelar/
│           │   ├── MainActivity.kt
│           │   ├── TelaLogin.kt
│           │   ├── TelaInicial.kt
│           │   ├── TelaCadastroTarefa.kt
│           │   ├── TelaCadastroUsuario.kt
│           │   ├── DadosTarefas.kt
│           │   ├── ApiService.kt
│           │   └── ApiConfig.kt
│           └── AndroidManifest.xml
```

O back-end PHP fica organizado no servidor local:

```text
www/
└── larelar/
    ├── conexao.php
    └── api/
        ├── tarefas.php
        └── usuarios.php
```

## ⚙️ Configuração do ambiente

Para executar o projeto, é necessário ter:

- Android Studio instalado.
- USBWebServer ou outro servidor compatível com PHP e MySQL.
- Banco de dados MySQL configurado.
- Emulador Android ou dispositivo físico.
- Conexão entre o aplicativo e o servidor local.

## 🗄️ Configuração do banco de dados

1. Inicie o USBWebServer.
2. Ative os serviços Apache e MySQL.
3. Acesse o phpMyAdmin.
4. Crie um banco de dados chamado `larelar`.
5. Crie as tabelas necessárias para armazenar os usuários e as tarefas.

A tabela `usuarios` utiliza os campos:

| Campo | Finalidade |
|---|---|
| id_usuario | Identificador do usuário |
| nome | Nome do usuário |
| email | E-mail de acesso |
| senha | Senha armazenada com hash |

A tabela `tarefas` utiliza os campos:

| Campo | Finalidade |
|---|---|
| id_tarefa | Identificador da tarefa |
| nome | Nome da tarefa |
| responsavel | Pessoa responsável |
| concluida | Situação da tarefa |
| id_usuario | Usuário relacionado à tarefa |

**Importante:** os nomes dos campos devem corresponder aos utilizados nos arquivos PHP.

## 🌐 Configuração da API

O aplicativo utiliza Retrofit para realizar a comunicação com o servidor PHP.

No arquivo `ApiConfig.kt`, o endereço do servidor está configurado assim:

```kotlin
private const val BASE_URL =
    "http://10.0.2.2/larelar/api/"
```

O endereço `10.0.2.2` permite que o emulador Android acesse o servidor local do computador.

Se estiver utilizando um celular físico, será necessário substituir esse endereço pelo IP local do computador, mantendo o restante do caminho da API.

O arquivo `AndroidManifest.xml` também precisa permitir o acesso à internet:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

E, para permitir a comunicação HTTP durante o desenvolvimento:

```xml
android:usesCleartextTraffic="true"
```

## 🔗 Endpoints da API

O sistema utiliza dois arquivos PHP principais:

### Usuários — `usuarios.php`

Recebe requisições para:

- Cadastro de usuários.
- Login de usuários.

As ações são identificadas pelo campo `acao`, com os valores `cadastrar` e `login`.

### Tarefas — `tarefas.php`

Realiza operações relacionadas às tarefas:

| Método HTTP | Operação |
|---|---|
| GET | Listar tarefas |
| POST | Cadastrar tarefa |
| PUT | Atualizar tarefa |
| DELETE | Excluir tarefa |

A comunicação entre o aplicativo e a API utiliza dados no formato JSON.

## ▶️ Como executar o projeto

### 1. Preparar o servidor

- Inicie o USBWebServer.
- Ative Apache e MySQL.
- Verifique se o banco `larelar` está disponível.
- Confira se os arquivos PHP estão na pasta correta.

### 2. Abrir o aplicativo

- Abra o Android Studio.
- Selecione a opção de abrir um projeto existente.
- Escolha a pasta do projeto LareLar.
- Aguarde a sincronização do Gradle.

### 3. Verificar a conexão

- Confira o endereço configurado em `ApiConfig.kt`.
- Verifique se o servidor está ativo.
- Confirme se o emulador consegue acessar os arquivos PHP.

### 4. Executar

- Inicie um emulador Android ou conecte um dispositivo compatível.
- Clique em **Run** no Android Studio.
- Aguarde a instalação e inicialização do aplicativo.

## 🧪 Testes

Durante o desenvolvimento, foram realizados testes relacionados à comunicação com a API e ao banco de dados.

Foram verificadas operações de consulta, cadastro, atualização e exclusão de tarefas, além das respostas dos endpoints de usuários.

Os testes de interface e autenticação devem ser conferidos no ambiente de execução para validar o funcionamento completo do aplicativo.

## 🔐 Segurança

As senhas dos usuários são armazenadas utilizando a função `password_hash()` do PHP e verificadas com `password_verify()` durante o login.

O projeto utiliza um servidor local para desenvolvimento e testes. Para uma implantação real, seriam necessárias configurações adicionais de segurança.

## 👩‍💻 Desenvolvimento

Projeto desenvolvido como atividade acadêmica do curso técnico em Informática.

**Repositório GitHub:**  
https://github.com/ribyyuj/LareLar

---

**LareLar — Organização e praticidade para as tarefas do dia a dia.**