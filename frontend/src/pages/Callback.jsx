import { useEffect, useState } from "react";

function Callback() {
    const [message, setMessage] = useState("Processando login...");

    useEffect(() => {
        const params = new URLSearchParams(window.location.search);
        const code = params.get("code");

        if (code) {
            const clientId = "algafood-web";
            const clientSecret = "algafood-secret";
            const redirectUri = "http://localhost:3000/callback";

            // Monta o corpo da requisição para /oauth2/token
            const body = new URLSearchParams({
                grant_type: "authorization_code",
                code: code,
                redirect_uri: redirectUri
            });

            fetch("http://localhost:8080/oauth2/token", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded",
                    "Authorization": "Basic " + btoa(clientId + ":" + clientSecret)
                },
                body: body.toString()
            })
            .then(res => {
                if (!res.ok) {
                    throw new Error("Erro ao trocar código por token");
                }
                return res.json();
            })
            .then(data => {
                localStorage.setItem("access_token", data.access_token);
                setMessage("✅ Login realizado com sucesso! Redirecionando...");
                setTimeout(() => {
                    window.location.href = "/home";
                }, 2000);
            })
            .catch(err => {
                console.error(err);
                setMessage("❌ Erro ao realizar login. Tente novamente.");
            });
        } else {
            setMessage("❌ Nenhum código de autorização encontrado.");
        }
    }, []);

    return (
        <div style={{
            display: "flex",
            justifyContent: "center",
            alignItems: "center",
            height: "100vh",
            fontSize: "1.2rem",
            color: "#333"
        }}>
            {message}
        </div>
    );
}

export default Callback;
