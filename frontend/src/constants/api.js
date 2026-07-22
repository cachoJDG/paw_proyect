// Shared API paths, headers and media types.
const LOCAL_API_BASE = "http://localhost:8080/paw-2025a-07";

function normalizeApiBase(value) {
  return typeof value === "string" && value.trim() ? value.trim().replace(/\/$/, "") : null;
}

export function resolveApiBase() {
  const configuredApiBase = normalizeApiBase(import.meta.env.VITE_API_BASE);
  if (configuredApiBase) {
    return configuredApiBase;
  }

  if (import.meta.env.DEV) {
    return LOCAL_API_BASE;
  }

  return "";
}

export const API_ROUTES = {
  sessions: "/api/sessions",
  sessionDetail: (sessionId) => `/api/sessions/${sessionId}`,
  sessionParticipants: (sessionId) => `/api/sessions/${sessionId}/participants`,
  sessionStats: (sessionId) => `/api/sessions/${sessionId}/stats`,
  events: "/api/events",
  eventDetail: (eventId) => `/api/events/${eventId}`,
  eventStats: (eventId) => `/api/events/${eventId}/stats`,
  eventParticipants: (eventId) => `/api/events/${eventId}/participants`,
  eventTeams: (eventId) => `/api/events/${eventId}/teams`,
  users: "/api/users",
  userDetail: (userId) => `/api/users/${userId}`,
  userFootballStats: (userId) => `/api/users/${userId}/footballStats`,
  userTennisStats: (userId) => `/api/users/${userId}/tennisStats`,
  friendRequests: "/api/users/friend-requests",
  friendRequestDetail: (requestId) => `/api/users/friend-requests/${requestId}`,
  images: "/api/images",
  imageDetail: (imageId) => `/api/images/${imageId}`,
  verifyUser: (requestId) => `/api/users/verification-requests/${requestId}`,
  resendVerification: "/api/users/verification-requests",
  userPassword: (userId) => `/api/users/${userId}/password`,
};

export const API_ACCEPT = {
  sessionCreate: "application/vnd.sportrack.sessioncreate.v1+json",
  sessionJoin: "application/vnd.sportrack.sessioninvite.v1+json",
  sessionList: "application/vnd.sportrack.session.v1+json",
  sessionDetail: "application/vnd.sportrack.sessiondetails.v1+json",
  sessionUpdate: "application/vnd.sportrack.sessionupdate.v1+json",
  sessionParticipant: "application/vnd.sportrack.sessionparticipant.v1+json",
  sessionParticipants: "application/vnd.sportrack.sessionparticipantstatus.v1+json",
  sessionSingleParticipant: "application/vnd.sportrack.sessionsingleparticipantstatus.v1+json",
  sessionHandleParticipation: "application/vnd.sportrack.sessionhandleparticipation.v1+json",
  sessionInvite: "application/vnd.sportrack.sessioninvite.v1+json",
  sessionStats: "application/vnd.sportrack.sessionstats.v1+json",
  userTennisStats: "application/vnd.sportrack.usertennisstats.v1+json",
  userFootballStats: "application/vnd.sportrack.userfootballstats.v1+json",
  eventList: "application/vnd.sportrack.event.v1+json",
  eventStats: "application/vnd.sportrack.eventstats.v1+json",
  eventAddParticipant: "application/vnd.sportrack.addparticipant.v1+json",
  eventCreate: "application/vnd.sportrack.eventcreate.v1+json",
  eventTeams: "application/vnd.sportrack.eventteams.v1+json",
  eventSetTeams: "application/vnd.sportrack.eventsetteams.v1+json",
  userList: "application/vnd.sportrack.user.v1+json",
  userDetail: "application/vnd.sportrack.userdetails.v1+json",
  userPatch: "application/vnd.sportrack.userpatch.v1+json",
  userRegister: "application/vnd.sportrack.userregister.v1+json",
  userForgotPassword: "application/vnd.sportrack.userforgotpassword.v1+json",
  userResendVerification: "application/vnd.sportrack.userresendverification.v1+json",
  userPasswordChange: "application/vnd.sportrack.userpasswordchange.v1+json",
  userPasswordChangeToken: "application/vnd.sportrack.userpasswordchangetoken.v1+json",
  friendRequestCreate: "application/vnd.sportrack.friendsendrequest.v1+json",
  friendRequestList: "application/vnd.sportrack.friendrequest.v1+json",
  friendRequestAccept: "application/vnd.sportrack.friendacceptrequest.v1+json",
};

export const API_HEADERS = {
  authorization: "Authorization",
  accept: "Accept",
  acceptLanguage: "Accept-Language",
  contentType: "Content-Type",
  accessToken: "x-sporttrack-access-token",
  refreshToken: "x-sporttrack-refresh-token",
  totalCount: "x-total-count",
  link: "link",
  ifNoneMatch: "If-None-Match",
  etag: "etag",
  cacheControl: "cache-control",
};
