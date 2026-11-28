import axios from 'axios';

const API_URL = 'https://localhost:8443/private/eval-passenger';

export const createEvaluation = async (evaluationData: {
    stars: number;
    onTime: boolean;
    keptAgreement: boolean;
    wouldDriveAgain: boolean;
    comments: string;
    cargoDestroyed: boolean;
}) => {
    const token = localStorage.getItem('token');
    const headers = token ? { Authorization: `Bearer ${token}` } : {};
    return axios.post(API_URL, evaluationData, { headers });
};

export const getEvaluations = async () => {
    const token = localStorage.getItem('token');
    const headers = token ? { Authorization: `Bearer ${token}` } : {};
    return axios.get(API_URL, { headers }).then(response => response.data);
};
