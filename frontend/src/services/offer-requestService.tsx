import axios from "axios";
import {Offer} from "../types/OfferTypes.tsx";

const PUBLIC_OFFER_URL = "https://localhost:8443/public/Offer";
const PUBLIC_REQUEST_URL = "https://localhost:8443/public/Request";

const PRIVATE_OFFER_URL = "https://localhost:8443/private/Offer";
const PRIVATE_REQUEST_URL = "https://localhost:8443/private/Request";

/**
 * Ruft alle verfügbaren Angebote ab.
 * @returns Axios-Promise mit der Liste aller Angebote.
 */
const getAllOffers = () => {
    return axios.get(PUBLIC_OFFER_URL);
};

//only those not started

/**
 * Ruft eigene Angebote mithilfe des JWTs ab.
 * @returns Axios-Promise mit den Angeboten.
 */
const getMyOffers = () => {
    const token = localStorage.getItem("token");
    if (!token) {
        throw new Error("Kein Auth-Token gefunden.");
    }
    return axios.get(`${PRIVATE_OFFER_URL}/e`, {
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
        },
    });
};



/**
 * Ruft Angebote für einen bestimmten Benutzer anhand seiner E-Mail ab.
 * @param email - Die E-Mail-Adresse des Nutzers.
 * @returns Axios-Promise mit den Angeboten des Nutzers.
 */
const getOffersByEmail = (email: string) => {
    return axios.get(`${PUBLIC_OFFER_URL}/e`, {
        params: { email },
    });
};

/**
 * Ruft Angebote, in denen man akzeptiert wurde mithilfe des JWTs ab.
 * @returns Axios-Promise mit den Angeboten.
 */
const getMyAcceptedOffers = () => {
    const token = localStorage.getItem("token");
    if (!token) {
        throw new Error("Kein Auth-Token gefunden.");
    }
    return axios.get(`${PRIVATE_OFFER_URL}/taken`, {
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
        },
    });
};

/**
 * Ruft alle verfügbaren Request ab.
 * @returns Axios-Promise mit der Liste aller Requests.
 */
const getAllRequests = () => {
    return axios.get(PUBLIC_REQUEST_URL);
};

//only those not started


/**
 * Ruft eigene Requests mithilfe des JWTs ab.
 * @returns Axios-Promise mit den Requests.
 */
const getMyRequests = () => {
    const token = localStorage.getItem("token");
    if (!token) {
        throw new Error("Kein Auth-Token gefunden.");
    }
    return axios.get(`${PRIVATE_REQUEST_URL}/e`, {
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
        },
    });
};

/**
 * Ruft Request für einen bestimmten Benutzer anhand seiner E-Mail ab.
 * @param email - Die E-Mail-Adresse des Nutzers.
 * @returns Axios-Promise mit den Requests des Nutzers.
 */
const getRequestsByEmail = (email: string) => {
    return axios.get(`${PUBLIC_REQUEST_URL}/e`, {
        params: { email },
    });
};


/**
 * Ruft Request anhand einer bestimmten ID ab.
 * @returns Axios-Promise mit den Requests des Nutzers.
 */
const getMyRequestByID = (ID:number) =>{
    const token = localStorage.getItem("token");
    if (!token) {
        throw new Error("Kein Auth-Token gefunden.");
    }
    return axios.get(`${PRIVATE_REQUEST_URL}/${ID}`, {
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
        },
    });
}

/**
 * Holt ein einzelnes Angebot anhand der ID aus dem Backend.
 * @param id - Die ID des Angebots.
 * @returns Ein Axios-Promise mit dem `Offer`-Objekt.
 */
export const getOfferById = (id: number) => {
    return axios.get<Offer>(`${PUBLIC_OFFER_URL}/${id}`);
};

/**
 * Holt eine einzelne Anfrage anhand der ID aus dem Backend.
 * @param id - Die ID der Anfrage.
 * @returns Ein Axios-Promise mit dem `Request`-Objekt.
 */
export const getRequestById = (id: number) => {
    return axios.get<Request>(`${PUBLIC_REQUEST_URL}/${id}`);
};

/**
 * Ruft eigene Requests mithilfe des JWTs ab.
 * @returns Axios-Promise mit den Requests.
 */
const getMyAcceptedRequests = () => {
    const token = localStorage.getItem("token");
    if (!token) {
        throw new Error("Kein Auth-Token gefunden.");
    }
    return axios.get(`${PRIVATE_REQUEST_URL}/accepted`, {
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
        },
    });
};
const getOwnedAllRequestFinished = () =>{
    const token = localStorage.getItem("token");
    if (!token) {
        throw new Error("Kein Auth-Token gefunden.");
    }
    return axios.get(`${PRIVATE_REQUEST_URL}/finished/owned`, {
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
        },
    });
}

const getAcceptedAllRequestFinished = () =>{
    const token = localStorage.getItem("token");
    if (!token) {
        throw new Error("Kein Auth-Token gefunden.");
    }
    return axios.get(`${PRIVATE_REQUEST_URL}/finished/accepted`, {
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
        },
    });
}

const getAcceptedAllOfferFinished = () =>{
    const token = localStorage.getItem("token");
    if (!token) {
        throw new Error("Kein Auth-Token gefunden.");
    }
    return axios.get(`${PRIVATE_OFFER_URL}/finished/taken`, {
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
        },
    });
}

const getOwnedAllOfferFinished = () =>{
    const token = localStorage.getItem("token");
    if (!token) {
        throw new Error("Kein Auth-Token gefunden.");
    }
    return axios.get(`${PRIVATE_OFFER_URL}/finished/owned`, {
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
        },
    });
}
const offerService = {
    getAllOffers,
    getMyOffers,
    getOffersByEmail,
    getMyAcceptedOffers,
    getAllRequests,
    getMyRequests,
    getRequestsByEmail,
    getOfferById,
    getRequestById,
    getMyRequestByID,
    getOwnedAllRequestFinished,
    getAcceptedAllRequestFinished,
    getAcceptedAllOfferFinished,
    getOwnedAllOfferFinished,
    getMyAcceptedRequests
};

export default offerService;
