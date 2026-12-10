
<?php
header("Content-Type: application/json; charset=UTF-8");

require_once "../conexao.php";

$dados = json_decode(file_get_contents("php://input"), true);

if (!is_array($dados)) {
    http_response_code(400);
    echo json_encode(["erro" => "Dados inválidos."]);
    exit;
}

$acao = $dados["acao"] ?? "";
$email = trim($dados["email"] ?? "");

if ($acao === "atualizar") {
    $idUsuario = filter_var($dados["id_usuario"] ?? null, FILTER_VALIDATE_INT);
    $nome = trim($dados["nome"] ?? "");

    if (!$idUsuario || $nome === "" || $email === "") {
        http_response_code(400);
        echo json_encode(["erro" => "Preencha todos os campos."]);
        exit;
    }

    try {
        $consulta = $conexao->prepare(
            "SELECT id_usuario FROM usuarios WHERE email = ? AND id_usuario <> ?"
        );
        $consulta->execute([$email, $idUsuario]);

        if ($consulta->fetch()) {
            http_response_code(409);
            echo json_encode(["erro" => "Este e-mail já está cadastrado."]);
            exit;
        }

        $atualizar = $conexao->prepare(
            "UPDATE usuarios SET nome = ?, email = ? WHERE id_usuario = ?"
        );

        $atualizar->execute([$nome, $email, $idUsuario]);

        echo json_encode([
            "mensagem" => "Perfil atualizado com sucesso.",
            "id_usuario" => (int) $idUsuario,
            "nome" => $nome,
            "email" => $email
        ]);

    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode(["erro" => "Não foi possível atualizar o perfil."]);
    }

    exit;
}

$senha = $dados["senha"] ?? "";

if ($email === "" || $senha === "") {
    http_response_code(400);
    echo json_encode(["erro" => "Preencha e-mail e senha."]);
    exit;
}

if ($acao === "cadastrar") {
    $nome = trim($dados["nome"] ?? "");

    if ($nome === "") {
        http_response_code(400);
        echo json_encode(["erro" => "Informe o nome."]);
        exit;
    }

    if (strlen($senha) < 8) {
        http_response_code(400);
        echo json_encode(["erro" => "A senha deve ter pelo menos 8 caracteres."]);
        exit;
    }

    try {
        $consulta = $conexao->prepare(
            "SELECT id_usuario FROM usuarios WHERE email = ?"
        );
        $consulta->execute([$email]);

        if ($consulta->fetch()) {
            http_response_code(409);
            echo json_encode(["erro" => "Este e-mail já está cadastrado."]);
            exit;
        }

        $senhaHash = password_hash($senha, PASSWORD_DEFAULT);

        $inserir = $conexao->prepare(
            "INSERT INTO usuarios (nome, email, senha) VALUES (?, ?, ?)"
        );

        $inserir->execute([$nome, $email, $senhaHash]);

        echo json_encode([
            "mensagem" => "Usuário cadastrado com sucesso.",
            "id_usuario" => (int) $conexao->lastInsertId(),
            "nome" => $nome,
            "email" => $email
        ]);

    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode(["erro" => "Não foi possível cadastrar o usuário."]);
    }

    exit;
}

if ($acao === "login") {
    try {
        $consulta = $conexao->prepare(
            "SELECT id_usuario, nome, email, senha FROM usuarios WHERE email = ?"
        );

        $consulta->execute([$email]);
        $usuarioEncontrado = $consulta->fetch();

        if (!$usuarioEncontrado || !password_verify($senha, $usuarioEncontrado["senha"])) {
            http_response_code(401);
            echo json_encode(["erro" => "E-mail ou senha incorretos."]);
            exit;
        }

        echo json_encode([
            "mensagem" => "Login realizado com sucesso.",
            "id_usuario" => (int) $usuarioEncontrado["id_usuario"],
            "nome" => $usuarioEncontrado["nome"],
            "email" => $usuarioEncontrado["email"]
        ]);

    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode(["erro" => "Não foi possível realizar o login."]);
    }

    exit;
}

http_response_code(400);
echo json_encode(["erro" => "Ação inválida."]);
