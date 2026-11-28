import React, { useEffect, useState } from 'react';
import messageService, { MessageDTO } from '../services/messageService';

interface ConversationListProps {
    onSelectConversation: (email: string) => void;
}

const ConversationList: React.FC<ConversationListProps> = ({ onSelectConversation }) => {
    const [lastMessages, setLastMessages] = useState<MessageDTO[]>([]);
    const [error, setError] = useState("");
    const [ownEmail, setOwnEmail] = useState<string>("");

    useEffect(() => {
        const storedEmail = localStorage.getItem("email") || "";
        setOwnEmail(storedEmail);

        // Letzte Nachrichten laden
        messageService.getLastMessages()
            .then(response => setLastMessages(response.data))
            .catch(err => setError(err.response?.data?.message || err.message));
    }, []);

    return (
        <div className="card shadow-lg mb-4">
            <div className="card-header bg-dark text-white text-center">
                <h3>Konversationen</h3>
            </div>
            {error && <p style={{ color: 'red', textAlign: 'center' }}>{error}</p>}
            <ul
                style={{
                    listStyle: 'none',
                    padding: '5px',
                    maxHeight: '400px',
                    overflowY: 'auto',
                    marginBottom: '0',
                }}
            >
                {lastMessages.map((msg, index) => {
                    const partner = ownEmail
                        ? (msg.sender.email === ownEmail ? msg.recipient : msg.sender)
                        : { firstName: "Unbekannt", lastName: "", email: "Unbekannt" };
                    const partnerName = `${partner.firstName} ${partner.lastName}`;
                    const isUnread = ownEmail && !msg.read && msg.recipient.email === ownEmail;
                    return (
                        <li
                            key={index}
                            onClick={() => onSelectConversation(partner.email)}
                            className="list-group-item d-flex justify-content-between align-items-center"
                            style={{
                                cursor: 'pointer',
                                overflow: 'hidden',
                                position: 'relative',
                            }}
                        >
                            <div style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                                <strong>{partnerName}</strong>
                                <p
                                    style={{
                                        margin: 0,
                                        fontSize: '0.9em',
                                        overflow: 'hidden',
                                        textOverflow: 'ellipsis',
                                        whiteSpace: 'nowrap',
                                        color: isUnread ? 'cornflowerblue' : 'inherit',
                                    }}
                                >
                                    {msg.content}
                                </p>
                            </div>
                            <small style={{ overflow: 'hidden', textOverflow: 'ellipsis' }}>
                                {new Date(msg.timestamp).toLocaleString()}
                            </small>
                        </li>
                    );
                })}
            </ul>
        </div>
    );
};

export default ConversationList;
