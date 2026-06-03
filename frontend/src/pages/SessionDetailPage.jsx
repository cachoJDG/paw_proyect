import { useCallback } from "react";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import ParticipantsList from "../components/ParticipantsList";
import { useAuth } from "../hooks/useAuth";
import { useSessionDetail } from "../hooks/useSessionDetail";
import { useSessionParticipants } from "../hooks/useSessionParticipants";

function formatPrivacy(isPrivate) {
  return isPrivate ? "Privada" : "Publica";
}

function buildCreatorLabel(creator) {
  if (!creator) return "No disponible";

  try {
    const pathname = new URL(creator).pathname;
    const parts = pathname.split("/").filter(Boolean);
    return parts.at(-1) ?? creator;
  } catch {
    return creator;
  }
}

function SessionDetailPage() {
  const { sessionId } = useParams();
  const navigate = useNavigate();
  const location = useLocation();
  const { logout } = useAuth();

  const backTo = location.state?.from ?? "/sessions";

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate("/login", { replace: true, state: { from: `/sessions/${sessionId}` } });
  }, [logout, navigate, sessionId]);

  const { status, item, error } = useSessionDetail({
    sessionId,
    onUnauthorized: handleUnauthorized,
  });
  const participantsState = useSessionParticipants({ sessionId });

  return (
    <section className="page">
      <div className="page__hero">
        <div>
          <div className="page__eyebrow">
            <Link className="back-link" to={backTo}>
              Volver a sesiones
            </Link>
          </div>
          <h1 className="page__title">Detalle de sesion</h1>
          <p className="page__description">
            Vista preparada para crecer con participantes, eventos y acciones del modulo.
          </p>
        </div>
      </div>

      {status === "loading" ? <div className="status-panel">Cargando detalle de la sesion...</div> : null}

      {status === "error" ? <div className="status-panel status-panel--error">{error}</div> : null}

      {status === "not_found" ? <div className="status-panel">{error}</div> : null}

      {status === "success" && item ? (
        <>
          <div className="panel panel--padded detail-hero">
            <div className="detail-hero__main">
              <div className="inline-meta">
                <span className="tag">#{item.id}</span>
                <span className="tag">{item.sport || "Sin deporte"}</span>
                <span className="tag">{formatPrivacy(item.private)}</span>
              </div>
              <h2 className="detail-title">{item.groupName || "Sesion sin nombre"}</h2>
              <p className="detail-description">{item.description || "Sin descripcion"}</p>
            </div>

            <div className="detail-actions">
              {item.links?.participants ? (
                <a className="button-secondary button-link" href={item.links.participants} target="_blank" rel="noreferrer">
                  Ver participantes API
                </a>
              ) : null}
              {item.links?.events ? (
                <a className="button-secondary button-link" href={item.links.events} target="_blank" rel="noreferrer">
                  Ver eventos API
                </a>
              ) : null}
            </div>
          </div>

          <div className="detail-grid">
            <section className="panel panel--padded">
              <h3 className="section-title">Resumen</h3>
              <div className="detail-stats-grid">
                <div className="stat">
                  <span className="stat__label">Ubicacion</span>
                  <span className="stat__value">{item.location || "Sin ubicacion"}</span>
                </div>
                <div className="stat">
                  <span className="stat__label">Jugadores</span>
                  <span className="stat__value">
                    {item.currentPlayers ?? 0} / {item.maxPlayers ?? "-"}
                  </span>
                </div>
                <div className="stat">
                  <span className="stat__label">Fecha de creacion</span>
                  <span className="stat__value">{item.dateCreated || "No disponible"}</span>
                </div>
                <div className="stat">
                  <span className="stat__label">Creador</span>
                  <span className="stat__value">{buildCreatorLabel(item.creator)}</span>
                </div>
              </div>
            </section>

            <section className="panel panel--padded">
              <h3 className="section-title">Links de la API</h3>
              <div className="api-links-list">
                {Object.entries(item.links ?? {}).map(([rel, href]) => (
                  <a key={rel} className="api-link-row" href={href} target="_blank" rel="noreferrer">
                    <span className="api-link-row__label">{rel}</span>
                    <span className="api-link-row__value">{href}</span>
                  </a>
                ))}
              </div>
            </section>
          </div>

          <section className="panel panel--padded">
            <div className="toolbar toolbar--start">
              <div>
                <h3 className="section-title">Participantes</h3>
                <p className="helper-text">
                  Se muestran participantes con estado `ACCEPTED` porque hoy es el flujo estable del backend.
                </p>
              </div>
            </div>

            {participantsState.status === "loading" ? (
              <div className="status-panel">Cargando participantes...</div>
            ) : null}

            {participantsState.status === "error" ? (
              <div className="status-panel status-panel--error">{participantsState.error}</div>
            ) : null}

            {participantsState.status === "empty" ? (
              <div className="status-panel">Esta sesion todavia no tiene participantes aceptados.</div>
            ) : null}

            {participantsState.status === "success" ? (
              <ParticipantsList participants={participantsState.items} />
            ) : null}
          </section>
        </>
      ) : null}
    </section>
  );
}

export default SessionDetailPage;
