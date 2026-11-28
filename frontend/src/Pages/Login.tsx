// src/Pages/Login.tsx
import React, { useContext, useState } from 'react';
import authService from "../services/authService.tsx";
import { useNavigate } from "react-router-dom";
import { AuthContext } from "../context/AuthContext";
import PasswordInput from "../components/PasswordInput.tsx";

const Login: React.FC = () => {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const navigate = useNavigate();
    const { login } = useContext(AuthContext);

    const handleLogin = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            const response = await authService.login(email, password);
            login(response.data.token);
            navigate("/dashboard");
        } catch (error: any) {
            alert(error.response?.data?.message || "Fehler bei der Anmeldung");
        }
    };

    return (
        <>
            <div className="container-fluid mt-4 d-flex justify-content-center">
                <div className="card shadow-lg" style={{ maxWidth: "600px", width: "95%" }}>
                    <div className="card-header bg-dark text-white text-center">
                        <h2>Anmeldung</h2>
                    </div>
                    <div className="card-body">
                        <form onSubmit={handleLogin}>
                            <div className="mb-3">
                                <label className="form-label">E-Mail:</label>
                                <input
                                    type="email"
                                    className="form-control"
                                    value={email}
                                    onChange={(e) => setEmail(e.target.value)}
                                    required
                                />
                            </div>
                            <div className="mb-3">
                                <label className="form-label">Passwort:</label>
                                <PasswordInput password={password} setPassword={setPassword} />
                            </div>
                            <button type="submit" className="btn btn-primary w-100">Anmelden</button>
                        </form>
                    </div>
                </div>
            </div>
        </>
    );
};

export default Login;
