import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { createEvaluation } from '../services/evalDriverService';
import { FaStar } from 'react-icons/fa';
import { EvalDriver } from '../types/Eval Types';


interface EvalListProps {
    returnsignel: (evalid:number) => void;
    error?: string | null;
}

const EvaluateDriver: React.FC<EvalListProps> = ({returnsignel}) => {
    const [stars, setStars] = useState(1);
    const [hover, setHover] = useState(0);
    const [onTime, setOnTime] = useState(false);
    const [keptAgreement, setKeptAgreement] = useState(false);
    const [wouldDriveAgain, setWouldDriveAgain] = useState(false);
    const [comments, setComments] = useState('');
    const [evalDriver, setEvalDriver] = useState<EvalDriver>()

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            const response = await createEvaluation({ stars, onTime, keptAgreement, wouldDriveAgain, comments });
            setEvalDriver(response.data)
        } catch (error: any) {
            alert(error.response?.data?.message || 'Fehler beim Speichern der Bewertung');
        }
    };

    useEffect(() => {
        if (evalDriver) {  // Logs whenever evalDriver changes
          returnsignel(evalDriver.ID);  // Use the updated evalDriver
        }
      }, [evalDriver]);



    return (
        <div className="d-flex align-items-center justify-content-center vh-100">
            <div className="card shadow-lg" style={{ maxWidth: "600px", width: "95%" }}>
                <div className="card-header bg-dark text-white text-center">
                    <h2>Bewerte den Passagier</h2>
                </div>
                <div className="card-body">
                    <form onSubmit={handleSubmit}>
                        <div className="mb-3">
                            <label className="form-label">Bewertung:</label>
                            <div>
                                {[1, 2, 3, 4, 5].map((star) => (
                                    <FaStar
                                        key={star}
                                        size={30}
                                        style={{cursor: "pointer", marginRight: "5px"}}
                                        color={star <= (hover || stars) ? "#ffc107" : "#e4e5e9"}
                                        onClick={() => setStars(star)}
                                        onMouseEnter={() => setHover(star)}
                                        onMouseLeave={() => setHover(0)}
                                    />
                                ))}
                            </div>
                        </div>
                        <div className="form-check mb-3">
                            <input
                                type="checkbox"
                                className="form-check-input"
                                id="onTime"
                                checked={onTime}
                                onChange={(e) => setOnTime(e.target.checked)}
                            />
                            <label className="form-check-label" htmlFor="onTime">Pünktlich</label>
                        </div>

                        <div className="form-check mb-3">
                            <input
                                type="checkbox"
                                className="form-check-input"
                                id="keptAgreement"
                                checked={keptAgreement}
                                onChange={(e) => setKeptAgreement(e.target.checked)}
                            />
                            <label className="form-check-label" htmlFor="keptAgreement">Vereinbarung eingehalten</label>
                        </div>

                        <div className="form-check mb-3">
                            <input
                                type="checkbox"
                                className="form-check-input"
                                id="wouldDriveAgain"
                                checked={wouldDriveAgain}
                                onChange={(e) => setWouldDriveAgain(e.target.checked)}
                            />
                            <label className="form-check-label" htmlFor="wouldDriveAgain">Würde wieder fahren</label>
                        </div>
                        <div className="mb-3">
                            <label className="form-label">Kommentar:</label>
                            <textarea
                                className="form-control"
                                value={comments}
                                onChange={(e) => setComments(e.target.value)}
                                rows={3}
                            />
                        </div>
                        <button type="submit" className="btn btn-primary w-100">Bewerten</button>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default EvaluateDriver;
