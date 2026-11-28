import axios from 'axios';

const PUBLIC_USER_URL = 'https://localhost:8443/public/user';
const PUBLIC_PICTURE_URL = 'https://localhost:8443/public/user/getPI';
const PUBLIC_PASSENGER_EVALUATIONS_URL = 'https://localhost:8443/public/eval-passenger';
const PUBLIC_DRIVER_EVALUATIONS_URL = 'https://localhost:8443/public/eval-driver';
const PUBLIC_EXPERIENCE_URL = 'https://localhost:8443/public/experience';
const PUBLIC_OFFER_URL = 'https://localhost:8443/public/Offer/e';
const PUBLIC_REQUEST_URL = 'https://localhost:8443/public/Request/e';

/**
 * Ruft öffentliche Benutzerdaten anhand der E-Mail ab.
 * @param email - Die E-Mail-Adresse des Nutzers.
 * @returns Axios-Promise mit den Benutzerdaten.
 */
const getUserPublic = (email: string) => {
    return axios.get(PUBLIC_USER_URL, {
        params: { email },
    });
};

/**
 * Ruft das öffentliche Profilbild eines Nutzers ab.
 * @param email - Die E-Mail-Adresse des Nutzers.
 * @returns Axios-Promise mit dem Bild (als Blob).
 */
const getPicturePublic = (email: string) => {
    return axios.get(PUBLIC_PICTURE_URL, {
        params: { email },
        responseType: 'blob',
    });
};

/**
 * Ruft die öffentlichen Passenger Evaluationsdaten eines Nutzers ab.
 * @param email - Die E-Mail-Adresse des Nutzers.
 * @returns Axios-Promise mit den Passenger Evaluationsdaten.
 */
const getPassengerEvaluationsPublic = (email: string) => {
    return axios.get(PUBLIC_PASSENGER_EVALUATIONS_URL, {
        params: { email },
    });
};

/**
 * Ruft die öffentlichen Driver Evaluationsdaten eines Nutzers ab.
 * @param email - Die E-Mail-Adresse des Nutzers.
 * @returns Axios-Promise mit den Driver Evaluationsdaten.
 */
const getDriverEvaluationsPublic = (email: string) => {
    return axios.get(PUBLIC_DRIVER_EVALUATIONS_URL, {
        params: { email },
    });
};

/**
 * Ruft die öffentlichen Experiencedaten eines Nutzers ab.
 * @param email - Die E-Mail-Adresse des Nutzers.
 * @returns Axios-Promise mit den Driver Experiencedaten.
 */
const getExperiencePublic = (email: string) => {
    return axios.get(PUBLIC_EXPERIENCE_URL, {
        params: { email },
    })
}

//Hier schauen, ob wir das integrieren wollen
/**
 * Ruft die öffentlichen Requests eines Nutzers ab.
 * @param email - Die E-Mail-Adresse des Nutzers.
 * @returns Axios-Promise mit den Requests.
 */
const getRequestPublic = (email: string) => {
    return axios.get(PUBLIC_REQUEST_URL, {
        params: { email },
    })
}

/**
 * Ruft die öffentlichen Offers eines Nutzers ab.
 * @param email - Die E-Mail-Adresse des Nutzers.
 * @returns Axios-Promise mit den Offers.
 */
const getOfferPublic = (email: string) => {
    return axios.get(PUBLIC_OFFER_URL, {
        params: { email },
    })
}

const publicUserService = {
    getUserPublic,
    getPicturePublic,
    getPassengerEvaluationsPublic,
    getDriverEvaluationsPublic,
    getExperiencePublic,
    getRequestPublic,
    getOfferPublic,
};

export default publicUserService;