// Centralized normalization helpers for users and friend-request API payloads.
function isObject(value) {
  return Boolean(value) && typeof value === "object" && !Array.isArray(value);
}

function normalizeLinks(value) {
  return isObject(value) ? value : {};
}

function readString(value) {
  return typeof value === "string" && value.trim() ? value.trim() : null;
}

function readBoolean(value) {
  return typeof value === "boolean" ? value : null;
}

export function extractUserIdFromLink(value) {
  const href = readString(value);
  if (!href) return null;

  const match = href.match(/\/api\/users\/([0-9a-fA-F-]{36})(?:\/)?$/);
  return match?.[1] ?? null;
}

export function buildUserDisplayName(user, fallback) {
  const fullName = [user?.firstName, user?.lastName].filter(Boolean).join(" ").trim();
  return fullName || user?.mail || fallback;
}

// Builds up-to-two-letter initials from an email or display name for avatars.
export function buildInitials(value, fallback = "?") {
  const text = readString(value);
  if (!text) return fallback;

  const parts = text.replace(/@.*/, "").split(/[.\s_+-]+/).filter(Boolean);
  const initials = parts.slice(0, 2).map((part) => part[0]).join("").toUpperCase();
  return initials || text[0].toUpperCase();
}

export function normalizeUserSummary(rawUser) {
  const user = isObject(rawUser) ? rawUser : {};
  const links = normalizeLinks(user.links);
  const id = readString(user.id) ?? extractUserIdFromLink(links.self);

  return {
    id,
    mail: readString(user.mail),
    firstName: readString(user.firstName),
    lastName: readString(user.lastName),
    links,
  };
}

export function normalizeUserDetail(rawUser) {
  const user = normalizeUserSummary(rawUser);

  return {
    ...user,
    language: readString(rawUser?.language),
    guest: readBoolean(rawUser?.isGuest) ?? readBoolean(rawUser?.guest) ?? false,
    verified: readBoolean(rawUser?.isVerified) ?? readBoolean(rawUser?.verified) ?? false,
  };
}

export function normalizeFriendRequest(rawFriendRequest, currentUserId) {
  const request = isObject(rawFriendRequest) ? rawFriendRequest : {};
  const links = normalizeLinks(request.links);
  const senderId = readString(request.senderId);
  const receiverId = readString(request.receiverId);
  const status = readString(request.status);

  return {
    id: typeof request.id === "number" ? request.id : Number(request.id) || null,
    senderId,
    receiverId,
    status,
    links,
    senderUser: null,
    receiverUser: null,
    direction: currentUserId && currentUserId === senderId
      ? "outgoing"
      : currentUserId && currentUserId === receiverId
        ? "incoming"
        : null,
  };
}
