// Panel component for assigning players to teams before a match starts.
import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import { extractUserIdFromLink } from "../data/helpers/users";
import { useEventTeamsQuery } from "../hooks/useEventTeamsQuery";
import { useSetEventTeamsMutation } from "../hooks/useSetEventTeamsMutation";

function extractUserId(linkOrId) {
  if (!linkOrId) return null;
  return extractUserIdFromLink(linkOrId) ?? String(linkOrId);
}

function buildParticipantList(eventDetailItem) {
  if (!eventDetailItem) return [];

  const list = [];
  const addPlayer = (player, defaultTeam) => {
    if (!player) return;
    const uid = extractUserId(player.userLink || player.user || player.userId);
    if (!uid) return;
    list.push({
      userId: uid,
      name: player.email || player.name || player.user || uid,
      defaultTeam,
    });
  };

  (eventDetailItem.team1 || []).forEach((p) => addPlayer(p, 1));
  (eventDetailItem.team2 || []).forEach((p) => addPlayer(p, 2));
  (eventDetailItem.unassigned || []).forEach((p) => addPlayer(p, 0));

  return list;
}

function TeamAssignmentPanel({ eventId, eventDetailItem, canManageTeams = true, onUnauthorized }) {
  const { t } = useTranslation();
  const teamsQuery = useEventTeamsQuery({ eventId, onUnauthorized });
  const setTeamsMutation = useSetEventTeamsMutation();

  const [assignments, setAssignments] = useState({});
  const [successMessage, setSuccessMessage] = useState(false);
  const [errorMessage, setErrorMessage] = useState(null);

  const allParticipants = buildParticipantList(eventDetailItem);

  useEffect(() => {
    const initialMap = {};
    allParticipants.forEach((p) => {
      initialMap[p.userId] = typeof p.defaultTeam === "number" ? p.defaultTeam : 0;
    });

    if (teamsQuery.status === "success" && teamsQuery.items.length > 0) {
      teamsQuery.items.forEach((item) => {
        const uid = extractUserId(item.userId || item.user || item.userLink);
        if (uid) {
          initialMap[uid] = typeof item.team === "number" ? item.team : 0;
        }
      });
    }

    setAssignments(initialMap);
  }, [teamsQuery.status, teamsQuery.items, eventDetailItem]);

  function handleSetTeam(userId, teamNumber) {
    if (!canManageTeams) return;
    setSuccessMessage(false);
    setErrorMessage(null);
    setAssignments((current) => ({
      ...current,
      [userId]: teamNumber,
    }));
  }

  async function handleSaveTeams() {
    if (!canManageTeams) return;
    setSuccessMessage(false);
    setErrorMessage(null);

    const payload = Object.entries(assignments)
      .filter(([userId]) => Boolean(userId) && userId !== "undefined" && userId !== "null")
      .map(([userId, team]) => ({
        userId,
        team: Number(team),
      }));

    if (payload.length === 0) return;

    try {
      await setTeamsMutation.mutateAsync({ eventId, teamAssignments: payload });
      setSuccessMessage(true);
    } catch (err) {
      setErrorMessage(err?.message ?? t(err?.key ?? "errors.events.network", err?.values));
    }
  }

  if (allParticipants.length === 0) {
    return null;
  }

  const team1Players = allParticipants.filter((p) => (assignments[p.userId] ?? p.defaultTeam) === 1);
  const team2Players = allParticipants.filter((p) => (assignments[p.userId] ?? p.defaultTeam) === 2);
  const unassignedPlayers = allParticipants.filter((p) => (assignments[p.userId] ?? p.defaultTeam) === 0);

  return (
    <section className="panel panel--padded detail-section-card">
      <div className="toolbar toolbar--between" style={{ marginBottom: "1.2rem" }}>
        <div>
          <h3 className="section-title">{t("teamsAssignment.title")}</h3>
          <p className="helper-text">{t("teamsAssignment.description")}</p>
        </div>
        {canManageTeams ? (
          <button
            className="button-primary"
            type="button"
            onClick={handleSaveTeams}
            disabled={setTeamsMutation.isPending}
          >
            {setTeamsMutation.isPending ? t("teamsAssignment.saving") : t("teamsAssignment.save")}
          </button>
        ) : (
          <span className="tag">{t("teamsAssignment.readOnlyNotice")}</span>
        )}
      </div>

      {successMessage ? (
        <div className="status-panel" style={{ marginBottom: "1rem" }}>
          {t("teamsAssignment.success")}
        </div>
      ) : null}

      {errorMessage ? (
        <div className="status-panel status-panel--error" style={{ marginBottom: "1rem" }}>
          {errorMessage}
        </div>
      ) : null}

      <div className="detail-grid detail-grid--teams">
        {/* Team 1 Column */}
        <div className="panel panel--padded" style={{ background: "rgba(37, 99, 235, 0.04)", borderColor: "rgba(37, 99, 235, 0.2)" }}>
          <h4 className="section-title" style={{ color: "#2563eb", marginBottom: "0.8rem" }}>
            🟦 {t("teamsAssignment.team1")} ({team1Players.length})
          </h4>
          {team1Players.length === 0 ? (
            <p className="helper-text">{t("teamsAssignment.empty")}</p>
          ) : (
            <ul style={{ listStyle: "none", padding: 0, margin: 0, display: "grid", gap: "0.5rem" }}>
              {team1Players.map((player) => (
                <li key={player.userId} className="toolbar toolbar--between" style={{ padding: "0.5rem 0.75rem", background: "#ffffff", borderRadius: "10px", border: "1px solid rgba(0,0,0,0.06)" }}>
                  <span style={{ fontWeight: 600 }}>{player.name}</span>
                  {canManageTeams ? (
                    <button
                      className="button-secondary"
                      type="button"
                      style={{ fontSize: "0.8rem", padding: "0.25rem 0.6rem" }}
                      onClick={() => handleSetTeam(player.userId, 2)}
                    >
                      → {t("teamsAssignment.team2")}
                    </button>
                  ) : null}
                </li>
              ))}
            </ul>
          )}
        </div>

        {/* Team 2 Column */}
        <div className="panel panel--padded" style={{ background: "rgba(220, 38, 38, 0.04)", borderColor: "rgba(220, 38, 38, 0.2)" }}>
          <h4 className="section-title" style={{ color: "#dc2626", marginBottom: "0.8rem" }}>
            🟥 {t("teamsAssignment.team2")} ({team2Players.length})
          </h4>
          {team2Players.length === 0 ? (
            <p className="helper-text">{t("teamsAssignment.empty")}</p>
          ) : (
            <ul style={{ listStyle: "none", padding: 0, margin: 0, display: "grid", gap: "0.5rem" }}>
              {team2Players.map((player) => (
                <li key={player.userId} className="toolbar toolbar--between" style={{ padding: "0.5rem 0.75rem", background: "#ffffff", borderRadius: "10px", border: "1px solid rgba(0,0,0,0.06)" }}>
                  <span style={{ fontWeight: 600 }}>{player.name}</span>
                  {canManageTeams ? (
                    <button
                      className="button-secondary"
                      type="button"
                      style={{ fontSize: "0.8rem", padding: "0.25rem 0.6rem" }}
                      onClick={() => handleSetTeam(player.userId, 1)}
                    >
                      ← {t("teamsAssignment.team1")}
                    </button>
                  ) : null}
                </li>
              ))}
            </ul>
          )}
        </div>

        {/* Unassigned Column */}
        {unassignedPlayers.length > 0 ? (
          <div className="panel panel--padded event-teams-grid__full-width">
            <h4 className="section-title" style={{ marginBottom: "0.8rem" }}>
              ⚪ {t("teamsAssignment.unassigned")} ({unassignedPlayers.length})
            </h4>
            <ul style={{ listStyle: "none", padding: 0, margin: 0, display: "grid", gap: "0.5rem" }}>
              {unassignedPlayers.map((player) => (
                <li key={player.userId} className="toolbar toolbar--between" style={{ padding: "0.5rem 0.75rem", background: "#ffffff", borderRadius: "10px", border: "1px solid rgba(0,0,0,0.06)" }}>
                  <span style={{ fontWeight: 600 }}>{player.name}</span>
                  {canManageTeams ? (
                    <div className="actions">
                      <button
                        className="button-secondary"
                        type="button"
                        style={{ fontSize: "0.8rem", padding: "0.25rem 0.6rem" }}
                        onClick={() => handleSetTeam(player.userId, 1)}
                      >
                        {t("teamsAssignment.moveToTeam1")}
                      </button>
                      <button
                        className="button-secondary"
                        type="button"
                        style={{ fontSize: "0.8rem", padding: "0.25rem 0.6rem" }}
                        onClick={() => handleSetTeam(player.userId, 2)}
                      >
                        {t("teamsAssignment.moveToTeam2")}
                      </button>
                    </div>
                  ) : null}
                </li>
              ))}
            </ul>
          </div>
        ) : null}
      </div>
    </section>
  );
}

export default TeamAssignmentPanel;
