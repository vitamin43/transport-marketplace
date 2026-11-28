import axios from 'axios';

const AUTH_URL = 'https://localhost:8443/auth';

const login = (email: string, password: string) => {
    return axios.post(`${AUTH_URL}/login`, { email, password });
};

const register = (data: {
    firstName: string;
    lastName: string;
    email: string;
    password: string;
    birthday: string;
    phone_number: string;
}) => {
    return axios.post(`${AUTH_URL}/register`, data);
};
const authService = {
    login,
    register,
};

export default authService;