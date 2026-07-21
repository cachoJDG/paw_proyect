function SessionStatsTable({ sport, statsList, t }) {
  const isFootball = sport?.toUpperCase() === "FOOTBALL";
  const sortedStatsList = [...statsList].sort((first, second) => {
    const winsDiff = Number(second.stats?.wins ?? 0) - Number(first.stats?.wins ?? 0);
    return winsDiff !== 0
      ? winsDiff
      : Number(second.stats?.winRate ?? 0) - Number(first.stats?.winRate ?? 0);
  });

  function formatWinRate(value) {
    const parsed = Number(value);
    return Number.isFinite(parsed) ? `${parsed.toFixed(1)}%` : "-";
  }

  return (
    <div style={{ overflowX: "auto", marginTop: "1rem" }}>
      <table className="uk-table uk-table-striped" style={{ width: "100%", borderCollapse: "collapse" }}>
        <thead>
          <tr style={{ borderBottom: "2px solid var(--color-border-strong)", textAlign: "left" }}>
            <th style={{ padding: "12px 8px" }}>{t("stats.participant")}</th>
            <th style={{ padding: "12px 8px" }}>{t("stats.wins")}</th>
            <th style={{ padding: "12px 8px" }}>{t("stats.losses")}</th>
            <th style={{ padding: "12px 8px" }}>{t("stats.winRate")}</th>
            <th style={{ padding: "12px 8px" }}>{t("stats.totalMatches")}</th>
            {(isFootball
              ? ["goals", "assists", "minutesPlayed", "yellowCards", "redCards"]
              : ["setsWon", "setsLost", "gamesWon", "gamesLost", "aces", "doubleFaults"]
            ).map((field) => <th key={field} style={{ padding: "12px 8px" }}>{t(`stats.${field}`)}</th>)}
          </tr>
        </thead>
        <tbody>
          {sortedStatsList.map((row) => {
            const fields = isFootball
              ? ["goals", "assists", "minutesPlayed", "yellowCards", "redCards"]
              : ["setsWon", "setsLost", "gamesWon", "gamesLost", "aces", "doubleFaults"];
            return (
              <tr key={row.userId ?? row.userMail} style={{ borderBottom: "1px solid var(--color-border)" }}>
                <td style={{ padding: "12px 8px", fontWeight: "600", color: "var(--color-text-strong)" }}>{row.userMail}</td>
                <td style={{ padding: "12px 8px", fontWeight: "700", color: "var(--color-text-strong)" }}>{row.stats?.wins ?? 0}</td>
                <td style={{ padding: "12px 8px" }}>{row.stats?.losses ?? 0}</td>
                <td style={{ padding: "12px 8px" }}>{formatWinRate(row.stats?.winRate)}</td>
                <td style={{ padding: "12px 8px" }}>{row.stats?.totalMatches ?? 0}</td>
                {fields.map((field) => <td key={field} style={{ padding: "12px 8px" }}>{row.stats?.[field] ?? 0}</td>)}
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}

function SessionStatsPanel({ state, t }) {
  const stats = state.item?.stats ?? [];

  return (
    <section className="panel panel--padded detail-section-card">
      <div className="toolbar toolbar--start">
        <div>
          <h3 className="section-title">{t("legacy.profile.stats.title")}</h3>
          <p className="helper-text">{t("session.detail.description")}</p>
        </div>
      </div>

      {state.status === "loading" ? <div className="status-panel">{t("session.detail.participants.loading")}</div> : null}
      {state.status === "error" ? (
        <div className="status-panel status-panel--error">
          {state.error.message ?? t(state.error.key, state.error.values)}
        </div>
      ) : null}
      {(state.status === "empty" || stats.length === 0) ? <div className="status-panel">{t("stats.noStats")}</div> : null}
      {state.status === "success" && stats.length > 0 ? (
        <SessionStatsTable sport={state.item.sports} statsList={stats} t={t} />
      ) : null}
    </section>
  );
}

export default SessionStatsPanel;
