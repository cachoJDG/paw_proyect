// Holds the global auth state for the SPA.
import { useMemo, useState } from "react";
import { buildAppError, isUnauthorizedStatus, isNoContentStatus } from "../data/apiErrors";
import { authenticateWithBasicCredentials } from "../data/authApi";
import { clearConditionalCache } from "../data/conditionalCache";
import { clearImageCache } from "../data/imageCache";
import {
  clearStoredSession,
  getStoredUserEmail,
  getStoredUserId,
  hasStoredSession,
} from "../data/authStorage";
import { AuthContext } from "./authContextObject";

function buildStoredAuthState() {
  return {
    isAuthenticated: hasStoredSession(),
    currentUserId: getStoredUserId(),
    currentUserEmail: getStoredUserEmail(),
  };
}

export function AuthProvider({ children }) {
  const [authState, setAuthState] = useState(buildStoredAuthState);

  const value = useMemo(() => ({
    isAuthenticated: authState.isAuthenticated,
    currentUserId: authState.currentUserId,
    currentUserEmail: authState.currentUserEmail,
    async login(email, password) {
      const response = await authenticateWithBasicCredentials({ email, password });

      if ((response.status === 200 || isNoContentStatus(response.status)) && response.accessToken) {
        setAuthState(buildStoredAuthState());
        return { ok: true };
      }

      clearStoredSession();
      setAuthState(buildStoredAuthState());

      if (response.status === 403 || response.errorType === "USER_NOT_VERIFIED") {
        return { ok: false, error: buildAppError("errors.auth.unverifiedEmail", { email }) };
      }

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
        error: buildAppError("errors.auth.loginHttp", { status: response.status }, response.message),
      };
    },
    logout() {
      clearStoredSession();
      clearConditionalCache();
      clearImageCache();
      setAuthState(buildStoredAuthState());
    },
  }), [authState.currentUserEmail, authState.currentUserId, authState.isAuthenticated]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
