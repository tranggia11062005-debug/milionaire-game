import { useEffect, useState } from "react";
import { api, savedToken } from "../lib/api";
import { AuthContext } from "./auth";
function removeSavedToken() {
  sessionStorage.removeItem("token");
  localStorage.removeItem("token");
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(() => Boolean(savedToken()));
  useEffect(() => {
    if (!savedToken()) return;
    api
      .get("/auth/me")
      .then((r) => setUser(r.data))
      .catch(removeSavedToken)
      .finally(() => setLoading(false));
  }, []);
  async function login(values) {
    const { data } = await api.post("/auth/login", values);
    removeSavedToken();
    (values.remember ? localStorage : sessionStorage).setItem(
      "token",
      data.accessToken,
    );
    setUser(data.user);
    return data.user;
  }
  function clearSession() {
    removeSavedToken();
    setUser(null);
  }
  async function logout() {
    try {
      await api.post("/auth/logout");
    } finally {
      clearSession();
    }
  }
  return (
    <AuthContext.Provider
      value={{ user, setUser, loading, login, logout, clearSession }}
    >
      {children}
    </AuthContext.Provider>
  );
}
