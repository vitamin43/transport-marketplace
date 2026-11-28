import {Link} from "react-router-dom";
import {Request} from "../types/RequestTypes.tsx";
import React from "react";
import {requestTransport} from "../services/messageService.tsx";

interface ListRequestPublicProps {
    requests: Request[];
    error?: string | null;
}

const ListRequestPublic: React.FC<ListRequestPublicProps> = ({requests}) => {

    const handleRequestClick = (request: Request) => {
        const token = localStorage.getItem("token");
        if (!token) {
            window.location.href = "/login";
            return;
        }

        const userPrice = prompt("Bitte geben Sie Ihren Preisvorschlag in Euro ein:");
        if (!userPrice) {
            return; // Nutzer hat abgebrochen
        }

        const bill = parseFloat(userPrice);
        if (isNaN(bill) || bill <= 0) {
            alert("Ungültiger Betrag. Bitte geben Sie eine gültige Zahl ein.");
            return;
        }

        requestTransport(request.user.email, request.ID, bill)
            .then(() => {
                alert("Anfrage erfolgreich gesendet!");
                window.location.href = "/messenger";
            })
            .catch((err) => {
                alert("Fehler beim Senden der Anfrage: " + (err.response?.data?.message || err.message));
            });
    };


    return (
        <div className="container-fluid mt-4">
            <ul style={{ listStyleType: 'none', padding: 0 }}>
                {requests.map((request) => (
                    <li key={request.ID} style={{ marginBottom: '20px', border: '1px solid #ccc', padding: '10px', borderRadius: '5px' }}>
                        <div style={{ display: 'flex', flexDirection: 'column' }}>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Anfrage-ID:</strong>
                                <span style={{ marginLeft: '10px' }}>{request.ID}</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Benutzer:</strong>
                                <span style={{marginLeft: '10px'}}>
                                    <Link to={`/publicprofile/${request.user.email}`} style={{color: 'inherit', textDecoration: 'none'}}>
                                        {request.user.firstName} {request.user.lastName} ({request.user.email})
                                    </Link>
                                </span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Startdatum:</strong>
                                <span style={{marginLeft: '10px'}}>{request.startDate}</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Enddatum:</strong>
                                <span style={{marginLeft: '10px'}}>{request.endDate}</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Verhandelbar:</strong>
                                <span style={{ marginLeft: '10px' }}>{request.negotiable ? "Ja" : "Nein"}</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Preis pro Person:</strong>
                                <span style={{ marginLeft: '10px' }}>{request.pricePeople} €</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Preis pro Frachtvolumen:</strong>
                                <span style={{ marginLeft: '10px' }}>{request.priceCargoPerVolume} €/m³</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Angeforderte Kapazität (Gewicht):</strong>
                                <span style={{ marginLeft: '10px' }}>{request.requestedCapacityWeight} kg</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Angeforderte Kapazität (Personen):</strong>
                                <span style={{ marginLeft: '10px' }}>{request.requestedCapacityPeople}</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Angefordertes Volumen:</strong>
                                <span style={{ marginLeft: '10px' }}>{request.requestedVolume} m³</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Akzeptiert:</strong>
                                <span style={{ marginLeft: '10px' }}>
                                {request.accepted === null ? "Ausstehend" : request.accepted ? "Ja" : "Nein"}
                            </span>
                            </div>
                            <h4 style={{ marginTop: '10px' }}>Standorte:</h4>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Startort:</strong>
                                <span style={{ marginLeft: '10px' }}>{request.startLocation.adress}, {request.startLocation.country}</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Zielort:</strong>
                                <span style={{ marginLeft: '10px' }}>{request.endLocation.adress}, {request.endLocation.country}</span>
                            </div>
                            <div style={{ display: 'flex', marginBottom: '5px' }}>
                                <strong style={{ width: '300px', textAlign: 'left' }}>Zwischenstopps:</strong>
                                <span style={{ marginLeft: '10px' }}>
                                {request.locationInbetween.length > 0 ? (
                                    request.locationInbetween.map((location, index) => (
                                        <span key={index}>
                                            {location.adress}, {location.country}
                                            {index < request.locationInbetween.length - 1 && <br />}
                                        </span>
                                    ))
                                ) : (
                                    "Keine Zwischenstopps"
                                )}
                            </span>
                            </div>
                            <div style={{ display: "flex", justifyContent: "center", marginTop: "10px" }}>
                                <button className="btn btn-primary" onClick={() => handleRequestClick(request)}>
                                    Anfragen
                                </button>
                            </div>
                        </div>
                    </li>
                ))}
            </ul>
        </div>
    );
};

export default ListRequestPublic;
