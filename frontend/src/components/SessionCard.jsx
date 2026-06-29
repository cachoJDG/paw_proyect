// Shows a compact session summary card.
import { Link, useLocation } from "react-router-dom";
import { useTranslation } from "react-i18next";
import RawImage from "./RawImage";
import { APP_ROUTES } from "../constants/routes";
import { extractPositiveIntegerFromLink } from "../data/helpers/links";
import { getSportTheme } from "../constants/sportTheme";

function SessionCard({ session }) {
  const { t } = useTranslation();
  const location = useLocation();
  const theme = getSportTheme(session.sport);
  const sportLabel = session.sport
    ? t(`sports.${session.sport}`, { defaultValue: session.sport })
    : t("session.card.noSport");

  return (
    <Link
      className={`market-card market-card--link ${theme.modifier}`}
      to={APP_ROUTES.sessionDetail(session.id)}
      state={{ from: `${location.pathname}${location.search}` }}
    >
      <div className="market-card__cover">
        <RawImage
          imageId={extractPositiveIntegerFromLink(session.links?.image)}
          alt={session.groupName}
          className="market-card__cover-image"
          fallback={<span className="market-card__cover-glyph" aria-hidden="true">{theme.glyph}</span>}
        />
        <span className="market-card__badge">{sportLabel}</span>
        <span className="market-card__pill">
          {session.private ? t("session.visibility.private") : t("session.visibility.public")}
        </span>
      </div>

      <div className="market-card__body">
        <h2 className="market-card__title">{session.groupName || t("session.card.unnamed")}</h2>
        <p className="market-card__description">{session.description || t("session.card.noDescription")}</p>

        <ul className="market-card__meta">
          <li className="market-card__meta-item">
            <span className="market-card__meta-icon" aria-hidden="true">📍</span>
            <span className="market-card__meta-text">{session.location || t("session.card.noLocation")}</span>
          </li>
          <li className="market-card__meta-item">
            <span className="market-card__meta-icon" aria-hidden="true">👥</span>
            <span className="market-card__meta-text">
              {session.currentPlayers ?? 0} / {session.maxPlayers ?? "-"}
            </span>
          </li>
        </ul>
      </div>

      <div className="market-card__footer">
        <span className="market-card__cta">{t("session.card.detail")}</span>
        <span className="market-card__cta-arrow" aria-hidden="true">→</span>
      </div>
    </Link>
  );
}

export default SessionCard;
