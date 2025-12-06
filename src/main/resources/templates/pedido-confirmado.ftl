<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Pedido Confirmado</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            color: #333333;
        }
        h2 {
            color: #2c3e50;
        }
        .pedido-info {
            margin-top: 20px;
            padding: 10px;
            border: 1px solid #dddddd;
            background-color: #f9f9f9;
        }
        .pedido-info p {
            margin: 5px 0;
        }
    </style>
</head>
<body>
    <h2>Olá ${pedido.cliente.nome}!</h2>

    <p>Seu pedido <strong>#${pedido.codigo}</strong> foi confirmado com sucesso.</p>

    <div class="pedido-info">
        <p><strong>Restaurante:</strong> ${pedido.restaurante.nome}</p>
        <p><strong>Data da confirmação:</strong> ${pedido.dataConfirmacao?string("dd/MM/yyyy HH:mm")}</p>
        <p><strong>Valor total:</strong> R$ ${pedido.valorTotal?string["#,##0.00"]}</p>
    </div>

    <p>Obrigado por comprar conosco! 🎉</p>
</body>
</html>
