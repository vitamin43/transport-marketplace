package com.kmp.cargonaut.Message;

public enum MessageType {
    TEXT,              // Standardnachricht
    OFFER_REQUEST,     // Anfrage für ein Angebot
    REQUEST_OFFER,     // Angebot für eine Anfrage
    ACCEPTED,          // Angebot/Anfrage wurde akzeptiert
    DECLINED           // Angebot/Anfrage wurde abgelehnt
}
