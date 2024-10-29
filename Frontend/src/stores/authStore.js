// stores/authStore.js
import { defineStore } from 'pinia';

export const useAuthStore = defineStore('auth', {
  state: () => ({
    accessToken: null,
    refreshToken: null,
    token: null,
    payload: null,
  }),
  actions: {
    setTokens(accessToken, refreshToken, token) {
      this.accessToken = accessToken;
      this.refreshToken = refreshToken;
      this.token = token

      localStorage.setItem('accessToken', accessToken);
      localStorage.setItem('refreshToken', refreshToken);
      localStorage.setItem('token', JSON.stringify(token));
    },
    setPayload(payload) {
      this.payload = payload;
      localStorage.setItem('payload', JSON.stringify(payload));
    },
    clearTokens() {
      this.accessToken = null;
      this.refreshToken = null;
      this.token = null;
      this.payload = null;
      localStorage.removeItem('accessToken');
      localStorage.removeItem('refreshToken');
      localStorage.removeItem('token');
      localStorage.removeItem('payload');
      localStorage.removeItem('lastBoardId');
    },
  },
});
