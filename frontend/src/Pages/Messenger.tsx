import React, { useState } from 'react';
import ConversationList from '../components/ConversationList';
import ChatWindow from '../components/ChatWindow';
import 'bootstrap/dist/css/bootstrap.min.css';

const Messenger: React.FC = () => {
    const [selectedPartner, setSelectedPartner] = useState<string>("");

    return (
        <>
            <div className="container-fluid mt-4">
                <div className="card shadow-lg">
                    <div className="card-header bg-dark text-white text-center">
                        <h2>Nachrichten</h2>
                    </div>
                    <div className="card-body" style={{ display: 'flex', height: '100%' }}>
                        {/* Konversationsliste */}
                        <div style={{ width: '30%', overflowY: 'auto' }}>
                            <ConversationList onSelectConversation={setSelectedPartner} />
                        </div>

                        {/* Chatfenster */}
                        <div style={{ width: '70%', display: 'flex', flexDirection: 'column' }}>
                            {selectedPartner ? (
                                <ChatWindow partnerEmail={selectedPartner} />
                            ) : (
                                <p className="text-center" style={{ margin: 'auto' }}>Bitte wähle einen Chatpartner aus.</p>
                            )}
                        </div>
                    </div>
                </div>
            </div>
        </>
    );
};

export default Messenger;
