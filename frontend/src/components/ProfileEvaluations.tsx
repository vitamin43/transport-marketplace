import React from "react";
import { FaStar } from "react-icons/fa";

interface Evaluation {
    ID: number;
    stars: number;
    onTime: boolean;
    keptAgreement: boolean;
    wouldDriveAgain: boolean;
    comments: string;
    cargoDestroyed?: boolean;
}

interface ProfileEvaluationsProps {
    passengerEvaluations: Evaluation[];
    driverEvaluations: Evaluation[];
}

const ProfileEvaluations: React.FC<ProfileEvaluationsProps> = ({ passengerEvaluations, driverEvaluations }) => {
    const renderStars = (starCount: number) => {
        return (
            <div>
                {[1, 2, 3, 4, 5].map((star) => (
                    <FaStar
                        key={star}
                        size={20} // etwas kleinere Sterne
                        style={{ marginRight: "5px" }}
                        color={star <= starCount ? "#ffc107" : "#e4e5e9"} // Gelb für bewertete Sterne
                    />
                ))}
            </div>
        );
    };

    return (
        <div className="container-fluid mt-4">
            <div className="card shadow-lg mt-4">
                <div className="card-header bg-dark text-white text-center">
                    <h3>Bewertungen als Fahrer</h3>
                </div>
                <ul className="list-group list-group-flush text-center">
                    {passengerEvaluations.map((evaluation) => (
                        <li key={evaluation.ID} className="list-group-item d-flex justify-content-between">
                            <span style={{ flex: "1 1 9%" }}>
                                <strong>Sterne:</strong> {renderStars(evaluation.stars)}
                            </span>
                            <span style={{ flex: "1 1 11%", textAlign: "left" }}>
                                <strong>Pünktlich:</strong> <span style={{ marginLeft: '5px' }}>{evaluation.onTime ? "Ja" : "Nein"}</span>
                            </span>
                            <span style={{ flex: "1 1 18%", textAlign: "left" }}>
                                <strong>Vereinbarung eingehalten:</strong> <span style={{ marginLeft: '5px' }}>{evaluation.keptAgreement ? "Ja" : "Nein"}</span>
                            </span>
                            <span style={{ flex: "1 1 18%", textAlign: "left" }}>
                                <strong>Würde wieder mitfahren:</strong> <span style={{ marginLeft: '5px' }}>{evaluation.wouldDriveAgain ? "Ja" : "Nein"}</span>
                            </span>
                            <span style={{ flex: "1 1 14%", textAlign: "left" }}>
                                <strong>Ladung beschädigt:</strong> <span style={{ marginLeft: '5px' }}>{evaluation.cargoDestroyed ? "Ja" : "Nein"}</span>
                            </span>
                            <span style={{ flex: "1 1 30%", textAlign: "left" }}>
                                <strong>Kommentar:</strong> <span style={{ marginLeft: '5px' }}>{evaluation.comments || "Kein Kommentar"}</span>
                            </span>
                        </li>
                    ))}
                </ul>
            </div>

            <div className="card shadow-lg mt-4">
                <div className="card-header bg-dark text-white text-center">
                    <h3>Bewertungen als Passagier</h3>
                </div>
                <ul className="list-group list-group-flush text-center">
                    {driverEvaluations.map((evaluation) => (
                        <li key={evaluation.ID} className="list-group-item d-flex justify-content-between">
                            <span style={{ flex: "1 1 9%" }}>
                                <strong>Sterne:</strong> {renderStars(evaluation.stars)}
                            </span>
                            <span style={{ flex: "1 1 11%", textAlign: "left" }}>
                                <strong>Pünktlich:</strong> <span style={{ marginLeft: '5px' }}>{evaluation.onTime ? "Ja" : "Nein"}</span>
                            </span>
                            <span style={{ flex: "1 1 18%", textAlign: "left" }}>
                                <strong>Vereinbarung eingehalten:</strong> <span style={{ marginLeft: '5px' }}>{evaluation.keptAgreement ? "Ja" : "Nein"}</span>
                            </span>
                            <span style={{ flex: "1 1 18%", textAlign: "left" }}>
                                <strong>Würde wieder mitfahren:</strong> <span style={{ marginLeft: '5px' }}>{evaluation.wouldDriveAgain ? "Ja" : "Nein"}</span>
                            </span>
                            <span style={{ flex: "1 1 44%", textAlign: "left" }}>
                                <strong>Kommentar:</strong> <span style={{ marginLeft: '5px' }}>{evaluation.comments || "Kein Kommentar"}</span>
                            </span>
                        </li>
                    ))}
                </ul>
            </div>
        </div>
    );
};

export default ProfileEvaluations;
