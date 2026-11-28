import {Link} from "react-router-dom";
import {Offer} from "../types/OfferTypes.tsx";
import React from "react";
import {requestOffer} from "../services/messageService.tsx";

interface ListOfferPublicProps {
    offers: Offer[];
    error?: string | null;
}

const ListOfferPublic: React.FC<ListOfferPublicProps> = ({ offers }) => {

    const handleRequestClick = (offer: Offer) => {
        const token = localStorage.getItem("token");
        if (!token) {
            window.location.href = "/login";
            return;
        }

        requestOffer(offer.user.email, offer.ID)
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
            <ul style={{listStyleType: 'none', padding: 0}}>
                {offers.map((offer) => (
                    <li key={offer.ID}
                        style={{marginBottom: '20px', border: '1px solid #ccc', padding: '10px', borderRadius: '5px'}}>
                        <div style={{display: 'flex', flexDirection: 'column'}}>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Angebot-ID:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.ID}</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Benutzer:</strong>
                                <span style={{marginLeft: '10px'}}>
                                    <Link to={`/publicprofile/${offer.user.email}`} style={{color: 'inherit', textDecoration: 'none'}}>
                                        {offer.user.firstName} {offer.user.lastName} ({offer.user.email})
                                    </Link>
                                </span>
                            </div>

                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Startdatum:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.startDate}</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Enddatum:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.endDate}</span>
                            </div>

                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Verhandelbar:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.negotiable ? "Ja" : "Nein"}</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Preis pro Person:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.pricePeople} €</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Preis pro Frachtvolumen:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.priceCargoPerVolume} €/m³</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Verbleibende Kapazität
                                    (Gewicht):</strong>
                                <span style={{marginLeft: '10px'}}>{offer.remainingCapacityWeight} kg</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Verbleibende Kapazität
                                    (Personen):</strong>
                                <span style={{marginLeft: '10px'}}>{offer.remainingCapacityPeople}</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Verbleibendes Volumen:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.remainingVolume} m³</span>
                            </div>
                            <h4 style={{marginTop: '10px'}}>Fahrzeuginformation:</h4>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Marke:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.assignedVehicle.brand}</span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Modell:</strong>
                                <span style={{marginLeft: '10px'}}>{offer.assignedVehicle.model}</span>
                            </div>
                            <h4 style={{marginTop: '10px'}}>Standorte:</h4>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Startort:</strong>
                                <span style={{marginLeft: '10px'}}>
                                {offer.startLocation.adress}, {offer.startLocation.country}
                            </span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Zielort:</strong>
                                <span style={{marginLeft: '10px'}}>
                                {offer.endLocation.adress}, {offer.endLocation.country}
                            </span>
                            </div>
                            <div style={{display: 'flex', marginBottom: '5px'}}>
                                <strong style={{width: '300px', textAlign: 'left'}}>Zwischenstopps:</strong>
                                <span style={{marginLeft: '10px'}}>
                                {offer.locationInbetween.length > 0 ? (
                                    offer.locationInbetween.map((location, index) => (
                                        <span key={index}>
                                            {location.adress}, {location.country}
                                            {index < offer.locationInbetween.length - 1 && <br/>}
                                        </span>
                                    ))
                                ) : (
                                    "Keine Zwischenstopps"
                                )}
                            </span>
                            </div>
                        </div>
                        <div style={{ display: "flex", justifyContent: "center", marginTop: "10px" }}>
                            <button className="btn btn-primary" onClick={() => handleRequestClick(offer)}>
                                Anfragen
                            </button>
                        </div>
                    </li>
                ))}
            </ul>
        </div>
    );
};

export default ListOfferPublic;
