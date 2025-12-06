import React from "react";

function Login() {
    const clientId = "algafood-web";
    const redirectUri = "http://localhost:3000/callback";
    const scope = "read write";
    const backendUrl = "http://localhost:8080";

    const handleLogin = () => {
        // Monta a URL de autorização corretamente
        const authUrl = `${backendUrl}/oauth2/authorize` +
            `?response_type=code` +
            `&client_id=${clientId}` +
            `&scope=${encodeURIComponent(scope)}` +
            `&redirect_uri=${encodeURIComponent(redirectUri)}`;

        // Redireciona o navegador para o Authorization Server
        window.location.href = authUrl;
    };

    return (
        <div style={{
            display: "flex",
            flexDirection: "column",
            justifyContent: "center",
            alignItems: "center",
            height: "100vh",
            backgroundColor: "#f5f5f5"
        }}>
            <h2 style={{ marginBottom: "2rem", color: "#333" }}>Login no Algafood</h2>
            <button
                onClick={handleLogin}
                style={{
                    padding: "0.75rem 1.5rem",
                    fontSize: "1rem",
                    backgroundColor: "#4CAF50",
                    color: "white",
                    border: "none",
                    borderRadius: "8px",
                    cursor: "pointer"
                }}
            >
                Entrar
            </button>
        </div>
    );
}

export default Login;
