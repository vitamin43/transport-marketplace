// src/components/CookieConsent.tsx
import React, { useState, useEffect } from "react";

const CookieConsent: React.FC = () => {
    const [visible, setVisible] = useState(false);

    useEffect(() => {
        // Prüfe, ob bereits eine Entscheidung getroffen wurde
        const consent = localStorage.getItem("cookieConsent");
        if (!consent) {
            setVisible(true);
        }
    }, []);

    const handleConsent = (choice: "accepted" | "declined") => {
        localStorage.setItem("cookieConsent", choice);
        setVisible(false);
    };

    if (!visible) return null;

    return (
        <div
            style={{
                position: "fixed",
                bottom: 0,
                left: 0,
                right: 0,
                backgroundColor: "#333",
                color: "white",
                padding: "1rem",
                textAlign: "center",
                zIndex: 1000,
            }}
        >
            <p style={{ margin: "0 0 1rem 0" }}>
                Diese Website verwendet Cookies, um Ihnen ein optimales Nutzererlebnis zu bieten.
            </p>
            <button
                style={{ marginRight: "1rem", padding: "0.5rem 1rem", cursor: "pointer" }}
                onClick={() => handleConsent("accepted")}
            >
                Akzeptieren
            </button>
            <button
                style={{ padding: "0.5rem 1rem", cursor: "pointer" }}
                onClick={() => handleConsent("declined")}
            >
                Ablehnen
            </button>
        </div>
    );
};

export default CookieConsent;