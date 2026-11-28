import React, { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import axios from "axios";

type Message = {
    sender: {
        email: string;
        firstName: string;
        lastName: string;
    };
    recipient: {
        email: string;
        firstName: string;
        lastName: string;
    };
    content: string;
    timestamp: string;
    read: boolean;
};

const Conversation: React.FC = () => {
    const { recipientEmail } = useParams<{ recipientEmail: string }>();
    const [messages, setMessages] = useState<Message[]>([]);
    const [error, setError] = useState<string>("");

    useEffect(() => {
        axios
            .get(`https://localhost:8443/private/messages/conversation`, {
                params: { recipientEmail },
            })
            .then((response) => {
                setMessages(response.data);
            })
            .catch((error) => {
                setError("Fehler beim Laden der Konversation.");
                console.error("Error fetching conversation:", error);
            });
    }, [recipientEmail]);

    return (
        <div className="container-fluid mt-4">
            <div className="card shadow-lg">
                <div className="card-header bg-dark text-white text-center">
                    <h2>Konversation mit {messages.length > 0 ? `${messages[0].recipient.firstName} ${messages[0].recipient.lastName}` : "Laden..."}</h2>
                </div>
                <div className="card-body">
                    {error && <p style={{ color: 'red', textAlign: 'center' }}>{error}</p>}
                    <ul className="list-group">
                        {messages.map((message, index) => (
                            <li
                                key={index}
                                className={`list-group-item mb-3 ${message.read ? 'bg-light' : 'bg-info'}`}
                                style={{
                                    borderRadius: '8px',
                                    padding: '1rem',
                                }}
                            >
                                <p>
                                    <strong>Von:</strong> {`${message.sender.firstName} ${message.sender.lastName}`}
                                </p>
                                <p>
                                    <strong>An:</strong> {`${message.recipient.firstName} ${message.recipient.lastName}`}
                                </p>
                                <p><strong>Inhalt:</strong> {message.content}</p>
                                <p><strong>Timestamp:</strong> {new Date(message.timestamp).toLocaleString()}</p>
                            </li>
                        ))}
                    </ul>
                </div>
            </div>
        </div>
    );
};

export default Conversation;