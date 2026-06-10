// Renders a team's participants and stats for an event.
import { useTranslation } from "react-i18next";

function buildStatRows(stats, t) {
  if (!stats) {
    return [];
  }

  if (stats.type === "football") {
    return [
      { label: t("event.stats.goals"), value: stats.goals },
      { label: t("event.stats.assists"), value: stats.assists },
      { label: t("event.stats.cards"), value: stats.cardStatus },
      { label: t("event.stats.minutes"), value: stats.minutesPlayed },
    ];
  }

  return [
    { label: t("event.stats.set1"), value: stats.set1GamesWon },
    { label: t("event.stats.set2"), value: stats.set2GamesWon },
    { label: t("event.stats.set3"), value: stats.set3GamesWon },
    { label: t("event.stats.set4"), value: stats.set4GamesWon },
    { label: t("event.stats.set5"), value: stats.set5GamesWon },
    { label: t("event.stats.aces"), value: stats.aces },
    { label: t("event.stats.doubleFaults"), value: stats.doubleFaults },
  ];
}

function EventStatsTeamList({ title, items }) {
  const { t } = useTranslation();

  return (
    <section className="panel panel--padded">
      <h3 className="section-title">{title}</h3>

      {items.length === 0 ? (
        <div className="status-panel">{t("event.detail.teamEmpty")}</div>
      ) : (
        <div className="participants-list">
          {items.map((participant, index) => (
            <article className="participant-card" key={`${participant.email ?? "participant"}-${index}`}>
              <div className="participant-card__main">
                <h4 className="participant-card__title">{participant.email || t("participants.noEmail")}</h4>
                <p className="participant-card__subtitle">
                  {participant.userLink || t("event.detail.userLinkUnavailable")}
                </p>
              </div>

              <div className="event-stats-inline">
                {buildStatRows(participant.stats, t).map((stat) => (
                  <div className="stat" key={stat.label}>
                    <span className="stat__label">{stat.label}</span>
                    <span className="stat__value">{String(stat.value)}</span>
                  </div>
                ))}
              </div>
            </article>
          ))}
        </div>
      )}
    </section>
  );
}

export default EventStatsTeamList;
