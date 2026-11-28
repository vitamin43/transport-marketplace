import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { initializeExperience } from '../services/experienceService';


const InitializeExperience: React.FC = () => {
    const [smoker, setSmoker] = useState(false);
    const [languages, setLanguages] = useState('');
    const navigate = useNavigate();

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            await initializeExperience({ smoker, languages });
            navigate('/dashboard');
        } catch (error: any) {
            alert(error.response?.data?.message || 'Fehler beim Speichern der Informationen');
        }
    };

    return (
        <div className="container-fluid mt-4">
            <div className="card shadow-lg">
                <div className="card-header bg-dark text-white text-center">
                    <h2>Wichtige Informationen</h2>
                </div>
                <div className="card-body">
                    <form onSubmit={handleSubmit}>
                        <div className="mb-3">
                            <label className="form-label">Raucher:</label>
                            <input
                                type="checkbox"
                                className="form-check-input ms-2"
                                checked={smoker}
                                onChange={(e) => setSmoker(e.target.checked)}
                            />
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Sprachen:</label>
                            <input
                                type="text"
                                className="form-control"
                                placeholder="Sprachen eingeben"
                                value={languages}
                                onChange={(e) => setLanguages(e.target.value)}
                                required
                            />
                        </div>
                        <button type="submit" className="btn btn-primary">Speichern</button>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default InitializeExperience;
