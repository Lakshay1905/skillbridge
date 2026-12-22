import { defineStore } from "pinia";
import { computed, ref } from "vue";
import { authApi } from "@/api/auth";
import { TOKEN_KEY } from "@/api/http";
import type { AuthResponse, User } from "@/types";

export const useAuthStore = defineStore("auth", () => {
  const token = ref<string | null>(localStorage.getItem(TOKEN_KEY));
  const user = ref<User | null>(null);

  const isLoggedIn = computed(() => token.value !== null);

  function saveSession(res: AuthResponse) {
    token.value = res.token;
    user.value = res.user;
    localStorage.setItem(TOKEN_KEY, res.token);
  }

  async function register(name: string, email: string, password: string) {
    saveSession(await authApi.register({ name, email, password }));
  }

  async function login(email: string, password: string) {
    saveSession(await authApi.login({ email, password }));
  }

  function logout() {
    token.value = null;
    user.value = null;
    localStorage.removeItem(TOKEN_KEY);
  }

  async function loadUser() {
    if (!token.value || user.value) return;
    try {
      user.value = await authApi.me();
    } catch {
      logout();
    }
  }

  function setUser(updated: User) {
    user.value = updated;
  }

  return {
    token,
    user,
    isLoggedIn,
    register,
    login,
    logout,
    loadUser,
    setUser,
  };
});
