// import axios from 'axios';
//
// const api = axios.create({
//   baseURL: '/api',
// });
//
// api.interceptors.request.use((config) => {
//   const token = localStorage.getItem('token');
//   if (token) {
//     config.headers.Authorization = `Bearer ${token}`;
//   }
//   return config;
// });
//
// api.interceptors.response.use(
//   (response) => response,
//   (error) => {
//     if (error.response?.status === 401 || error.response?.status === 403) {
//       // Optionally clear invalid token on protected calls
//       const isAuthRoute = error.config?.url?.startsWith('/auth');
//       if (!isAuthRoute) {
//         localStorage.removeItem('token');
//         localStorage.removeItem('userEmail');
//         window.location.href = '/login';
//       }
//     }
//     return Promise.reject(error);
//   }
// );
//
// export default api;
import axios from 'axios';

const rawBase = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080')
    .trim()
    .replace(/\/+$/, '');

const api = axios.create({
  baseURL: rawBase.endsWith('/api') ? rawBase : `${rawBase}/api`,
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
    (response) => response,
    (error) => {
      if (error.response?.status === 401 || error.response?.status === 403) {
        // Optionally clear invalid token on protected calls
        const isAuthRoute = error.config?.url?.startsWith('/auth');
        if (!isAuthRoute) {
          localStorage.removeItem('token');
          localStorage.removeItem('userEmail');
          window.location.href = '/login';
        }
      }
      return Promise.reject(error);
    }
);

export default api;