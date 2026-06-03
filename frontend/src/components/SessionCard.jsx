import { Link, useLocation } from "react-router-dom";

function formatPrivacy(isPrivate) {
  return isPrivate ? "Privada" : "Publica";
}

function SessionCard({ session }) {
  const location = useLocation();

  return (
    <article className="session-card">
      <div className="session-card__header">
        <div>
          <h2 className="session-card__title">{session.groupName || "Sesion sin nombre"}</h2>
          <p className="session-card__description">{session.description || "Sin descripcion"}</p>
        </div>
        <span className="tag">{session.sport || "Sin deporte"}</span>
      </div>

      <div className="session-card__meta">
        <div className="stat">
          <span className="stat__label">Ubicacion</span>
          <span className="stat__value">{session.location || "Sin ubicacion"}</span>
        </div>
        <div className="stat">
          <span className="stat__label">Jugadores</span>
          <span className="stat__value">
            {session.currentPlayers ?? 0} / {session.maxPlayers ?? "-"}
          </span>
        </div>
        <div className="stat">
          <span className="stat__label">Visibilidad</span>
          <span className="stat__value">{formatPrivacy(session.private)}</span>
        </div>
        <div className="stat">
          <span className="stat__label">ID</span>
          <span className="stat__value">#{session.id}</span>
        </div>
      </div>

      <div className="actions">
        <Link
          className="button-secondary button-link"
          to={`/sessions/${session.id}`}
          state={{ from: `${location.pathname}${location.search}` }}
        >
          Ver detalle
        </Link>
      </div>
    </article>
  );
}

export default SessionCard;
