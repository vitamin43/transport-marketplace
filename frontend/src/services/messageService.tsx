// src/services/messageService.ts
import axios from 'axios';

export interface UserMessageDTO {
    email: string;
    firstName: string;
    lastName: string;
}

export type MessageType = "TEXT" | "OFFER_REQUEST" | "REQUEST_OFFER" | "ACCEPTED" | "DECLINED";

export interface MessageDTO {
    id: number;
    sender: UserMessageDTO;
    recipient: UserMessageDTO;
    content: string;
    timestamp: string;
    read: boolean;
    messageType: MessageType;
}

const MESSAGES_URL = "https://localhost:8443/private/messages";

/**
 * Sendet eine Nachricht vom aktuellen (authentifizierten) Nutzer an einen Empfänger.
 * @param recipientEmail - Empfänger E-Mail
 * @param content - Nachrichtentext
 * @returns Axios-Promise mit der gesendeten Nachricht (MessageDTO)
 */
export const sendMessage = (recipientEmail: string, content: string) => {
    return axios.post(`${MESSAGES_URL}/send`, null, {
        params: { recipientEmail, content },
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${localStorage.getItem("token")}`,
        },
    });
};

/**
 * Sendet eine Anfrage für ein Angebot.
 * @param recipientEmail - E-Mail des Angebots-Erstellers
 * @param offerId - ID des Angebots
 * @returns Axios-Promise mit der gesendeten Nachricht (MessageDTO)
 */
export const requestOffer = (recipientEmail: string, offerId: number) => {
    return axios.post(`${MESSAGES_URL}/request-offer`, null, {
        params: { recipientEmail, offerId },
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${localStorage.getItem("token")}`,
        },
    });
};

/**
 * Sendet eine Anfrage für eine Transportanfrage mit Preisvorschlag.
 * @param recipientEmail - E-Mail des Anfragenerstellers
 * @param requestId - ID der Anfrage
 * @param bill - Preisangebot für den Transport
 * @returns Axios-Promise mit der gesendeten Nachricht (MessageDTO)
 */
export const requestTransport = (recipientEmail: string, requestId: number, bill: number) => {
    return axios.post(`${MESSAGES_URL}/request-transport`, bill, {
        params: { recipientEmail, requestId },
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${localStorage.getItem("token")}`,
        },
    });
};

/**
 * Akzeptiert eine erhaltene Anfrage.
 * @param messageId - ID der Nachricht, die eine Anfrage darstellt
 * @param bill - Der zu zahlende Betrag
 * @returns Axios-Promise mit der Antwortnachricht (MessageDTO)
 */
export const acceptRequest = (messageId: number, bill: number) => {
    return axios.post(`${MESSAGES_URL}/accept-request`, null, {
        params: { messageId, bill },
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${localStorage.getItem("token")}`,
        },
    });
};

/**
 * Lehnt eine erhaltene Anfrage ab.
 * @param messageId - ID der Nachricht, die eine Anfrage darstellt
 * @returns Axios-Promise mit der Ablehnungsnachricht (MessageDTO)
 */
export const declineRequest = (messageId: number) => {
    return axios.post(`${MESSAGES_URL}/decline-request`, null, {
        params: { messageId },
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${localStorage.getItem("token")}`,
        },
    });
};


/**
 * Holt den gesamten Konversationsverlauf zwischen dem authentifizierten Nutzer und einem bestimmten Chatpartner.
 * @param recipientEmail - E-Mail des Chatpartners
 * @returns Axios-Promise mit einer Liste von MessageDTO
 */
export const getConversation = (recipientEmail: string) => {
    return axios.get(`${MESSAGES_URL}/conversation`, {
        params: { recipientEmail },
        headers: {
            Authorization: `Bearer ${localStorage.getItem("token")}`,
        },
    });
};

/**
 * Holt die letzten Nachrichten zu jedem Chatpartner des authentifizierten Nutzers.
 * @returns Axios-Promise mit einer Liste von MessageDTO
 */
export const getLastMessages = () => {
    return axios.get(`${MESSAGES_URL}/lastMessages`, {
        headers: {
            Authorization: `Bearer ${localStorage.getItem("token")}`,
        },
    });
};

const messageService = {
    sendMessage,
    requestOffer,
    requestTransport,
    acceptRequest,
    declineRequest,
    getConversation,
    getLastMessages,
};

export default messageService;
