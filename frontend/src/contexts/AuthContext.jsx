// Holds the global auth state for the SPA.
import { useMemo, useState } from "react";
import { authenticateWithBasicCredentials } from "../data/authApi";
import { clearStoredSession, hasStoredSession } from "../data/authStorage";
import { AuthContext } from "./authContextObject";

function buildInitialState() {
  return {
    isAuthenticated: hasStoredSession(),
  };
}

function buildError(key, values) {
  return { key, values };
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
        return { ok: false, error: buildError("errors.auth.invalidCredentials") };
      }

      if ((response.status === 200 || response.status === 204) && !response.accessToken) {
        return {
          ok: false,
          error: buildError("errors.auth.apiReturnedNoToken"),
        };
      }

      return {
        ok: false,
        error: buildError("errors.auth.loginHttp", { status: response.status }),
      };
    },
    logout() {
      clearStoredSession();
      setAuthState({ isAuthenticated: false });
    },
  }), [authState.isAuthenticated]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
