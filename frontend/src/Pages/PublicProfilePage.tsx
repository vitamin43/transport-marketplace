import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import publicUserService from '../services/publicUserService';
import PublicProfilePicture from '../components/PublicProfilePicture';
import PublicProfileInfo from '../components/PublicProfileInfo';
import ProfileEvaluations from '../components/ProfileEvaluations';
import PublicExperience from '../components/PublicProfileExperience';
import messageService from '../services/messageService';
import OfferList from "../components/ListOffer.tsx";
import {Offer} from "../types/OfferTypes.tsx";
import {Request} from "../types/RequestTypes.tsx";
import offerRequestService from "../services/offer-requestService.tsx";
import RequestList from "../components/ListRequest.tsx";

const PublicProfilePage: React.FC = () => {
    const { email } = useParams<{ email: string }>();
    const navigate = useNavigate();

    if (!email) return <div>Keine E-Mail angegeben.</div>;

    const [userData, setUserData] = useState<any>(null);
    const [passengerEvaluations, setPassengerEvaluations] = useState<any[]>([]);
    const [driverEvaluations, setDriverEvaluations] = useState<any[]>([]);
    const [loading, setLoading] = useState(true);
    const [offers, setOffers] = useState<Offer[]>([]);
    const [requests, setRequests] = useState<Request[]>([]);
    const [error, setError] = useState("");

    // Temporärer Chat-Dialog
    const [showTempChat, setShowTempChat] = useState(false);
    const [tempMessage, setTempMessage] = useState("");
    const [tempChatError, setTempChatError] = useState("");

    useEffect(() => {
        const fetchData = async () => {
            try {
                const userResponse = await publicUserService.getUserPublic(email);
                setUserData(userResponse.data);

                const evalPassengerResponse = await publicUserService.getPassengerEvaluationsPublic(email);
                const evalDriverResponse = await publicUserService.getDriverEvaluationsPublic(email);
                const offerResponse = await offerRequestService.getOffersByEmail(email);
                const requestResponse = await offerRequestService.getRequestsByEmail(email);
                setPassengerEvaluations(evalPassengerResponse.data || []);
                setDriverEvaluations(evalDriverResponse.data || []);
                setOffers(offerResponse.data || []);
                setRequests(requestResponse.data || []);
            } catch (err: any) {
                setError(err.response?.data?.message || err.message);
            } finally {
                setLoading(false);
            }
        };
        fetchData();
    }, [email]);

    const handleSendMessageClick = async () => {
        const token = localStorage.getItem("token");
        if (!token) {
            // Falls der Nutzer nicht eingeloggt ist, zur Login-Seite navigieren
            navigate("/login");
            return;
        }
        // Eigene E-Mail direkt aus dem localStorage abrufen
        const ownEmail = localStorage.getItem("email") || "";
        if (!ownEmail) {
            console.error("Eigene E-Mail fehlt im localStorage.");
            return;
        }
        try {
            // Letzte Nachrichten abrufen
            const response = await messageService.getLastMessages();
            const messages = response.data; // Array von MessageDTO
            // Prüfen, ob bereits ein Chat mit dem angezeigten Nutzer existiert
            const existingChat = messages.find((msg: any) => {
                const partnerEmail = msg.sender.email === ownEmail ? msg.recipient.email : msg.sender.email;
                return partnerEmail === email;
            });
            if (existingChat) {
                // Falls bereits ein Chat existiert, zur Messenger-Seite navigieren
                navigate("/messenger", { state: { partnerEmail: email } });
            } else {
                // Kein existierender Chat – öffne den temporären Chat-Dialog
                setShowTempChat(true);
            }
        } catch (err: any) {
            console.error("Fehler beim Überprüfen der bestehenden Chats:", err);
        }
    };

    const handleTempSendMessage = async () => {
        if (!tempMessage.trim()) return;
        try {
            // Nachricht über den API-Endpunkt senden
            await messageService.sendMessage(email, tempMessage);
            setTempMessage("");
            setShowTempChat(false);
            // Anschließend zur Messenger-Seite navigieren, um den Chat weiterzuführen
            navigate("/messenger", { state: { partnerEmail: email } });
        } catch (err: any) {
            setTempChatError(err.response?.data?.message || err.message);
        }
    };

    if (loading) return <div>Lade öffentliches Profil...</div>;
    if (error) return <div>Error: {error}</div>;
    if (!userData) return <div>Keine Nutzerdaten gefunden.</div>;

    return (
        <>
            <div className="container-fluid mt-4">
                <PublicProfilePicture email={email} />
                <PublicProfileInfo userData={userData} />
                <ProfileEvaluations
                    passengerEvaluations={passengerEvaluations}
                    driverEvaluations={driverEvaluations}
                />
                <PublicExperience email={email} />
                <OfferList offers={offers} />
                <RequestList requests={requests} />
                {/* Button zum Starten eines Chats */}
                <div
                    style={{
                        position: 'fixed',
                        bottom: '20px',
                        right: '20px',
                        zIndex: 1050
                    }}
                >
                    <button
                        onClick={handleSendMessageClick}
                        style={{
                            backgroundColor: '#007bff',
                            color: 'white',
                            border: 'none',
                            borderRadius: '25px',
                            padding: '12px 18px',
                            boxShadow: '0px 4px 6px rgba(0, 0, 0, 0.1)',
                            fontSize: '16px',
                            display: 'flex',
                            alignItems: 'center',
                            gap: '8px',
                            cursor: 'pointer'
                        }}
                    >
                        💬 Nachricht
                    </button>
                </div>


                {/* Temporärer Chat-Dialog */}
                {showTempChat && (
                    <div
                        className="modal show"
                        style={{display: 'block', backgroundColor: 'rgba(0,0,0,0.5)'}}
                    >
                        <div className="modal-dialog">
                            <div className="modal-content">
                                <div className="modal-header">
                                    <h5 className="modal-title">Nachricht an {email} senden</h5>
                                    <button
                                        type="button"
                                        className="btn-close"
                                        onClick={() => setShowTempChat(false)}
                                    ></button>
                                </div>
                                <div className="modal-body">
                                    {tempChatError && <p className="text-danger">{tempChatError}</p>}
                                    <textarea
                                        className="form-control"
                                        rows={3}
                                        value={tempMessage}
                                        onChange={(e) => setTempMessage(e.target.value)}
                                        placeholder="Schreibe deine Nachricht..."
                                    />
                                </div>
                                <div className="modal-footer">
                                    <button
                                        className="btn btn-secondary"
                                        onClick={() => setShowTempChat(false)}
                                    >
                                        Abbrechen
                                    </button>
                                    <button
                                        className="btn btn-primary"
                                        onClick={handleTempSendMessage}
                                    >
                                        Senden
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>
                )}
            </div>
        </>
    );
};

export default PublicProfilePage;
