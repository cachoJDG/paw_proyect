// Shows a compact event summary card.
import { Link, useLocation } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { APP_ROUTES } from "../constants/routes";
import { getSportTheme } from "../constants/sportTheme";

function formatScore(score, t) {
  if (!score?.summary) {
    return t("event.card.noScore");
  }

  return score.summary;
}

function EventCard({ event, activeSessionId }) {
  const { t } = useTranslation();
  const location = useLocation();
  const from = `${location.pathname}${location.search}`;
  const theme = getSportTheme(event.sport);
  const sportLabel = event.sport
    ? t(`sports.${event.sport}`, { defaultValue: event.sport })
    : t("sports.unknown");
  const schedule = `${event.date || t("event.card.notAvailable")}${event.time ? `, ${event.time}` : ""}`;

  return (
    <Link
      className={`market-card market-card--link ${theme.modifier}`}
      to={APP_ROUTES.eventDetail(event.id)}
      state={{ from, eventSummary: event }}
    >
      <div className="market-card__cover">
        <span className="market-card__cover-glyph" aria-hidden="true">{theme.glyph}</span>
        <span className="market-card__badge">{sportLabel}</span>
        <span className="market-card__pill">
          {event.hasStatistics ? t("event.card.statsReady") : t("event.card.statsPending")}
        </span>
      </div>

      <div className="market-card__body">
        <h2 className="market-card__title">{t("event.card.title", { id: event.id ?? "-" })}</h2>
        <p className="market-card__description">{schedule}</p>

        <ul className="market-card__meta">
          <li className="market-card__meta-item">
            <span className="market-card__meta-icon" aria-hidden="true">📍</span>
            <span className="market-card__meta-text">{event.location || t("event.card.notAvailable")}</span>
          </li>
          <li className="market-card__meta-item">
            <span className="market-card__meta-icon" aria-hidden="true">👥</span>
            <span className="market-card__meta-text">
              {event.participantsJoined ?? 0} / {event.participantsLimit ?? "-"}
            </span>
          </li>
          <li className="market-card__meta-item">
            <span className="market-card__meta-icon" aria-hidden="true">🏆</span>
            <span className="market-card__meta-text">{formatScore(event.score, t)}</span>
          </li>
          {activeSessionId ? (
            <li className="market-card__meta-item">
              <span className="market-card__meta-icon" aria-hidden="true">🔗</span>
              <span className="market-card__meta-text">#{activeSessionId}</span>
            </li>
          ) : null}
        </ul>
      </div>

      <div className="market-card__footer">
        <span className="market-card__cta">{t("event.card.detail")}</span>
        <span className="market-card__cta-arrow" aria-hidden="true">→</span>
      </div>
    </Link>
  );
}

export default EventCard;
