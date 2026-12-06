
import api from "./api";

export const registerUser = async (userData) => {
    const response = await api.post("/api/v1/users", userData);
    return response.data;
};

export const loginUser = async (loginData) => {
    const response = await api.post("/api/v1/users/login", loginData);
    return response.data;
};

export const getAllUsers = async () => {
    const response = await api.get("/api/v1/users");
    return response.data;
};
