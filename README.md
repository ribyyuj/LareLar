# 🏡 LareLar — Aplicativo de Gerenciamento de Tarefas

O **LareLar** é um aplicativo Android desenvolvido como projeto final do curso técnico em Informática. Seu objetivo é facilitar a organização das tarefas domésticas, permitindo cadastrar, visualizar, atualizar, concluir e excluir tarefas.

O aplicativo também possui funcionalidades de cadastro, autenticação de usuários e gerenciamento de perfil.

## 👩‍💻 Integrantes do projeto

- Julia Conceição da Cruz
- Matheus Ferreira
- Marcela Vargas

## 📌 Funcionalidades

- Cadastro de usuários.
- Login de usuários.
- Cadastro de tarefas.
- Listagem de tarefas.
- Identificação do responsável por cada tarefa.
- Visualização dos detalhes das tarefas.
- Atualização das informações das tarefas.
- Exclusão de tarefas.
- Marcação de tarefas como concluídas ou pendentes.
- Visualização e atualização do perfil do usuário.
- Alteração do nome e do e-mail.
- Separação das tarefas de acordo com o usuário conectado.

## 🛠️ Tecnologias utilizadas

### Aplicativo Android
- Kotlin
- Android Studio
- Jetpack Compose
- Retrofit
- Gson
- Navigation Compose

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
│           │   ├── TelaDetalhesTarefa.kt
│           │   ├── TelaPerfil.kt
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

### Tabela `usuarios`

| Campo | Finalidade |
|---|---|
| id_usuario | Identificador do usuário |
| nome | Nome do usuário |
| email | E-mail de acesso |
| senha | Senha armazenada com hash |

### Tabela `tarefas`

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

O sistema utiliza dois arquivos PHP principais.

### Usuários — `usuarios.php`

| Método HTTP | Operação |
|---|---|
| POST | Cadastro e login de usuários |
| PUT | Atualização do perfil do usuário |

No método POST, as ações são identificadas pelo campo `acao`, utilizando os valores `cadastrar` e `login`.

No método PUT, a ação `atualizar` permite modificar o nome e o e-mail do usuário.

### Tarefas — `tarefas.php`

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

## 🧪 Testes realizados

Durante o desenvolvimento, foram realizados testes das funcionalidades do aplicativo e da comunicação com a API e o banco de dados.

Foram testadas as seguintes operações:

- Cadastro e login de usuários.
- Cadastro e consulta de tarefas.
- Atualização das informações das tarefas.
- Marcação de tarefas como concluídas ou pendentes.
- Exclusão de tarefas.
- Atualização do nome e do e-mail no perfil.
- Login utilizando o novo e-mail cadastrado.
- Persistência dos dados no banco de dados MySQL.

## 🔐 Segurança

As senhas dos usuários são armazenadas utilizando a função `password_hash()` do PHP e verificadas com `password_verify()` durante o login.

O projeto utiliza um servidor local para desenvolvimento e testes. Para uma implantação real, seriam necessárias configurações adicionais de segurança.

## 📚 Desenvolvimento

Projeto desenvolvido como atividade acadêmica do curso técnico em Informática.

**Integrantes:**
- Julia Conceição da Cruz
- Matheus Ferreira
- Marcela Vargas

**Repositório GitHub:**

https://github.com/ribyyuj/LareLar

---

**LareLar — Organização e praticidade para as tarefas do dia a dia.**