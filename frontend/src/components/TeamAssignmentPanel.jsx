// Panel component for assigning players to teams before a match starts.
import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import { buildBalancedMatchRecommendation } from "../data/helpers/matchmaking";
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

function TeamAssignmentPanel({
  eventId,
  eventDetailItem,
  canManageTeams = true,
  sessionParticipants = [],
  sessionParticipantsStatus = "idle",
  eventParticipantsLimit = null,
  sessionStats = null,
  sessionStatsStatus = "idle",
  isAddParticipantsOpen = false,
  onToggleAddParticipants = null,
  isAddingParticipants = false,
  onAddParticipants = null,
  onUnauthorized,
}) {
  const { t } = useTranslation();
  const teamsQuery = useEventTeamsQuery({ eventId, onUnauthorized });
  const setTeamsMutation = useSetEventTeamsMutation();

  const [assignments, setAssignments] = useState({});
  const [selectedParticipantIds, setSelectedParticipantIds] = useState([]);
  const [participantSearch, setParticipantSearch] = useState("");
  const [isParticipantListCollapsed, setIsParticipantListCollapsed] = useState(false);
  const [matchRecommendation, setMatchRecommendation] = useState(null);
  const [successMessage, setSuccessMessage] = useState(false);
  const [addSuccessMessage, setAddSuccessMessage] = useState(false);
  const [errorMessage, setErrorMessage] = useState(null);

  const allParticipants = buildParticipantList(eventDetailItem);
  const eventParticipantIds = new Set(allParticipants.map((participant) => participant.userId));
  const normalizedSearch = participantSearch.trim().toLowerCase();
  const addableSessionParticipants = sessionParticipants
    .map((participant) => ({
      ...participant,
      userId: participant.userId || extractUserId(participant.links?.user),
      email: participant.email || "",
    }))
    .filter((participant) => participant.userId && !eventParticipantIds.has(participant.userId))
    .sort((first, second) => first.email.localeCompare(second.email));
  const visibleSessionParticipants = normalizedSearch
    ? addableSessionParticipants.filter((participant) => participant.email.toLowerCase().includes(normalizedSearch))
    : addableSessionParticipants;
  const remainingSlots = Number.isFinite(Number(eventParticipantsLimit))
    ? Math.max(Number(eventParticipantsLimit) - allParticipants.length, 0)
    : null;
  const selectedCountLimit = remainingSlots === null
    ? selectedParticipantIds.length
    : Math.min(selectedParticipantIds.length, remainingSlots);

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

  function handleToggleParticipant(userId) {
    if (!canManageTeams || !userId) return;
    setAddSuccessMessage(false);
    setErrorMessage(null);
    setSelectedParticipantIds((current) => (
      current.includes(userId)
        ? current.filter((selectedId) => selectedId !== userId)
        : [...current, userId]
    ));
  }

  async function handleAddParticipants() {
    if (!canManageTeams || !onAddParticipants) return;
    setSuccessMessage(false);
    setAddSuccessMessage(false);
    setErrorMessage(null);

    const userIds = selectedParticipantIds.slice(0, selectedCountLimit);
    if (userIds.length === 0) return;

    try {
      await onAddParticipants(userIds);
      setSelectedParticipantIds([]);
      setParticipantSearch("");
      setAddSuccessMessage(true);
    } catch (err) {
      setErrorMessage(err?.message ?? t(err?.key ?? "errors.eventJoin.network", err?.values));
    }
  }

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

  if (!canManageTeams && allParticipants.length === 0) {
    return null;
  }

  const team1Players = allParticipants.filter((p) => (assignments[p.userId] ?? p.defaultTeam) === 1);
  const team2Players = allParticipants.filter((p) => (assignments[p.userId] ?? p.defaultTeam) === 2);
  const unassignedPlayers = allParticipants.filter((p) => (assignments[p.userId] ?? p.defaultTeam) === 0);
  const canRecommendTeams = canManageTeams && allParticipants.length >= 2;

  function handleRecommendTeams() {
    setSuccessMessage(false);
    setErrorMessage(null);

    const recommendation = buildBalancedMatchRecommendation({
      participants: allParticipants,
      sessionStats,
    });

    if (!recommendation) {
      setErrorMessage(t("teamsAssignment.recommendationNotEnoughPlayers"));
      return;
    }

    setAssignments(recommendation.assignments);
    setMatchRecommendation(recommendation);
  }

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

      {addSuccessMessage ? (
        <div
          role="status"
          style={{
            position: "fixed",
            right: "1rem",
            bottom: "1rem",
            zIndex: 1200,
            maxWidth: "340px",
            padding: "0.9rem 1rem",
            border: "1px solid var(--color-border-strong)",
            borderRadius: "8px",
            background: "#ffffff",
            boxShadow: "0 12px 30px rgba(15, 23, 42, 0.18)",
            display: "grid",
            gridTemplateColumns: "minmax(0, 1fr) auto",
            gap: "0.75rem",
            alignItems: "center",
          }}
        >
          <span style={{ color: "var(--color-text-strong)", fontWeight: 600 }}>
            {t("teamsAssignment.addParticipantsSuccess")}
          </span>
          <button
            className="button-secondary"
            type="button"
            onClick={() => setAddSuccessMessage(false)}
            style={{ minHeight: "32px", padding: "0.25rem 0.6rem" }}
          >
            {t("teamsAssignment.dismissNotification")}
          </button>
        </div>
      ) : null}

      {errorMessage ? (
        <div className="status-panel status-panel--error" style={{ marginBottom: "1rem" }}>
          {errorMessage}
        </div>
      ) : null}

      {canManageTeams ? (
        <div
          style={{
            marginBottom: "1.2rem",
            padding: "1rem",
            border: "1px solid var(--color-border)",
            borderRadius: "8px",
            background: "#ffffff",
          }}
        >
          <div className="toolbar toolbar--between" style={{ alignItems: "flex-start", gap: "1rem" }}>
            <div>
              <h4 className="section-title">{t("teamsAssignment.recommendationTitle")}</h4>
              <p className="helper-text">{t("teamsAssignment.recommendationDescription")}</p>
            </div>
            <button
              className="button-secondary"
              type="button"
              onClick={handleRecommendTeams}
              disabled={!canRecommendTeams || sessionStatsStatus === "loading"}
            >
              {sessionStatsStatus === "loading"
                ? t("teamsAssignment.recommendationLoading")
                : t("teamsAssignment.recommendationAction")}
            </button>
          </div>

          {!canRecommendTeams ? (
            <div className="status-panel" style={{ marginTop: "1rem" }}>
              {t("teamsAssignment.recommendationNotEnoughPlayers")}
            </div>
          ) : null}

          {matchRecommendation ? (
            <div
              style={{
                display: "grid",
                gridTemplateColumns: "repeat(auto-fit, minmax(180px, 1fr))",
                gap: "0.75rem",
                marginTop: "1rem",
              }}
            >
              <div className="status-panel">
                {t("teamsAssignment.recommendationTeamScore", {
                  team: t("teamsAssignment.team1"),
                  score: matchRecommendation.team1Average.toFixed(1),
                })}
              </div>
              <div className="status-panel">
                {t("teamsAssignment.recommendationTeamScore", {
                  team: t("teamsAssignment.team2"),
                  score: matchRecommendation.team2Average.toFixed(1),
                })}
              </div>
              <div className="status-panel">
                {t("teamsAssignment.recommendationStatsCoverage", {
                  count: matchRecommendation.playersWithStats,
                  total: allParticipants.length,
                })}
              </div>
            </div>
          ) : null}
        </div>
      ) : null}

      {canManageTeams ? (
        <div
          style={{
            marginBottom: "1.2rem",
            padding: "1rem",
            border: "1px solid var(--color-border)",
            borderRadius: "8px",
            background: "#ffffff",
          }}
        >
          <div className="toolbar toolbar--between" style={{ alignItems: "center", gap: "1rem" }}>
            <div>
              <h4 className="section-title">{t("teamsAssignment.addParticipantsTitle")}</h4>
              <p className="helper-text">{t("teamsAssignment.addParticipantsDescription")}</p>
            </div>
            <div className="actions">
              {isAddParticipantsOpen && addableSessionParticipants.length > 0 ? (
                <button
                  className="button-secondary"
                  type="button"
                  onClick={() => setIsParticipantListCollapsed((current) => !current)}
                  disabled={isAddingParticipants}
                >
                  {isParticipantListCollapsed
                    ? t("teamsAssignment.expandParticipants")
                    : t("teamsAssignment.collapseParticipants")}
                </button>
              ) : null}
              <button
                className={isAddParticipantsOpen ? "button-secondary" : "button-primary"}
                type="button"
                onClick={onToggleAddParticipants}
                disabled={isAddingParticipants}
              >
                {isAddParticipantsOpen
                  ? t("teamsAssignment.closeAddParticipants")
                  : t("teamsAssignment.openAddParticipants")}
              </button>
              {isAddParticipantsOpen ? (
                <button
                  className="button-primary"
                  type="button"
                  onClick={handleAddParticipants}
                  disabled={
                    sessionParticipantsStatus === "loading"
                    || sessionParticipantsStatus === "idle"
                    || sessionParticipantsStatus === "error"
                    || isAddingParticipants
                    || selectedParticipantIds.length === 0
                    || selectedCountLimit === 0
                  }
                >
                  {isAddingParticipants ? t("teamsAssignment.addingParticipants") : t("teamsAssignment.addParticipants")}
                </button>
              ) : null}
            </div>
          </div>

          {isAddParticipantsOpen ? (
            <div className="status-panel" style={{ marginTop: "1rem" }}>
              {t("teamsAssignment.selectedParticipants", {
                count: selectedParticipantIds.length,
                total: remainingSlots ?? addableSessionParticipants.length,
              })}
            </div>
          ) : null}

          {!isAddParticipantsOpen ? (
            <div className="status-panel" style={{ marginTop: "1rem" }}>
              {t("teamsAssignment.addParticipantsClosed")}
            </div>
          ) : null}

          {isAddParticipantsOpen ? (
            <>
              <label className="field" style={{ marginTop: "1rem" }}>
                <span className="field__label">{t("teamsAssignment.searchParticipantsLabel")}</span>
                <input
                  type="search"
                  value={participantSearch}
                  onChange={(event) => setParticipantSearch(event.target.value)}
                  placeholder={t("teamsAssignment.searchParticipantsPlaceholder")}
                  disabled={isAddingParticipants || addableSessionParticipants.length === 0}
                />
              </label>

              {sessionParticipantsStatus === "loading" ? (
                <div className="status-panel" style={{ marginTop: "1rem" }}>
                  {t("session.detail.participants.loading")}
                </div>
              ) : null}

              {sessionParticipantsStatus === "error" ? (
                <div className="status-panel status-panel--error" style={{ marginTop: "1rem" }}>
                  {t("errors.participants.requestFailed")}
                </div>
              ) : null}

              {sessionParticipantsStatus !== "loading" && addableSessionParticipants.length === 0 ? (
                <div className="status-panel" style={{ marginTop: "1rem" }}>
                  {remainingSlots === 0
                    ? t("eventJoin.full")
                    : t("teamsAssignment.noSessionParticipantsToAdd")}
                </div>
              ) : null}

              {addableSessionParticipants.length > 0 && visibleSessionParticipants.length === 0 ? (
                <div className="status-panel" style={{ marginTop: "1rem" }}>
                  {t("teamsAssignment.noSearchResults")}
                </div>
              ) : null}

              {visibleSessionParticipants.length > 0 && isParticipantListCollapsed ? (
                <div className="status-panel" style={{ marginTop: "1rem" }}>
                  {t("teamsAssignment.collapsedParticipants", { count: visibleSessionParticipants.length })}
                </div>
              ) : null}

              {visibleSessionParticipants.length > 0 && !isParticipantListCollapsed ? (
                <div
                  style={{
                    marginTop: "1rem",
                    border: "1px solid var(--color-border)",
                    borderRadius: "8px",
                    overflow: "hidden",
                    background: "#ffffff",
                    maxHeight: "240px",
                    overflowY: "auto",
                  }}
                >
                  {visibleSessionParticipants.map((participant) => {
                    const userId = participant.userId;
                    const isSelected = selectedParticipantIds.includes(userId);
                    const isDisabled = remainingSlots === 0
                      || (!isSelected && remainingSlots !== null && selectedParticipantIds.length >= remainingSlots);

                    return (
                      <label
                        key={userId}
                        style={{
                          display: "grid",
                          gridTemplateColumns: "20px minmax(0, 1fr)",
                          alignItems: "center",
                          gap: "0.75rem",
                          padding: "0.75rem 0.9rem",
                          borderBottom: "1px solid var(--color-border)",
                          cursor: isDisabled ? "not-allowed" : "pointer",
                          opacity: isDisabled && !isSelected ? 0.55 : 1,
                        }}
                      >
                    <input
                      type="checkbox"
                      checked={isSelected}
                      disabled={isDisabled || isAddingParticipants}
                      onChange={() => handleToggleParticipant(userId)}
                    />
                    <span
                      style={{
                        minWidth: 0,
                        overflow: "hidden",
                        textOverflow: "ellipsis",
                        whiteSpace: "nowrap",
                        color: "var(--color-text-strong)",
                        fontWeight: 600,
                      }}
                    >
                      {participant.email || t("participants.noEmail")}
                    </span>
                  </label>
                );
              })}
            </div>
          ) : null}
            </>
          ) : null}
        </div>
      ) : null}

      <div className="event-teams-grid detail-grid--teams">
        {/* Team 1 Column */}
        <div className="panel panel--padded team-assignment-card team-assignment-card--team1">
          <h4 className="section-title" style={{ color: "#2563eb", marginBottom: "0.8rem" }}>
            🟦 {t("teamsAssignment.team1")} ({team1Players.length})
          </h4>
          {team1Players.length === 0 ? (
            <p className="helper-text">{t("teamsAssignment.empty")}</p>
          ) : (
            <ul className="team-assignment-list">
              {team1Players.map((player) => (
                <li key={player.userId} className="toolbar toolbar--between team-assignment-player">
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
        <div className="panel panel--padded team-assignment-card team-assignment-card--team2">
          <h4 className="section-title" style={{ color: "#dc2626", marginBottom: "0.8rem" }}>
            🟥 {t("teamsAssignment.team2")} ({team2Players.length})
          </h4>
          {team2Players.length === 0 ? (
            <p className="helper-text">{t("teamsAssignment.empty")}</p>
          ) : (
            <ul className="team-assignment-list">
              {team2Players.map((player) => (
                <li key={player.userId} className="toolbar toolbar--between team-assignment-player">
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
