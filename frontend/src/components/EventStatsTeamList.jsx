// Renders a team's participants and stats for an event as simple rows.
import { Link, useLocation } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { APP_ROUTES } from "../constants/routes";
import { buildInitials, extractUserIdFromLink } from "../data/helpers/users";

function formatCardStatus(cardStatus, t) {
  if (!cardStatus) {
    return "-";
  }

  const normalizedStatus = String(cardStatus).trim().toLowerCase();
  return t(`event.stats.cardStatus.${normalizedStatus}`, { defaultValue: cardStatus });
}

function buildStatRows(stats, t) {
  if (!stats) {
    return [];
  }

  if (stats.type === "football") {
    return [
      { label: t("event.stats.goals"), value: stats.goals },
      { label: t("event.stats.assists"), value: stats.assists },
      { label: t("event.stats.cards"), value: formatCardStatus(stats.cardStatus, t) },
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

function EventStatsTeamList({ title, items, className = "" }) {
  const { t } = useTranslation();
  const location = useLocation();
  const from = location.pathname + location.search;

  return (
    <section className={`panel panel--padded detail-section-card ${className}`.trim()}>
      <h3 className="section-title">{title}</h3>

      {items.length === 0 ? (
        <div className="status-panel">{t("event.detail.teamEmpty")}</div>
      ) : (
        <div className="event-stats-rows">
          {items.map((participant, index) => {
            const userId = extractUserIdFromLink(participant.userLink);
            const stats = buildStatRows(participant.stats, t);

            return (
              <div className="event-stats-row" key={`${participant.email ?? "participant"}-${index}`}>
                <div className="event-stats-row__player">
                  <span className="identity-avatar event-stats-row__avatar" aria-hidden="true">
                    {buildInitials(participant.email)}
                  </span>
                  <div>
                    <span className="event-stats-row__name">
                      {participant.email || t("participants.noEmail")}
                    </span>
                    {userId ? (
                      <Link className="event-stats-row__link" to={APP_ROUTES.userDetail(userId)} state={{ from }}>
                        {t("users.card.viewDetail")}
                      </Link>
                    ) : null}
                  </div>
                </div>

                {stats.length > 0 ? (
                  <div className="event-stats-row__values">
                    {stats.map((stat) => (
                      <span className="event-stats-row__stat" key={stat.label}>
                        <span className="event-stats-row__stat-label">{stat.label}</span>
                        <span className="event-stats-row__stat-value">{String(stat.value ?? "-")}</span>
                      </span>
                    ))}
                  </div>
                ) : null}
              </div>
            );
          })}
        </div>
      )}
    </section>
  );
}

export default EventStatsTeamList;
