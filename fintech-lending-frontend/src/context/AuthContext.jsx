import { createContext, useContext, useEffect, useState, useCallback } from "react";
import { api, tokenStorage } from "../api/client";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null); // { userId, fullName, email }
  const [loading, setLoading] = useState(true);

  // On first load, if we have a stored token, verify it's still valid by
  // fetching the current user's profile rather than trusting it blindly.
  useEffect(() => {
    const token = tokenStorage.get();
    if (!token) {
      setLoading(false);
      return;
    }
    api
      .getCurrentUser()
      .then((profile) => setUser({ userId: profile.id, fullName: profile.fullName, email: profile.email }))
      .catch(() => {
        tokenStorage.clear();
        setUser(null);
      })
      .finally(() => setLoading(false));
  }, []);

  const login = useCallback(async (email, password) => {
    const auth = await api.login({ email, password });
    tokenStorage.set(auth.token);
    setUser({ userId: auth.userId, fullName: auth.fullName, email: auth.email });
    return auth;
  }, []);

  const register = useCallback(async (payload) => {
    const auth = await api.register(payload);
    tokenStorage.set(auth.token);
    setUser({ userId: auth.userId, fullName: auth.fullName, email: auth.email });
    return auth;
  }, []);

  const logout = useCallback(() => {
    tokenStorage.clear();
    setUser(null);
  }, []);

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout }}>{children}</AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used within an AuthProvider");
  return ctx;
}
