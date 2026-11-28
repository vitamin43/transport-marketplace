import React, { createContext, useState, useEffect } from "react";
import {jwtDecode} from "jwt-decode";
import userService from "../services/userService";

interface AuthContextType {
    isAuthenticated: boolean;
    login: (token: string) => Promise<void>;
    logout: () => void;
}

export const AuthContext = createContext<AuthContextType>({
    isAuthenticated: false,
    login: async () => {},
    logout: () => {},
});

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
    const [isAuthenticated, setIsAuthenticated] = useState<boolean>(false);

    useEffect(() => {
        const token = localStorage.getItem("token");
        if (token) {
            try {
                const decodedToken: any = jwtDecode(token);
                const currentTime = Math.floor(Date.now() / 1000);
                if (decodedToken.exp > currentTime) {
                    setIsAuthenticated(true);
                } else {
                    localStorage.removeItem("token");
                    localStorage.removeItem("email");
                    setIsAuthenticated(false);
                }
            } catch (error) {
                console.error("Fehler beim JWT-Decode:", error);
                setIsAuthenticated(false);
            }
        }
    }, []);

    const login = async (token: string) => {
        localStorage.setItem("token", token);
        try {
            const response = await userService.getUserEmail(token);
            const email = response.data;
            localStorage.setItem("email", email);
        } catch (error) {
            console.error("Fehler beim Abrufen der E-Mail:", error);
        }
        setIsAuthenticated(true);
    };

    const logout = () => {
        localStorage.removeItem("token");
        localStorage.removeItem("email");
        setIsAuthenticated(false);
    };

    return (
        <AuthContext.Provider value={{ isAuthenticated, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
};
