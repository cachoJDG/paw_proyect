import { useMemo, useState } from "react";
import { authenticateWithBasicCredentials } from "../data/authApi";
import { clearStoredSession, hasStoredSession } from "../data/authStorage";
import { AuthContext } from "./authContextObject";

function buildInitialState() {
  return {
    isAuthenticated: hasStoredSession(),
  };
}

export function AuthProvider({ children }) {
  const [authState, setAuthState] = useState(buildInitialState);

  const value = useMemo(() => ({
    isAuthenticated: authState.isAuthenticated,
    async login(email, password) {
      const response = await authenticateWithBasicCredentials({ email, password });

      if ((response.status === 200 || response.status === 204) && response.accessToken) {
        setAuthState({ isAuthenticated: true });
        return { ok: true };
      }

      clearStoredSession();
      setAuthState({ isAuthenticated: false });

      if (response.status === 401 || response.status === 403) {
        return { ok: false, message: "Las credenciales no son validas." };
      }

      if ((response.status === 200 || response.status === 204) && !response.accessToken) {
        return {
          ok: false,
          message:
            "La API devolvio 200 pero no emitio tokens. Verifica el email/password o revisa en consola si el request salio con Authorization: Basic.",
        };
      }

      return {
        ok: false,
        message: `No se pudo iniciar sesion contra la API. HTTP ${response.status}.`,
      };
    },
    logout() {
      clearStoredSession();
      setAuthState({ isAuthenticated: false });
    },
  }), [authState.isAuthenticated]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
