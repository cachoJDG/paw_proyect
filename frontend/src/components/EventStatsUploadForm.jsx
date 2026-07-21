// Form for uploading player statistics and finishing an event.
import { useState, useEffect } from "react";
import { useTranslation } from "react-i18next";
import ConfirmDialog from "./ConfirmDialog";
import { extractUserIdFromLink } from "../data/helpers/users";
import { useFinishEventMutation } from "../hooks/useFinishEventMutation";
import { useModalDismiss } from "../hooks/useModalDismiss";
import { useUploadEventStatsMutation } from "../hooks/useUploadEventStatsMutation";

function extractUserId(linkOrId) {
  if (!linkOrId) return null;
  return extractUserIdFromLink(linkOrId) ?? String(linkOrId);
}

function EventStatsUploadForm({ eventId, eventDetailItem, sport, hasFinished, onSuccess, onCancel }) {
  const { t } = useTranslation();
  const finishEventMutation = useFinishEventMutation();
  const uploadStatsMutation = useUploadEventStatsMutation();

  const [playerStats, setPlayerStats] = useState({});
  const [successMessage, setSuccessMessage] = useState(false);
  const [errorMessage, setErrorMessage] = useState(null);
  const [isTennisTieModalOpen, setIsTennisTieModalOpen] = useState(false);
  const tennisTieModalRef = useModalDismiss(
    isTennisTieModalOpen,
    () => setIsTennisTieModalOpen(false),
  );

  const team1Players = (eventDetailItem?.team1 || []).map((p) => ({ ...p, team: 1 }));
  const team2Players = (eventDetailItem?.team2 || []).map((p) => ({ ...p, team: 2 }));
  const allPlayers = [...team1Players, ...team2Players];

  // Initialize stats state when players or sport change
  useEffect(() => {
    const initial = {};
    allPlayers.forEach((p) => {
      const uid = extractUserId(p.userLink || p.user);
      if (uid) {
        if (sport?.toUpperCase() === "FOOTBALL") {
          initial[uid] = {
            goals: p.stats?.goals ?? 0,
            assists: p.stats?.assists ?? 0,
            cardStatus: p.stats?.cardStatus ?? "none",
            minutesPlayed: p.stats?.minutesPlayed ?? 90,
          };
        } else {
          initial[uid] = {
            set1GamesWon: p.stats?.set1GamesWon ?? 0,
            set2GamesWon: p.stats?.set2GamesWon ?? 0,
            set3GamesWon: p.stats?.set3GamesWon ?? 0,
            set4GamesWon: p.stats?.set4GamesWon ?? 0,
            set5GamesWon: p.stats?.set5GamesWon ?? 0,
            aces: p.stats?.aces ?? 0,
            doubleFaults: p.stats?.doubleFaults ?? 0,
          };
        }
      }
    });
    setPlayerStats(initial);
  }, [eventDetailItem, sport]);

  if (team1Players.length === 0 || team2Players.length === 0) {
    return (
      <section className="panel panel--padded detail-section-card status-panel--error" style={{ borderStyle: "solid", borderColor: "rgba(214, 48, 49, 0.28)", background: "var(--color-danger-bg)", color: "var(--color-danger)" }}>
        <h3 className="section-title">{t("event.statsUpload.titleFinish")}</h3>
        <p style={{ margin: 0, fontWeight: 600 }}>{t("event.statsUpload.invalidWarning")}</p>
      </section>
    );
  }

  function handleStatChange(userId, field, value) {
    setPlayerStats((prev) => ({
      ...prev,
      [userId]: {
        ...prev[userId],
        [field]: value,
      },
    }));
  }

  function resolveFootballWinner(statsList) {
    const goalsByTeam = statsList.reduce((acc, stat) => ({
      ...acc,
      [stat.team]: (acc[stat.team] ?? 0) + Number(stat.goals || 0),
    }), {});

    if ((goalsByTeam[1] ?? 0) === (goalsByTeam[2] ?? 0)) return 0;
    return (goalsByTeam[1] ?? 0) > (goalsByTeam[2] ?? 0) ? 1 : 2;
  }

  function resolveTennisWinner(statsList) {
    const setFields = ["set1GamesWon", "set2GamesWon", "set3GamesWon", "set4GamesWon", "set5GamesWon"];
    const wonSets = { 1: 0, 2: 0 };

    setFields.forEach((field) => {
      const team1Games = statsList
        .filter((stat) => stat.team === 1)
        .reduce((total, stat) => total + Number(stat[field] || 0), 0);
      const team2Games = statsList
        .filter((stat) => stat.team === 2)
        .reduce((total, stat) => total + Number(stat[field] || 0), 0);

      if (team1Games > team2Games) wonSets[1] += 1;
      if (team2Games > team1Games) wonSets[2] += 1;
    });

    if (wonSets[1] !== wonSets[2]) return wonSets[1] > wonSets[2] ? 1 : 2;
    return 0;
  }

  function resolveWinningTeam(statsList) {
    return sport?.toUpperCase() === "FOOTBALL"
      ? resolveFootballWinner(statsList)
      : resolveTennisWinner(statsList);
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSuccessMessage(false);
    setErrorMessage(null);

    try {
      const statsList = allPlayers
        .map((p) => {
          const uid = extractUserId(p.userLink || p.user);
          const stats = playerStats[uid];
          if (!uid || !stats) return null;

          if (sport?.toUpperCase() === "FOOTBALL") {
            return {
              userId: uid,
              team: p.team,
              goals: Number(stats.goals),
              assists: Number(stats.assists),
              cardStatus: stats.cardStatus,
              minutesPlayed: Number(stats.minutesPlayed),
            };
          } else {
            return {
              userId: uid,
              team: p.team,
              set1GamesWon: Number(stats.set1GamesWon),
              set2GamesWon: Number(stats.set2GamesWon),
              set3GamesWon: Number(stats.set3GamesWon),
              set4GamesWon: Number(stats.set4GamesWon),
              set5GamesWon: Number(stats.set5GamesWon),
              aces: Number(stats.aces),
              doubleFaults: Number(stats.doubleFaults),
            };
          }
        })
        .filter(Boolean);

      const winningTeam = resolveWinningTeam(statsList);
      if (sport?.toUpperCase() === "TENNIS" && winningTeam === 0) {
        setIsTennisTieModalOpen(true);
        return;
      }

      // Validate the result before finishing the event, so an invalid tennis
      // score cannot leave the event finished without its statistics.
      if (!hasFinished) {
        await finishEventMutation.mutateAsync(Number(eventId));
      }

      const payload = {
        winTeam: winningTeam,
        stats: statsList,
      };

      await uploadStatsMutation.mutateAsync({
        eventId: Number(eventId),
        sport,
        payload,
      });

      setSuccessMessage(true);
      onSuccess?.();
    } catch (err) {
      setErrorMessage(err?.message ?? (err?.key ? t(err.key, err.values) : t("errors.events.network")));
    }
  }

  const isPending = finishEventMutation.isPending || uploadStatsMutation.isPending;

  return (
    <section className="panel panel--padded detail-section-card">
      <h3 className="section-title">
        {hasFinished ? t("event.statsUpload.titleUploadOnly") : t("event.statsUpload.titleFinish")}
      </h3>

      {successMessage ? (
        <div className="status-panel" style={{ marginBottom: "1rem" }}>
          {t("event.statsUpload.success")}
        </div>
      ) : null}

      {errorMessage ? (
        <div className="status-panel status-panel--error" role="alert" style={{ marginBottom: "1rem" }}>
          {errorMessage}
        </div>
      ) : null}

      <form onSubmit={handleSubmit}>
        {/* Player stats inputs */}
        <div style={{ display: "grid", gap: "1.5rem", marginBottom: "1.5rem" }}>
          {/* Team 1 Section */}
          <div className="panel panel--padded team-assignment-card team-assignment-card--team1">
            <h4 className="section-title" style={{ color: "#2563eb", marginBottom: "1rem" }}>
              🟦 {t("teamsAssignment.team1")}
            </h4>
            <div style={{ display: "grid", gap: "1rem" }}>
              {team1Players.map((player) => {
                const uid = extractUserId(player.userLink || player.user);
                const stats = playerStats[uid] || {};
                return (
                  <div key={uid} className="participant-card" style={{ display: "flex", flexDirection: "column", alignItems: "stretch", gap: "0.75rem" }}>
                    <div style={{ fontWeight: 600 }}>{player.email}</div>
                    {sport?.toUpperCase() === "FOOTBALL" ? (
                      <div className="event-stats-inline">
                        <label className="field">
                          <span className="field__label">{t("event.stats.goals")}</span>
                          <input
                            type="number"
                            min="0"
                            value={stats.goals ?? 0}
                            onChange={(e) => handleStatChange(uid, "goals", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.assists")}</span>
                          <input
                            type="number"
                            min="0"
                            value={stats.assists ?? 0}
                            onChange={(e) => handleStatChange(uid, "assists", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.cards")}</span>
                          <select
                            value={stats.cardStatus ?? "none"}
                            onChange={(e) => handleStatChange(uid, "cardStatus", e.target.value)}
                            disabled={isPending}
                            style={{ padding: "0.5rem", borderRadius: "8px", border: "1px solid var(--color-border)" }}
                          >
                            <option value="none">{t("event.stats.cardStatus.none")}</option>
                            <option value="yellow">Yellow</option>
                            <option value="red">Red</option>
                          </select>
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.minutes")}</span>
                          <input
                            type="number"
                            min="0"
                            value={stats.minutesPlayed ?? 90}
                            onChange={(e) => handleStatChange(uid, "minutesPlayed", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                      </div>
                    ) : (
                      <div className="event-stats-inline" style={{ gridTemplateColumns: "repeat(auto-fit, minmax(80px, 1fr))" }}>
                        <label className="field">
                          <span className="field__label">{t("event.stats.set1")}</span>
                          <input
                            type="number"
                            min="0"
                            max="7"
                            value={stats.set1GamesWon ?? 0}
                            onChange={(e) => handleStatChange(uid, "set1GamesWon", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.set2")}</span>
                          <input
                            type="number"
                            min="0"
                            max="7"
                            value={stats.set2GamesWon ?? 0}
                            onChange={(e) => handleStatChange(uid, "set2GamesWon", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.set3")}</span>
                          <input
                            type="number"
                            min="0"
                            max="7"
                            value={stats.set3GamesWon ?? 0}
                            onChange={(e) => handleStatChange(uid, "set3GamesWon", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.set4")}</span>
                          <input
                            type="number"
                            min="0"
                            max="7"
                            value={stats.set4GamesWon ?? 0}
                            onChange={(e) => handleStatChange(uid, "set4GamesWon", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.set5")}</span>
                          <input
                            type="number"
                            min="0"
                            max="7"
                            value={stats.set5GamesWon ?? 0}
                            onChange={(e) => handleStatChange(uid, "set5GamesWon", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.aces")}</span>
                          <input
                            type="number"
                            min="0"
                            value={stats.aces ?? 0}
                            onChange={(e) => handleStatChange(uid, "aces", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.doubleFaults")}</span>
                          <input
                            type="number"
                            min="0"
                            value={stats.doubleFaults ?? 0}
                            onChange={(e) => handleStatChange(uid, "doubleFaults", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          </div>

          {/* Team 2 Section */}
          <div className="panel panel--padded team-assignment-card team-assignment-card--team2">
            <h4 className="section-title" style={{ color: "#dc2626", marginBottom: "1rem" }}>
              🟥 {t("teamsAssignment.team2")}
            </h4>
            <div style={{ display: "grid", gap: "1rem" }}>
              {team2Players.map((player) => {
                const uid = extractUserId(player.userLink || player.user);
                const stats = playerStats[uid] || {};
                return (
                  <div key={uid} className="participant-card" style={{ display: "flex", flexDirection: "column", alignItems: "stretch", gap: "0.75rem" }}>
                    <div style={{ fontWeight: 600 }}>{player.email}</div>
                    {sport?.toUpperCase() === "FOOTBALL" ? (
                      <div className="event-stats-inline">
                        <label className="field">
                          <span className="field__label">{t("event.stats.goals")}</span>
                          <input
                            type="number"
                            min="0"
                            value={stats.goals ?? 0}
                            onChange={(e) => handleStatChange(uid, "goals", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.assists")}</span>
                          <input
                            type="number"
                            min="0"
                            value={stats.assists ?? 0}
                            onChange={(e) => handleStatChange(uid, "assists", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.cards")}</span>
                          <select
                            value={stats.cardStatus ?? "none"}
                            onChange={(e) => handleStatChange(uid, "cardStatus", e.target.value)}
                            disabled={isPending}
                            style={{ padding: "0.5rem", borderRadius: "8px", border: "1px solid var(--color-border)" }}
                          >
                            <option value="none">{t("event.stats.cardStatus.none")}</option>
                            <option value="yellow">Yellow</option>
                            <option value="red">Red</option>
                          </select>
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.minutes")}</span>
                          <input
                            type="number"
                            min="0"
                            value={stats.minutesPlayed ?? 90}
                            onChange={(e) => handleStatChange(uid, "minutesPlayed", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                      </div>
                    ) : (
                      <div className="event-stats-inline" style={{ gridTemplateColumns: "repeat(auto-fit, minmax(80px, 1fr))" }}>
                        <label className="field">
                          <span className="field__label">{t("event.stats.set1")}</span>
                          <input
                            type="number"
                            min="0"
                            max="7"
                            value={stats.set1GamesWon ?? 0}
                            onChange={(e) => handleStatChange(uid, "set1GamesWon", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.set2")}</span>
                          <input
                            type="number"
                            min="0"
                            max="7"
                            value={stats.set2GamesWon ?? 0}
                            onChange={(e) => handleStatChange(uid, "set2GamesWon", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.set3")}</span>
                          <input
                            type="number"
                            min="0"
                            max="7"
                            value={stats.set3GamesWon ?? 0}
                            onChange={(e) => handleStatChange(uid, "set3GamesWon", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.set4")}</span>
                          <input
                            type="number"
                            min="0"
                            max="7"
                            value={stats.set4GamesWon ?? 0}
                            onChange={(e) => handleStatChange(uid, "set4GamesWon", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.set5")}</span>
                          <input
                            type="number"
                            min="0"
                            max="7"
                            value={stats.set5GamesWon ?? 0}
                            onChange={(e) => handleStatChange(uid, "set5GamesWon", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.aces")}</span>
                          <input
                            type="number"
                            min="0"
                            value={stats.aces ?? 0}
                            onChange={(e) => handleStatChange(uid, "aces", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                        <label className="field">
                          <span className="field__label">{t("event.stats.doubleFaults")}</span>
                          <input
                            type="number"
                            min="0"
                            value={stats.doubleFaults ?? 0}
                            onChange={(e) => handleStatChange(uid, "doubleFaults", e.target.value)}
                            disabled={isPending}
                          />
                        </label>
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          </div>
        </div>

        <div className="actions">
          <button className="button-primary" type="submit" disabled={isPending}>
            {isPending
              ? t("event.statsUpload.submitLoading")
              : hasFinished
              ? t("event.statsUpload.submitOnly")
              : t("event.statsUpload.submitFinish")}
          </button>
          {onCancel ? (
            <button className="button-secondary" type="button" onClick={onCancel} disabled={isPending}>
              {t("event.statsUpload.cancelEdit")}
            </button>
          ) : null}
        </div>
      </form>

      <ConfirmDialog
        isOpen={isTennisTieModalOpen}
        modalRef={tennisTieModalRef}
        title={t("event.statsUpload.tennisTieTitle")}
        description={t("event.statsUpload.tennisTieWarning")}
        confirmLabel={t("event.statsUpload.tennisTieAction")}
        onConfirm={() => setIsTennisTieModalOpen(false)}
        onCancel={() => setIsTennisTieModalOpen(false)}
      />
    </section>
  );
}

export default EventStatsUploadForm;
