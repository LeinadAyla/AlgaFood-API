import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

function Home() {
    const [cozinhas, setCozinhas] = useState([]);
    const [loading, setLoading] = useState(true);
    const navigate = useNavigate();

    useEffect(() => {
        const token = localStorage.getItem("access_token");

        // Se não houver token, redireciona para /login
        if (!token) {
            navigate("/login");
            return;
        }

        fetch("http://localhost:8080/cozinhas", {
            headers: {
                "Authorization": `Bearer ${token}`
            }
        })
        .then(res => res.json())
        .then(data => {
            setCozinhas(data.content || []);
            setLoading(false);
        })
        .catch(() => {
            setLoading(false);
        });
    }, [navigate]);

    return (
        <div style={{
            padding: "2rem",
            fontFamily: "Arial, sans-serif",
            backgroundColor: "#f9f9f9",
            minHeight: "100vh"
        }}>
            <h1 style={{ color: "#4CAF50", marginBottom: "1rem" }}>
                Bem-vindo ao Algafood!
            </h1>
            <p style={{ marginBottom: "2rem", color: "#555" }}>
                Aqui estão as cozinhas cadastradas no sistema:
            </p>

            {loading ? (
                <p>Carregando cozinhas...</p>
            ) : (
                <ul style={{ listStyle: "none", padding: 0 }}>
                    {cozinhas.map(c => (
                        <li key={c.id} style={{
                            background: "#fff",
                            marginBottom: "0.5rem",
                            padding: "0.75rem 1rem",
                            borderRadius: "6px",
                            boxShadow: "0 1px 3px rgba(0,0,0,0.1)"
                        }}>
                            🍴 {c.nome}
                        </li>
                    ))}
                </ul>
            )}
        </div>
    );
}

export default Home;
