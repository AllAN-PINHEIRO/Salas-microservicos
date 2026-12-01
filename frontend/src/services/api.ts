import axios from 'axios';

// Base URL aponta para o API Gateway dos microsservicos.
// O gateway roteia /v1/salas para o servico Recursos e /v1/reserva para o servico Reservas.
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

export const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Interceptor para anexar o token e o id do usuario nas requisicoes
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    const usuarioId = localStorage.getItem('usuarioId');
    if (usuarioId) {
      config.headers['X-Usuario-Id'] = usuarioId;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Interceptor para tratar expiracao de sessao
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('usuarioId');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);
