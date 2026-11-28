import React, { useEffect, useState } from 'react';
import messageService, { MessageDTO } from '../services/messageService';
import { Link } from "react-router-dom";

interface ChatWindowProps {
    partnerEmail: string;
}

const ChatWindow: React.FC<ChatWindowProps> = ({ partnerEmail }) => {
    const [conversation, setConversation] = useState<MessageDTO[]>([]);
    const [messageContent, setMessageContent] = useState("");
    const [error, setError] = useState("");
    const [ownEmail, setOwnEmail] = useState<string>("");
    const [partnerName, setPartnerName] = useState<string>(partnerEmail);
    const [amount, setAmount] = useState<number | null>(null);
    const [selectedMessageId, setSelectedMessageId] = useState<number | null>(null);

    useEffect(() => {
        const storedEmail = localStorage.getItem("email") || "";
        setOwnEmail(storedEmail);
    }, []);

    const fetchConversation = () => {
        messageService.getConversation(partnerEmail)
            .then(response => {
                setConversation(response.data);
                if (response.data.length > 0) {
                    const partner = response.data[0].sender.email === ownEmail ? response.data[0].recipient : response.data[0].sender;
                    setPartnerName(`${partner.firstName} ${partner.lastName}`);
                }
            })
            .catch(err => setError(err.response?.data?.message || err.message));
    };

    useEffect(() => {
        if (ownEmail) {
            fetchConversation();
        }
    }, [partnerEmail, ownEmail]);

    const handleSendMessage = () => {
        if (!messageContent.trim()) return;
        messageService.sendMessage(partnerEmail, messageContent)
            .then(() => {
                setMessageContent("");
                fetchConversation();
            })
            .catch(err => setError(err.response?.data?.message || err.message));
    };

    const handleAcceptClick = (messageId: number) => {
        setSelectedMessageId(messageId); // Speichert die Message-ID, um den Betrag einzugeben
        setAmount(null); // Setzt das Feld zurück
    };

    const handleConfirmAccept = (messageId: number) => {
        if (amount === null || amount <= 0) {
            alert("Bitte einen gültigen Betrag eingeben.");
            return;
        }

        messageService.acceptRequest(messageId, amount)
            .then(() => {
                alert("Anfrage wurde akzeptiert!");
                setSelectedMessageId(null);
                fetchConversation();
            })
            .catch(err => alert("Fehler beim Akzeptieren: " + (err.response?.data?.message || err.message)));
    };

    const handleAcceptRequestOffer = (messageId: number) => {
        const amount = 0.01; // Dummy-Betrag, da er nicht verwendet wird

        messageService.acceptRequest(messageId, amount)
            .then(() => {
                alert("Transportanfrage wurde akzeptiert!");
                fetchConversation();
            })
            .catch(err => alert("Fehler beim Akzeptieren: " + (err.response?.data?.message || err.message)));
    };

    const handleDeclineRequest = (messageId: number) => {

        messageService.declineRequest(messageId)
            .then(() => {
                alert("Anfrage wurde abgelehnt.");
                fetchConversation();
            })
            .catch(err => alert("Fehler beim Ablehnen: " + (err.response?.data?.message || err.message)));
    };

    const formatMessageContent = (content: string, type: "offer" | "request") => {
        return content.split(/(#\d+)/g).map((part, index) => {
            if (part.match(/#\d+/)) {
                const id = part.replace("#", "");
                return (
                    <Link
                        key={index}
                        to={`/${type}/${id}`}
                        className="text-primary"
                        target="_blank"
                        rel="noopener noreferrer"
                    >
                        {part}
                    </Link>
                );
            }
            return part;
        });
    };

    const formatMessageContentForStatus = (content: string) => {
        return content.split(/(#\d+)/g).map((part, index) => {
            if (part.match(/#\d+/)) {
                const id = part.replace("#", "");
                const type = content.includes("Angebot") ? "offer" : "request"; // Bestimmt den Typ anhand des Textes
                return (
                    <Link
                        key={index}
                        to={`/${type}/${id}`}
                        className="text-primary"
                        target="_blank"
                        rel="noopener noreferrer"
                    >
                        {part}
                    </Link>
                );
            }
            return part;
        });
    };

    return (
        <div className="container-fluid">
            <div className="card shadow-lg">
                <div className="card-header bg-dark text-white text-center">
                    <h2>
                        <Link to={`/publicprofile/${partnerEmail}`} style={{ color: 'inherit', textDecoration: 'none' }}>
                            Chat mit {partnerName}
                        </Link>
                    </h2>
                </div>
                <div className="card-body">
                    {error && (
                        <div className="alert alert-danger" role="alert">
                            {error}
                        </div>
                    )}
                    <div className="chat-window" style={{ maxHeight: '400px', overflowY: 'auto', marginBottom: '15px' }}>
                        {conversation.map((msg, index) => (
                            <div
                                key={index}
                                style={{
                                    textAlign: msg.sender.email === ownEmail ? 'right' : 'left',
                                    marginBottom: '10px'
                                }}
                            >
                                {msg.sender.email === ownEmail && (
                                    <span
                                        className={`d-inline-block ${msg.read ? 'text-info' : 'text-muted'}`}
                                        style={{
                                            fontSize: '1em',
                                            marginRight: '5px',
                                            verticalAlign: 'bottom',
                                        }}
                                        >
                                        {msg.read ? '✓✓' : '✓'}
                                    </span>
                                )}
                                <div
                                    className={`d-inline-block p-3 rounded ${msg.sender.email === ownEmail ? 'bg-dark text-white' : 'bg-light'}`}
                                    style={{ position: 'relative' }}
                                >
                                    {msg.messageType === "TEXT" && (
                                        <>{msg.content}</>
                                    )}
                                    {msg.messageType === "OFFER_REQUEST" && (
                                        <div>
                                            <p>{formatMessageContent(msg.content, "offer")}</p>
                                            {localStorage.getItem("email") !== msg.sender.email && (
                                                <>
                                                    {/* Falls diese Nachricht zum Akzeptieren ausgewählt wurde, zeige das Eingabefeld */}
                                                    {selectedMessageId === msg.id ? (
                                                        <div className="mt-2">
                                                            <input
                                                                type="number"
                                                                placeholder="Betrag eingeben"
                                                                className="form-control form-control-sm mb-2"
                                                                value={amount || ""}
                                                                onChange={(e) => setAmount(parseFloat(e.target.value))}
                                                            />
                                                            <button className="btn btn-success btn-sm me-2" onClick={() => handleConfirmAccept(msg.id)}>
                                                                Bestätigen
                                                            </button>
                                                            <button className="btn btn-secondary btn-sm" onClick={() => setSelectedMessageId(null)}>
                                                                Abbrechen
                                                            </button>
                                                        </div>
                                                    ) : (
                                                        <button className="btn btn-success btn-sm me-2" onClick={() => handleAcceptClick(msg.id)}>
                                                            Akzeptieren
                                                        </button>
                                                    )}
                                                    <button className="btn btn-danger btn-sm" onClick={() => handleDeclineRequest(msg.id)}>
                                                        Ablehnen
                                                    </button>
                                                </>
                                            )}
                                        </div>
                                    )}
                                    {msg.messageType === "REQUEST_OFFER" && (
                                        <div>
                                            <p>{formatMessageContent(msg.content, "request")}</p>
                                            {localStorage.getItem("email") !== msg.sender.email && (
                                                <>
                                                    <button className="btn btn-success btn-sm me-2" onClick={() => handleAcceptRequestOffer(msg.id)}>
                                                        Akzeptieren
                                                    </button>
                                                    <button className="btn btn-danger btn-sm" onClick={() => handleDeclineRequest(msg.id)}>
                                                        Ablehnen
                                                    </button>
                                                </>
                                            )}
                                        </div>
                                    )}
                                    {msg.messageType === "ACCEPTED" && (
                                        <p className="text-success" style={{ whiteSpace: "pre-line" }}>
                                            <strong>{formatMessageContentForStatus(msg.content)}</strong>
                                        </p>
                                    )}
                                    {msg.messageType === "DECLINED" && (
                                        <p className="text-danger" style={{ whiteSpace: "pre-line" }}>
                                            <strong>{formatMessageContentForStatus(msg.content)}</strong>
                                        </p>
                                    )}
                                </div>
                                <br />
                                <small>{new Date(msg.timestamp).toLocaleString()}</small>
                            </div>
                        ))}
                    </div>

                    <div className="d-flex">
                        <textarea
                            className="form-control"
                            value={messageContent}
                            onChange={(e) => setMessageContent(e.target.value)}
                            placeholder="Nachricht schreiben..."
                            rows={3}
                        />
                        <button
                            className="btn btn-dark ms-3"
                            onClick={handleSendMessage}
                            style={{ alignSelf: 'flex-end' }}
                        >
                            Senden
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default ChatWindow;