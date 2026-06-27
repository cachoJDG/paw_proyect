// Auth and token storage constants.
export const AUTH_SCHEMES = {
  basic: "Basic",
  bearer: "Bearer",
};

export const STORAGE_KEYS = {
  primaryAccessToken: "jwt",
  refreshToken: "refreshToken",
  accessTokenCandidates: ["jwt", "accessToken", "access_token", "jwtToken", "token", "authToken"],
};
