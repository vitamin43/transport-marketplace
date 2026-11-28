// src/Pages/PublicExperience.tsx
import React, { useEffect, useState } from "react";
import "bootstrap/dist/css/bootstrap.min.css";
import publicUserService from "../services/publicUserService";
import { ExperienceDTO } from "../services/experienceService";

interface PublicExperienceProps {
    email: string;
}

const PublicExperience: React.FC<PublicExperienceProps> = ({ email }) => {
    const [experience, setExperience] = useState<ExperienceDTO | null>(null);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        fetchExperience();
    }, [email]);

    const fetchExperience = async () => {
        try {
            const response = await publicUserService.getExperiencePublic(email);
            if (Array.isArray(response.data) && response.data.length > 0) {
                setExperience(response.data[0]);
            } else {
                setExperience(response.data);
            }
        } catch (error) {
            setError("Fehler beim Einholen der Erfahrung.");
            console.error(error);
        }
    };

    if (!experience) {
        return <div>Lade Erfahrung...</div>;
    }

    return (
        <div className="container-fluid mt-4">
            <div className="card shadow-lg">
                <div className="card-header bg-dark text-white text-center">
                    <h2>Statistiken & Interessantes</h2>
                </div>
                <div className="card-body">
                    {error && <p style={{ color: "red" }}>{error}</p>}
                    <div style={{ marginLeft: "20px" }}>
                        <div style={{ display: "flex", flexDirection: "column" }}>
                            <div style={{ display: "flex", marginBottom: "5px" }}>
                                <strong style={{ width: "200px" }}>Fahrgäste:</strong>
                                <span style={{ marginLeft: "10px" }}>{experience.numberOfPassengers}</span>
                            </div>
                            <div style={{ display: "flex", marginBottom: "5px" }}>
                                <strong style={{ width: "200px" }}>Transportiertes Gewicht:</strong>
                                <span style={{ marginLeft: "10px" }}>{experience.totalWeight}</span>
                            </div>
                            <div style={{ display: "flex", marginBottom: "5px" }}>
                                <strong style={{ width: "200px" }}>Gefahrene Entfernung:</strong>
                                <span style={{ marginLeft: "10px" }}>{experience.distance}</span>
                            </div>
                            <div style={{ display: "flex", marginBottom: "5px" }}>
                                <strong style={{ width: "200px" }}>Sprachen:</strong>
                                <span style={{ marginLeft: "10px" }}>{experience.languages}</span>
                            </div>
                            <div style={{ display: "flex", marginBottom: "5px" }}>
                                <strong style={{ width: "200px" }}>Raucher:</strong>
                                <span style={{ marginLeft: "10px" }}>{experience.smoker ? "Ja" : "Nein"}</span>
                            </div>
                            <div style={{ display: "flex", marginBottom: "5px" }}>
                                <strong style={{ width: "200px" }}>Weiteres:</strong>
                                <span style={{ marginLeft: "10px" }}>{experience.other}</span>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default PublicExperience;
