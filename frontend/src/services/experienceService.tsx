import axios from 'axios';

const API_URL = 'https://localhost:8443/private/experience';

const initializeExperience = async (data: { smoker: boolean; languages: string }) => {
    const token = localStorage.getItem('token');
    return axios.post(`${API_URL}/initialize`, data, {
        headers: { Authorization: `Bearer ${token}` },
    });
};

const updateExperience = async (experienceData: ExperienceDTO) => {
    const token = localStorage.getItem('token');
    return axios.put(`${API_URL}/update`, experienceData, {
        headers: { Authorization: `Bearer ${token}` },
    });
};

const getExperience = async () => {
    const token = localStorage.getItem('token');
    return axios.get(API_URL, {
        headers: { Authorization: `Bearer ${token}` },
    });
};

export interface ExperienceDTO {
    numberOfPassengers: number;
    totalWeight: number;
    distance: number;
    languages: string;
    smoker: boolean;
    other: string;
}

export { initializeExperience, updateExperience, getExperience };
