import { useTranslation } from "react-i18next";
import { useUserFootballStatsQuery } from "../hooks/useUserFootballStatsQuery";
import { useUserTennisStatsQuery } from "../hooks/useUserTennisStatsQuery";

function StatCard({ title, value }) {
  return (
    <div className="legacy-stat-card">
      <p className="stat-title">{title}</p>
      <p className="stat-value">{value}</p>
    </div>
  );
}

function ProfileStatsTab({ userId, onUnauthorized }) {
  const { t } = useTranslation();

  const footballQuery = useUserFootballStatsQuery({
    userId,
    onUnauthorized,
    enabled: Boolean(userId),
  });

  const tennisQuery = useUserTennisStatsQuery({
    userId,
    onUnauthorized,
    enabled: Boolean(userId),
  });

  const isLoading = footballQuery.status === "loading" || tennisQuery.status === "loading";
  const isError = footballQuery.status === "error" || tennisQuery.status === "error";

  if (isLoading) {
    return <div className="status-panel">{t("settings.loading")}</div>;
  }

  if (isError) {
    const err = footballQuery.error || tennisQuery.error;
    return (
      <div className="status-panel status-panel--error">
        {err?.message ?? t(err?.key ?? "errors.sessions.network", err?.values)}
      </div>
    );
  }

  const footballStats = footballQuery.item;
  const tennisStats = tennisQuery.item;

  const hasFootball = footballStats && footballStats.totalMatches > 0;
  const hasTennis = tennisStats && tennisStats.totalMatches > 0;

  if (!hasFootball && !hasTennis) {
    return (
      <div className="legacy-profile-card">
        <div className="legacy-coming-soon">
          <div className="coming-soon-icon">📊</div>
          <h4>{t("legacy.profile.stats.title")}</h4>
          <p>{t("stats.noStats")}</p>
        </div>
      </div>
    );
  }

  return (
    <div className="legacy-profile-card">
      <div className="legacy-profile-card-header">
        <h3>{t("legacy.profile.stats.title")}</h3>
      </div>

      {hasFootball ? (
        <section style={{ marginBottom: "2rem" }}>
          <div className="legacy-sport-header">
            <h4>⚽ {t("stats.footballStats")}</h4>
          </div>
          <div className="legacy-stats-grid">
            <StatCard title={t("stats.totalMatches")} value={footballStats.totalMatches} />
            <StatCard title={t("stats.winRate")} value={`${footballStats.winRate.toFixed(1)}%`} />
            <StatCard title={t("stats.wins")} value={footballStats.wins} />
            <StatCard title={t("stats.losses")} value={footballStats.losses} />
            <StatCard title={t("stats.goals")} value={footballStats.goals} />
            <StatCard title={t("stats.assists")} value={footballStats.assists} />
            <StatCard title={t("stats.minutesPlayed")} value={footballStats.minutesPlayed} />
            <StatCard title={t("stats.yellowCards")} value={footballStats.yellowCards} />
            <StatCard title={t("stats.redCards")} value={footballStats.redCards} />
          </div>
        </section>
      ) : null}

      {hasTennis ? (
        <section>
          <div className="legacy-sport-header">
            <h4>🎾 {t("stats.tennisStats")}</h4>
          </div>
          <div className="legacy-stats-grid">
            <StatCard title={t("stats.totalMatches")} value={tennisStats.totalMatches} />
            <StatCard title={t("stats.winRate")} value={`${tennisStats.winRate.toFixed(1)}%`} />
            <StatCard title={t("stats.wins")} value={tennisStats.wins} />
            <StatCard title={t("stats.losses")} value={tennisStats.losses} />
            <StatCard title={t("stats.aces")} value={tennisStats.aces} />
            <StatCard title={t("stats.doubleFaults")} value={tennisStats.doubleFaults} />
            <StatCard title={t("stats.gamesWon")} value={tennisStats.gamesWon} />
            <StatCard title={t("stats.gamesLost")} value={tennisStats.gamesLost} />
            <StatCard title={t("stats.setsWon")} value={tennisStats.setsWon} />
            <StatCard title={t("stats.setsLost")} value={tennisStats.setsLost} />
          </div>
        </section>
      ) : null}
    </div>
  );
}

export default ProfileStatsTab;
