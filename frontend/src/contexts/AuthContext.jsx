// Holds the global auth state for the SPA.
import { useMemo, useState } from "react";
import { buildAppError, isUnauthorizedStatus, isNoContentStatus } from "../data/apiErrors";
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

      if ((response.status === 200 || isNoContentStatus(response.status)) && response.accessToken) {
        setAuthState({ isAuthenticated: true });
        return { ok: true };
      }

      clearStoredSession();
      setAuthState({ isAuthenticated: false });

      if (isUnauthorizedStatus(response.status)) {
        return { ok: false, error: buildAppError("errors.auth.invalidCredentials") };
      }

      if ((response.status === 200 || isNoContentStatus(response.status)) && !response.accessToken) {
        return {
          ok: false,
          error: buildAppError("errors.auth.apiReturnedNoToken"),
        };
      }

      return {
        ok: false,
        error: buildAppError("errors.auth.loginHttp", { status: response.status }),
      };
    },
    logout() {
      clearStoredSession();
      setAuthState({ isAuthenticated: false });
    },
  }), [authState.isAuthenticated]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
