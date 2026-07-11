// Renders a team's participants and stats for an event.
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
        <div className="participants-list">
          {items.map((participant, index) => {
            const userId = extractUserIdFromLink(participant.userLink);

            return (
            <article className="participant-card" key={`${participant.email ?? "participant"}-${index}`}>
              <div className="participant-card__identity">
                <span className="identity-avatar participant-card__avatar" aria-hidden="true">
                  {buildInitials(participant.email)}
                </span>
                <div className="participant-card__main">
                  <h4 className="participant-card__title">{participant.email || t("participants.noEmail")}</h4>
                  <p className="participant-card__subtitle">
                    {userId ? (
                      <Link className="back-link" to={APP_ROUTES.userDetail(userId)} state={{ from }}>
                        {t("users.card.viewDetail")}
                      </Link>
                    ) : (
                      participant.userLink || t("event.detail.userLinkUnavailable")
                    )}
                  </p>
                </div>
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
          );
        })}
        </div>
      )}
    </section>
  );
}

export default EventStatsTeamList;
