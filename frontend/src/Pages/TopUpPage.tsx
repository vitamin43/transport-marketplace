import React, { useState } from "react";
import userService from "../services/userService";
import { useNavigate } from "react-router-dom";

const TopUpPage: React.FC = () => {
    const [amount, setAmount] = useState<number>(0);
    const [message, setMessage] = useState<string | null>(null);
    const navigate = useNavigate();

    const handleTopUp = async () => {
        try {
            await userService.topUpCredit(amount);
            setMessage(`Guthaben um ${amount}€ aufgeladen!`);
            setTimeout(() => {
                navigate("/dashboard");
                window.location.reload();
            }, 2000);
        } catch (error) {
            setMessage("Fehler beim Aufladen des Guthabens.");
        }
    };

    return (
        <div className="container-fluid mt-4 d-flex justify-content-center">
            <div className="card shadow-lg" style={{ maxWidth: "600px", width: "95%" }}>
                <div className="card-header bg-dark text-white text-center">
                    <h2>Guthaben aufladen</h2>
                </div>
                <div className="card-body">
                    <form onSubmit={handleTopUp}>
                        <div className="mb-3">
                            <label className="form-label">Betrag (€)</label>
                            <input
                                type="number"
                                className="form-control"
                                value={amount}
                                onChange={(e) => setAmount(Number(e.target.value))}
                                min="1"
                                placeholder="Betrag eingeben"
                            />
                        </div>
                        <button className="btn btn-primary w-100" type="submit">
                            Aufladen
                        </button>
                        {message && (
                            <div className="alert alert-success mt-3 text-center">
                                {message}
                            </div>
                        )}
                    </form>
                </div>
            </div>
        </div>
    );
};

export default TopUpPage;
