import React, { useEffect, useState } from "react";
import { getExperience, updateExperience, ExperienceDTO } from '../services/experienceService';
import "bootstrap/dist/css/bootstrap.min.css";

const ExperienceComponent: React.FC<{ email: string }> = () => {
    const [experience, setExperience] = useState<ExperienceDTO | null>(null);
    const [error, setError] = useState<string | null>(null);
    const [editingExperience, setEditingExperience] = useState<ExperienceDTO | null>(null);

    useEffect(() => {
        fetchExperience();
    }, []);

    const fetchExperience = async () => {
        try {
            const response = await getExperience();
            setExperience(response.data);
        } catch (error) {
            setError('Fehler beim Einholen der Erfahrung.');
            console.error(error);
        }
    };

    const handleUpdate = async () => {
        if (!editingExperience) return;

        try {
            const updatedResponse = await updateExperience(editingExperience);
            setExperience(updatedResponse.data);
            setEditingExperience(null);
        } catch (error) {
            setError('Fehler beim Aktualisieren der Erfahrung.');
            console.error(error);
        }
    };

    const handleEditChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        if (!editingExperience) return;

        const target = e.target as HTMLInputElement;
        const { name, value, type } = target;

        const fieldValue = type === "checkbox" ? target.checked : value;

        setEditingExperience({ ...editingExperience, [name]: fieldValue });
    };


    if (!experience) {
        return <div></div>;
    }

    return (
        <div className="container-fluid mt-4">
            <div className="card shadow-lg">
                <div className="card-header bg-dark text-white text-center">
                    <h2>Statistiken & Interessantes</h2>
                </div>
                <div className="card-body">
                    {error && <p style={{ color: "red" }}>{error}</p>}
                    {editingExperience ? (
                        <form onSubmit={(e) => {
                            e.preventDefault();
                            handleUpdate();
                        }}>
                            <div className="mb-3">
                                <label className="form-label">Fahrgäste hinzufügen (Aktuell {experience.numberOfPassengers}):</label>
                                <input
                                    type="number"
                                    name="numberOfPassengers"
                                    className="form-control"
                                    placeholder="0"
                                    onChange={handleEditChange}
                                />
                            </div>
                            <div className="mb-3">
                                <label className="form-label">Transportiertes Gewicht hinzufügen (Aktuell {experience.totalWeight}):</label>
                                <input
                                    type="number"
                                    name="totalWeight"
                                    className="form-control"
                                    placeholder="0"
                                    onChange={handleEditChange}
                                />
                            </div>
                            <div className="mb-3">
                                <label className="form-label">Gefahrene Entfernung hinzufügen (Aktuell {experience.distance}):</label>
                                <input
                                    type="number"
                                    name="distance"
                                    className="form-control"
                                    placeholder="0"
                                    onChange={handleEditChange}
                                />
                            </div>
                            <div className="mb-3">
                                <label className="form-label">Sprachen:</label>
                                <input
                                    type="text"
                                    name="languages"
                                    className="form-control"
                                    value={editingExperience.languages}
                                    onChange={handleEditChange}
                                />
                            </div>
                            <div className="mb-3">
                                <label className="form-label">Raucher:</label>
                                <input
                                    type="checkbox"
                                    className="form-check-input ms-2"
                                    name="smoker"
                                    checked={editingExperience.smoker}
                                    onChange={handleEditChange}
                                />
                            </div>
                            <div className="mb-3">
                                <label className="form-label">Weiteres:</label>
                                <textarea
                                    name="other"
                                    className="form-control"
                                    value={editingExperience.other}
                                    onChange={handleEditChange}
                                    style={{ width: "100%", height: "100px" }}
                                />
                            </div>
                            <button type="submit" className="btn btn-primary me-2">Speichern</button>
                            <button type="button" className="btn btn-secondary" onClick={() => setEditingExperience(null)}>Abbrechen</button>
                        </form>
                    ) : (
                        <div style={{marginLeft: '20px'}}>
                            <div style={{display: 'flex', flexDirection: 'column'}}>
                                <div style={{display: 'flex', marginBottom: '5px'}}>
                                    <strong style={{width: '220px'}}>Fahrgäste:</strong>
                                    <span style={{marginLeft: '10px'}}>{experience.numberOfPassengers}</span>
                                </div>
                                <div style={{display: 'flex', marginBottom: '5px'}}>
                                    <strong style={{width: '220px'}}>Transportiertes Gewicht (kg):</strong>
                                    <span style={{marginLeft: '10px'}}>{experience.totalWeight}</span>
                                </div>
                                <div style={{display: 'flex', marginBottom: '5px'}}>
                                    <strong style={{width: '220px'}}>Gefahrene Entfernung (km):</strong>
                                    <span style={{marginLeft: '10px'}}>{experience.distance}</span>
                                </div>
                                <div style={{display: 'flex', marginBottom: '5px'}}>
                                    <strong style={{width: '220px'}}>Sprachen:</strong>
                                    <span style={{marginLeft: '10px'}}>{experience.languages}</span>
                                </div>
                                <div style={{display: 'flex', marginBottom: '5px'}}>
                                    <strong style={{width: '220px'}}>Raucher:</strong>
                                    <span style={{marginLeft: '10px'}}>{experience.smoker ? 'Ja' : 'Nein'}</span>
                                </div>
                                <div style={{display: 'flex', marginBottom: '5px'}}>
                                    <strong style={{width: '220px'}}>Weiteres:</strong>
                                    <span style={{marginLeft: '10px'}}>{experience.other}</span>
                                </div>
                            </div>
                            <button className="btn btn-primary mt-2"
                                    onClick={() => setEditingExperience(experience)}>Bearbeiten
                            </button>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
};

export default ExperienceComponent;
