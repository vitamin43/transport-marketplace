import React, { useState, useContext } from "react";
import authService from "../services/authService.tsx";
import { useNavigate } from "react-router-dom";
import { AuthContext } from "../context/AuthContext";
import PasswordInput from "../components/PasswordInput";
import PasswordRequirements from "../components/PasswordRequirements";
import MarketingConsent from "../components/MarketingConsent";

const Register: React.FC = () => {
    const [firstName, setFirstName] = useState("");
    const [lastName, setLastName] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [confirmEmail, setConfirmEmail] = useState("");
    const [birthday, setBirthday] = useState("");
    const [phoneNumber, setPhoneNumber] = useState("");
    const [acceptMarketing, setAcceptMarketing] = useState(false);
    const navigate = useNavigate();
    const { login } = useContext(AuthContext);
    const [errors, setErrors] = useState<{ [key: string]: string }>({});

    const handleRegister = async (e: React.FormEvent) => {
        e.preventDefault();

        if (email !== confirmEmail) {
            setErrors({ confirmPassword: "Emails stimmen nicht überein." });
            return;
        }

        const userData = {
            firstName,
            lastName,
            email,
            password,
            birthday,
            phone_number: phoneNumber,
            marketingConsent: acceptMarketing,
        };

        try {
            await authService.register(userData);
            const response = await authService.login(userData.email, userData.password);
            login(response.data.token);

            navigate("/experience");
        } catch (error: any) {
            if (error.response?.data?.errors) {
                setErrors(error.response.data.errors); // Speichert alle Fehler ins State
            } else {
                alert("Ein unerwarteter Fehler ist aufgetreten.");
            }
        }
    };

    return (
        <>
            <div className="container-fluid mt-4 d-flex justify-content-center">
                <div className="card shadow-lg" style={{ maxWidth: "800px", width: "95%" }}>
                    <div className="card-header bg-dark text-white text-center">
                        <h2>Registrieren</h2>
                    </div>
                    <div className="card-body">
                        <form onSubmit={handleRegister}>
                            <div className="mb-3">
                                <label className="form-label">Vorname:</label>
                                <input
                                    type="text"
                                    className="form-control"
                                    value={firstName}
                                    onChange={(e) => setFirstName(e.target.value)}
                                    required
                                />
                                {errors.firstName && <p className="text-danger small">{errors.firstName}</p>}
                            </div>

                            <div className="mb-3">
                                <label className="form-label">Nachname:</label>
                                <input
                                    type="text"
                                    className="form-control"
                                    value={lastName}
                                    onChange={(e) => setLastName(e.target.value)}
                                    required
                                />
                                {errors.lastName && <p className="text-danger small">{errors.lastName}</p>}
                            </div>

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
                                <label className="form-label">Email wiederholen:</label>
                                <input
                                    type="email"
                                    className="form-control"
                                    value={confirmEmail}
                                    onChange={(e) => setConfirmEmail(e.target.value)}
                                    required
                                />
                                {errors.confirmPassword && <p className="text-danger small">{errors.confirmPassword}</p>}
                            </div>
                            <div className="mb-3">
                                <label className="form-label">Passwort:</label>
                                <PasswordInput password={password} setPassword={setPassword} />
                                <PasswordRequirements password={password} />
                            </div>
                            <div className="mb-3">
                                <label className="form-label">Geburtsdatum:</label>
                                <input
                                    type="date"
                                    className="form-control"
                                    value={birthday}
                                    onChange={(e) => setBirthday(e.target.value)}
                                    required
                                />
                                {errors.birthday && <p className="text-danger small">{errors.birthday}</p>}
                            </div>

                            <div className="mb-3">
                                <label className="form-label">Telefonnummer:</label>
                                <input
                                    type="tel"
                                    className="form-control"
                                    value={phoneNumber}
                                    onChange={(e) => setPhoneNumber(e.target.value)}
                                    required
                                />
                                {errors.phone_number && <p className="text-danger small">{errors.phone_number}</p>}
                            </div>

                            <MarketingConsent acceptMarketing={acceptMarketing} setAcceptMarketing={setAcceptMarketing} />
                            <p className="text-muted text-center" style={{ fontSize: "14px" }}>
                                Mit der Registrierung akzeptiere ich die <a href="/terms-and-conditions" target="_blank" rel="noopener noreferrer">AGB</a> von cargonaut. Informationen zur Verarbeitung meiner Daten sind in der <a href="/privacy-policy" target="_blank" rel="noopener noreferrer">Datenschutzerklärung</a> beschrieben.
                            </p>
                            <button type="submit" className="btn btn-primary w-100">Registrieren</button>
                        </form>
                    </div>
                </div>
            </div>
        </>
    );
};

export default Register;
