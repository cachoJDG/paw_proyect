// Shows a compact event summary card.
import { Link, useLocation } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { APP_ROUTES } from "../constants/routes";
import EventJoinButton from "./EventJoinButton";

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
  const isFull = event.participantsJoined !== null
    && event.participantsLimit !== null
    && event.participantsJoined >= event.participantsLimit;

  return (
    <article className="session-card">
      <div className="session-card__header">
        <div>
          <h2 className="session-card__title">{t("event.card.title", { id: event.id ?? "-" })}</h2>
          <p className="session-card__description">
            {event.date || t("event.card.notAvailable")}
            {event.time ? `, ${event.time}` : ""}
          </p>
        </div>
        <span className="tag">
          {event.sport ? t(`sports.${event.sport}`, { defaultValue: event.sport }) : t("sports.unknown")}
        </span>
      </div>

      <div className="session-card__meta">
        {activeSessionId ? (
          <div className="stat">
            <span className="stat__label">{t("event.card.session")}</span>
            <span className="stat__value">#{activeSessionId}</span>
          </div>
        ) : null}
        <div className="stat">
          <span className="stat__label">{t("event.card.location")}</span>
          <span className="stat__value">{event.location || t("event.card.notAvailable")}</span>
        </div>
        <div className="stat">
          <span className="stat__label">{t("event.card.participants")}</span>
          <span className="stat__value">
            {event.participantsJoined ?? 0} / {event.participantsLimit ?? "-"}
          </span>
        </div>
        <div className="stat">
          <span className="stat__label">{t("event.card.score")}</span>
          <span className="stat__value">{formatScore(event.score, t)}</span>
        </div>
        <div className="stat">
          <span className="stat__label">{t("event.card.stats")}</span>
          <span className="stat__value">
            {event.hasStatistics ? t("event.card.statsReady") : t("event.card.statsPending")}
          </span>
        </div>
      </div>

      <div className="actions">
        <EventJoinButton eventId={event.id} fallbackRoute={from} isFull={isFull} />
        <Link
          className="button-secondary button-link"
          to={APP_ROUTES.eventDetail(event.id)}
          state={{ from, eventSummary: event }}
        >
          {t("event.card.detail")}
        </Link>
      </div>
    </article>
  );
}

export default EventCard;
