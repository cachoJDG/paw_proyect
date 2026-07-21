import { extractUserIdFromLink } from "./users";

const MATCHMAKING_WEIGHTS = {
  goalsPer90: 4,
  assistsPer90: 3,
  minutesReliability: 1.25,
  yellowCardsPer90: -0.75,
  redCardsPer90: -2.5,
};

function asNumber(value) {
  const parsed = Number(value);
  return Number.isFinite(parsed) ? parsed : 0;
}

function getStatUserId(row) {
  return row?.userId || extractUserIdFromLink(row?.links?.user);
}

function getPlayerScore(stats = {}) {
  const minutesPlayed = Math.max(asNumber(stats.minutesPlayed), 0);
  const per90Base = Math.max(minutesPlayed, 90) / 90;
  const reliability = Math.min(minutesPlayed / 900, 1);

  return (
    (asNumber(stats.goals) / per90Base) * MATCHMAKING_WEIGHTS.goalsPer90
    + (asNumber(stats.assists) / per90Base) * MATCHMAKING_WEIGHTS.assistsPer90
    + reliability * MATCHMAKING_WEIGHTS.minutesReliability
    + (asNumber(stats.yellowCards) / per90Base) * MATCHMAKING_WEIGHTS.yellowCardsPer90
    + (asNumber(stats.redCards) / per90Base) * MATCHMAKING_WEIGHTS.redCardsPer90
  );
}

function buildStatsIndex(sessionStats) {
  const rows = Array.isArray(sessionStats?.stats) ? sessionStats.stats : [];
  const byUserId = new Map();
  const byEmail = new Map();

  rows.forEach((row) => {
    const score = getPlayerScore(row?.stats);
    const entry = {
      score,
      goals: asNumber(row?.stats?.goals),
      assists: asNumber(row?.stats?.assists),
      yellowCards: asNumber(row?.stats?.yellowCards),
      redCards: asNumber(row?.stats?.redCards),
      minutesPlayed: asNumber(row?.stats?.minutesPlayed),
    };
    const userId = getStatUserId(row);
    const email = typeof row?.userMail === "string" ? row.userMail.toLowerCase() : null;

    if (userId) byUserId.set(userId, entry);
    if (email) byEmail.set(email, entry);
  });

  return { byUserId, byEmail };
}

function getPlayerStats(player, statsIndex) {
  const byId = statsIndex.byUserId.get(player.userId);
  if (byId) return byId;

  const email = typeof player.name === "string" ? player.name.toLowerCase() : null;
  return email ? statsIndex.byEmail.get(email) : null;
}

function teamTotal(team) {
  return team.reduce((total, player) => total + player.score, 0);
}

function teamAverage(team) {
  return team.length > 0 ? teamTotal(team) / team.length : 0;
}

function buildAssignment(team1, team2) {
  return [
    ...team1.map((player) => [player.userId, 1]),
    ...team2.map((player) => [player.userId, 2]),
  ].reduce((acc, [userId, team]) => ({ ...acc, [userId]: team }), {});
}

export function buildBalancedMatchRecommendation({ participants, sessionStats }) {
  const players = Array.isArray(participants) ? participants : [];

  if (players.length < 2) {
    return null;
  }

  const statsIndex = buildStatsIndex(sessionStats);
  const scoredPlayers = players
    .filter((player) => player?.userId)
    .map((player) => {
      const stats = getPlayerStats(player, statsIndex);
      return {
        ...player,
        score: stats?.score ?? 0,
        stats,
      };
    })
    .sort((first, second) => {
      const scoreDiff = second.score - first.score;
      return scoreDiff !== 0 ? scoreDiff : first.name.localeCompare(second.name);
    });

  const team1 = [];
  const team2 = [];

  scoredPlayers.forEach((player) => {
    const targetSize = Math.ceil(scoredPlayers.length / 2);

    if (team1.length >= targetSize) {
      team2.push(player);
      return;
    }

    if (team2.length >= targetSize) {
      team1.push(player);
      return;
    }

    if (teamTotal(team1) <= teamTotal(team2)) {
      team1.push(player);
    } else {
      team2.push(player);
    }
  });

  return {
    assignments: buildAssignment(team1, team2),
    team1,
    team2,
    team1Average: teamAverage(team1),
    team2Average: teamAverage(team2),
    ratingGap: Math.abs(teamAverage(team1) - teamAverage(team2)),
    playersWithStats: scoredPlayers.filter((player) => player.stats).length,
  };
}
