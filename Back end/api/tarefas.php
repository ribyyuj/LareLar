
<?php
header("Content-Type: application/json; charset=UTF-8");

require_once "../conexao.php";

$metodo = $_SERVER["REQUEST_METHOD"];

if ($metodo === "GET") {
    $idUsuario = filter_input(INPUT_GET, "id_usuario", FILTER_VALIDATE_INT);

    if (!$idUsuario) {
        http_response_code(400);
        echo json_encode(["erro" => "Usuário não informado."]);
        exit;
    }

    try {
        $consulta = $conexao->prepare(
            "SELECT id_tarefa, nome, responsavel, concluida, id_usuario
             FROM tarefas
             WHERE id_usuario = ?
             ORDER BY id_tarefa DESC"
        );

        $consulta->execute([$idUsuario]);
        $tarefas = $consulta->fetchAll();

        foreach ($tarefas as &$tarefa) {
            $tarefa["id_tarefa"] = (int) $tarefa["id_tarefa"];
            $tarefa["id_usuario"] = (int) $tarefa["id_usuario"];
            $tarefa["concluida"] = (bool) $tarefa["concluida"];
        }

        echo json_encode($tarefas);

    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode(["erro" => "Não foi possível listar as tarefas."]);
    }

    exit;
}

$dados = [];

if ($metodo === "POST" || $metodo === "PUT") {
    $dados = json_decode(file_get_contents("php://input"), true);

    if (!is_array($dados)) {
        http_response_code(400);
        echo json_encode(["erro" => "Dados inválidos."]);
        exit;
    }
}

if ($metodo === "POST") {
    $nome = trim($dados["nome"] ?? "");
    $responsavel = trim($dados["responsavel"] ?? "");
    $idUsuario = filter_var($dados["id_usuario"] ?? null, FILTER_VALIDATE_INT);

    if ($nome === "" || $responsavel === "" || !$idUsuario) {
        http_response_code(400);
        echo json_encode(["erro" => "Preencha todos os campos da tarefa."]);
        exit;
    }

    try {
        $inserir = $conexao->prepare(
            "INSERT INTO tarefas (nome, responsavel, concluida, id_usuario)
             VALUES (?, ?, 0, ?)"
        );

        $inserir->execute([$nome, $responsavel, $idUsuario]);

        echo json_encode([
            "mensagem" => "Tarefa cadastrada com sucesso.",
            "id_tarefa" => (int) $conexao->lastInsertId()
        ]);

    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode(["erro" => "Não foi possível cadastrar a tarefa."]);
    }

    exit;
}

if ($metodo === "PUT") {
    $idTarefa = filter_var($dados["id_tarefa"] ?? null, FILTER_VALIDATE_INT);
    $idUsuario = filter_var($dados["id_usuario"] ?? null, FILTER_VALIDATE_INT);

    if (!$idTarefa || !$idUsuario) {
        http_response_code(400);
        echo json_encode(["erro" => "Tarefa ou usuário não informado."]);
        exit;
    }

    $campos = [];
    $valores = [];

    if (array_key_exists("nome", $dados) && $dados["nome"] !== null) {
        $nome = trim($dados["nome"]);

        if ($nome === "") {
            http_response_code(400);
            echo json_encode(["erro" => "O nome da tarefa não pode ficar vazio."]);
            exit;
        }

        $campos[] = "nome = ?";
        $valores[] = $nome;
    }

    if (array_key_exists("responsavel", $dados) && $dados["responsavel"] !== null) {
        $responsavel = trim($dados["responsavel"]);

        if ($responsavel === "") {
            http_response_code(400);
            echo json_encode(["erro" => "O responsável não pode ficar vazio."]);
            exit;
        }

        $campos[] = "responsavel = ?";
        $valores[] = $responsavel;
    }

    if (array_key_exists("concluida", $dados) && $dados["concluida"] !== null) {
        $campos[] = "concluida = ?";
        $valores[] = $dados["concluida"] ? 1 : 0;
    }

    if (count($campos) === 0) {
        http_response_code(400);
        echo json_encode(["erro" => "Nenhuma informação foi enviada para atualizar."]);
        exit;
    }

    $valores[] = $idTarefa;
    $valores[] = $idUsuario;

    try {
        $sql = "UPDATE tarefas SET " . implode(", ", $campos) .
               " WHERE id_tarefa = ? AND id_usuario = ?";

        $atualizar = $conexao->prepare($sql);
        $atualizar->execute($valores);

        if ($atualizar->rowCount() === 0) {
            $verificar = $conexao->prepare(
                "SELECT id_tarefa FROM tarefas WHERE id_tarefa = ? AND id_usuario = ?"
            );

            $verificar->execute([$idTarefa, $idUsuario]);

            if (!$verificar->fetch()) {
                http_response_code(404);
                echo json_encode(["erro" => "Tarefa não encontrada."]);
                exit;
            }
        }

        echo json_encode(["mensagem" => "Tarefa atualizada com sucesso."]);

    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode(["erro" => "Não foi possível atualizar a tarefa."]);
    }

    exit;
}

if ($metodo === "DELETE") {
    $idTarefa = filter_input(INPUT_GET, "id_tarefa", FILTER_VALIDATE_INT);
    $idUsuario = filter_input(INPUT_GET, "id_usuario", FILTER_VALIDATE_INT);

    if (!$idTarefa || !$idUsuario) {
        http_response_code(400);
        echo json_encode(["erro" => "Tarefa ou usuário não informado."]);
        exit;
    }

    try {
        $excluir = $conexao->prepare(
            "DELETE FROM tarefas WHERE id_tarefa = ? AND id_usuario = ?"
        );

        $excluir->execute([$idTarefa, $idUsuario]);

        if ($excluir->rowCount() === 0) {
            http_response_code(404);
            echo json_encode(["erro" => "Tarefa não encontrada."]);
            exit;
        }

        echo json_encode(["mensagem" => "Tarefa excluída com sucesso."]);

    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode(["erro" => "Não foi possível excluir a tarefa."]);
    }

    exit;
}

http_response_code(405);
echo json_encode(["erro" => "Método não permitido."]);
