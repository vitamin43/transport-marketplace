import axios from 'axios';

const USER_URL = 'https://localhost:8443/private/user'; // Backend-Basis-URL

/**
 * Benutzerinformationen abrufen
 * @param token - Authentifizierungstoken
 * @returns Axios-Promise mit Benutzerinformationen
 */
const readUserPrivate = (token: string) => {
    return axios.get(`${USER_URL}`, {
        headers: {
            Authorization: `Bearer ${token}`,
        },
    });
};

/**
 * Ruft die E-Mail-Adresse des authentifizierten Nutzers ab.
 * @param token - JWT Token, wird im Header gesendet.
 * @returns Axios-Promise, das die E-Mail-Adresse liefert.
 */
const getUserEmail = (token: string) => {
    return axios.get(`${USER_URL}/email`, {
        headers: {
            Authorization: `Bearer ${token}`,
        },
    });
};

const readUser = (email: string) => {
    return axios.get(`${USER_URL}`, {
        params: {
            email: email,
        },
    });
};

/**
 * Benutzerinformationen aktualisieren
 * @param token - Authentifizierungstoken
 * @param data - Zu aktualisierende Benutzerdaten
 * @returns Axios-Promise für die Aktualisierung
 */
const updateUser = (token: string, data: object) => {
    return axios.put(`${USER_URL}`, data, {
        headers: {
            Authorization: `Bearer ${token}`,
        },
    });
};

/**
 * Profilbild hochladen
 * @param token - Authentifizierungstoken
 * @param file - FormData mit der hochzuladenden Datei
 * @returns Axios-Promise für den Upload
 */
const uploadPicture = (token: string, file: FormData) => {
    return axios.post(`${USER_URL}/uploadPI`, file, {
        headers: {
            Authorization: `Bearer ${token}`,
            'Content-Type': 'multipart/form-data',
        },
    });
};

/**
 * Profilbild abrufen
 * @param token - Authentifizierungstoken
 * @returns Axios-Promise mit Bilddaten
 */
const getPicturePrivate = (token: string) => {
    return axios.get(`${USER_URL}/getPI`, {
        headers: {
            Authorization: `Bearer ${token}`,
        },
        responseType: 'blob',
    });
};

const getPicture = (email: string) => {
    return axios.get(`${USER_URL}/getPI`, {
        params: {
            email: email,
        },
        responseType: 'blob',
    });
};

/**
 * Profilbild löschen
 * @param token - Authentifizierungstoken
 * @returns Axios-Promise für das Löschen
 */
const deletePicture = (token: string) => {
    return axios.delete(`${USER_URL}/deletePi`, {
        headers: {
            Authorization: `Bearer ${token}`,
        },
    });
};

/**
 * Benutzerkonto löschen
 * @param token - Authentifizierungstoken
 * @returns Axios-Promise für das Löschen des Benutzers
 */
const deleteUser = (token: string) => {
    return axios.delete(`${USER_URL}`, {
        headers: {
            Authorization: `Bearer ${token}`,
        },
    });
};

/**
 * Guthaben abrufen
 * @returns Axios-Promise mit Guthaben
 */
const getCredit = async () => {
    const token = localStorage.getItem("token");
    if (!token) {
        throw new Error("Kein Auth-Token gefunden.");
    }

    return axios.get(`${USER_URL}/credit`, {
        headers: {
            Authorization: `Bearer ${token}`,
        }
    }).then(res => res.data);
};

/**
 * Führt ein Guthaben-Top-Up für den aktuellen Benutzer durch.
 * @param amount - Der Betrag, der aufgeladen werden soll.
 * @returns Axios-Promise mit der Server-Antwort.
 */
const topUpCredit = (amount: number) => {
    const token = localStorage.getItem("token");
    if (!token) {
        throw new Error("Kein Auth-Token gefunden.");
    }
    return axios.put(`${USER_URL}/topUp`, amount, {
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
        },
    });
};


const userService = {
    readUserPrivate,
    getUserEmail,
    updateUser,
    uploadPicture,
    getPicturePrivate,
    deletePicture,
    deleteUser,
    readUser,
    getPicture,
    getCredit,
    topUpCredit,
};

export default userService;
