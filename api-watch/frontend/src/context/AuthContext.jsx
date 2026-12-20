
import { createContext, useContext, useState } from "react";
import { loginUser } from "../api/authApi";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {

    const [user, setUser] = useState(() => {
        const savedUser = localStorage.getItem("apiwatch_user");
        return savedUser ? JSON.parse(savedUser) : null;
    });

    const [token, setToken] = useState(() => {
        return localStorage.getItem("apiwatch_token");
    });

    const login = async (loginData) => {

        const response = await loginUser(loginData);

        localStorage.setItem("apiwatch_token", response.token);
        localStorage.setItem("apiwatch_user", JSON.stringify({
            id: response.id,
            name: response.name,
            email: response.email,
            role: response.role
        }));

        setToken(response.token);

        setUser({
            id: response.id,
            name: response.name,
            email: response.email,
            role: response.role
        });

        return response;
    };

    const logout = () => {

        localStorage.removeItem("apiwatch_token");
        localStorage.removeItem("apiwatch_user");

        setToken(null);
        setUser(null);
    };

    const isAuthenticated = Boolean(token);

    return (
        <AuthContext.Provider
            value={{
                user,
                token,
                isAuthenticated,
                login,
                logout
            }}
        >
            {children}
        </AuthContext.Provider>
    );
}

export function useAuth() {
    return useContext(AuthContext);
}
