import { extractPositiveIntegerFromLink } from "./links";

function asObject(value) {
  return value && typeof value === "object" ? value : null;
}

function asString(value) {
  return typeof value === "string" && value.trim() ? value.trim() : null;
}

function asNumber(value) {
  const parsed = Number(value);
  return Number.isFinite(parsed) ? parsed : null;
}

function asLinkMap(value) {
  const objectValue = asObject(value);
  return objectValue ? objectValue : {};
}

export function parseEventIdFromSelfLink(selfLink) {
  return extractPositiveIntegerFromLink(selfLink);
}

function normalizeEventScore(rawScore) {
  const score = asObject(rawScore);
  if (!score) return null;

  const footballTeam1 = asNumber(score.scoreTeam1);
  const footballTeam2 = asNumber(score.scoreTeam2);

  if (footballTeam1 !== null && footballTeam2 !== null) {
    return {
      type: "football",
      summary: `${footballTeam1} - ${footballTeam2}`,
      scoreTeam1: footballTeam1,
      scoreTeam2: footballTeam2,
    };
  }

  const sets = [1, 2, 3, 4, 5]
    .map((setNumber) => {
      const team1 = asNumber(score[`set${setNumber}Team1`]);
      const team2 = asNumber(score[`set${setNumber}Team2`]);

      if (team1 === null || team2 === null) {
        return null;
      }

      return {
        setNumber,
        team1,
        team2,
      };
    })
    .filter(Boolean);

  if (sets.length > 0) {
    return {
      type: "tennis",
      summary: sets.map(({ team1, team2 }) => `${team1}-${team2}`).join(" | "),
      sets,
    };
  }

  return null;
}

function normalizeEventStatDetails(rawStats) {
  const stats = asObject(rawStats);
  if (!stats) return null;

  if (
    "goals" in stats ||
    "assists" in stats ||
    "cardStatus" in stats ||
    "minutesPlayed" in stats
  ) {
    return {
      type: "football",
      goals: asNumber(stats.goals) ?? 0,
      assists: asNumber(stats.assists) ?? 0,
      cardStatus: asString(stats.cardStatus) ?? "-",
      minutesPlayed: asNumber(stats.minutesPlayed) ?? 0,
    };
  }

  return {
    type: "tennis",
    set1GamesWon: asNumber(stats.set1GamesWon) ?? 0,
    set2GamesWon: asNumber(stats.set2GamesWon) ?? 0,
    set3GamesWon: asNumber(stats.set3GamesWon) ?? 0,
    set4GamesWon: asNumber(stats.set4GamesWon) ?? 0,
    set5GamesWon: asNumber(stats.set5GamesWon) ?? 0,
    aces: asNumber(stats.aces) ?? 0,
    doubleFaults: asNumber(stats.doubleFaults) ?? 0,
  };
}

function normalizeEventStatsItem(rawItem) {
  const item = asObject(rawItem);
  const links = asLinkMap(item?.links);

  return {
    email: asString(item?.userMail),
    userLink: asString(links.user),
    stats: normalizeEventStatDetails(item?.stats),
  };
}

export function normalizeEventListItem(rawItem) {
  const item = asObject(rawItem);
  const links = asLinkMap(item?.links);
  const selfLink = asString(links.self);
  const hasFinished = Boolean(item?.hasFinished);
  const hasStatistics = Boolean(item?.hasStatistics);

  return {
    id: parseEventIdFromSelfLink(selfLink),
    sessionId: extractPositiveIntegerFromLink(links.session),
    date: asString(item?.dateString),
    time: asString(item?.time),
    scheduledAt: asString(item?.scheduledAt),
    location: asString(item?.location),
    participantsJoined: asNumber(item?.participantsJoined),
    participantsLimit: asNumber(item?.participantsLimit),
    sport: asString(item?.sport),
    score: hasStatistics ? normalizeEventScore(item?.eventScore) : null,
    winTeam: asNumber(item?.winTeam),
    hasStatistics,
    hasFinished,
    links: {
      self: selfLink,
      participants: asString(links.participants),
      session: asString(links.session),
    },
  };
}

export function normalizeEventStatsResponse(rawResponse) {
  const response = asObject(rawResponse);

  return {
    sport: asString(response?.sports),
    team1: Array.isArray(response?.team1) ? response.team1.map(normalizeEventStatsItem) : [],
    team2: Array.isArray(response?.team2) ? response.team2.map(normalizeEventStatsItem) : [],
    unassigned: Array.isArray(response?.unassigned) ? response.unassigned.map(normalizeEventStatsItem) : [],
  };
}

export function buildJoinEventPayload(userId) {
  const normalizedUserIds = Array.isArray(userId)
    ? userId.filter(Boolean)
    : typeof userId === "string" && userId.trim()
    ? [userId.trim()]
    : [];

  return {
    userId: normalizedUserIds,
  };
}
