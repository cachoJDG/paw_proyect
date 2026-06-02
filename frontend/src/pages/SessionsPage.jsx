import { useCallback } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import SessionCard from "../components/SessionCard";
import { useAuth } from "../hooks/useAuth";
import { useSessionsPage } from "../hooks/useSessionsPage";

function getPageFromSearchParams(searchParams) {
  const rawPage = Number(searchParams.get("page"));
  return Number.isInteger(rawPage) && rawPage > 0 ? rawPage : 1;
}

function getPageFromLink(url) {
  if (!url) return null;

  try {
    const page = Number(new URL(url).searchParams.get("page"));
    return Number.isInteger(page) && page > 0 ? page : null;
  } catch {
    return null;
  }
}

function SessionsPage() {
  const navigate = useNavigate();
  const { logout } = useAuth();
  const [searchParams, setSearchParams] = useSearchParams();
  const page = getPageFromSearchParams(searchParams);

  const handleUnauthorized = useCallback(() => {
    logout();
    navigate("/login", { replace: true, state: { from: "/sessions" } });
  }, [logout, navigate]);

  const handleLogout = useCallback(() => {
    logout();
    navigate("/login", { replace: true });
  }, [logout, navigate]);

  const { status, items, links, totalCount, error } = useSessionsPage({
    page,
    onUnauthorized: handleUnauthorized,
  });

  function goToPage(nextPage) {
    if (!nextPage || nextPage === page) return;
    setSearchParams({ page: String(nextPage) });
  }

  function goToLink(rel) {
    goToPage(getPageFromLink(links[rel]));
  }

  return (
    <section className="page">
      <div className="page__hero">
        <div>
          <h1 className="page__title">Sesiones</h1>
          <p className="page__description">
            Primera pantalla de la SPA consumiendo `GET /api/sessions` con paginacion real.
          </p>
        </div>

        <div className="actions">
          <button className="button-secondary" type="button" onClick={handleLogout}>
            Cerrar sesion
          </button>
        </div>
      </div>

      <div className="panel panel--padded">
        <div className="toolbar">
          <div className="inline-meta">
            <span className="tag">Pagina {page}</span>
            {totalCount !== null ? <span className="tag">Total {totalCount}</span> : null}
            <span className="tag">Endpoint /api/sessions</span>
          </div>
          <p className="helper-text">Base preparada para sumar mas modulos y rutas.</p>
        </div>
      </div>

      <div className="panel panel--padded">
        {status === "loading" ? (
          <div className="status-panel">Cargando sesiones desde la API...</div>
        ) : null}

        {status === "error" ? (
          <div className="status-panel status-panel--error">{error}</div>
        ) : null}

        {status === "empty" ? (
          <div className="status-panel">No hay sesiones disponibles para mostrar.</div>
        ) : null}

        {status === "success" ? (
          <div className="sessions-grid">
            {items.map((session) => (
              <SessionCard key={session.id ?? session.links?.self} session={session} />
            ))}
          </div>
        ) : null}

        <div className="pager pager--spaced">
          <div className="actions">
            <button
              className="button-secondary"
              type="button"
              onClick={() => goToLink("prev")}
              disabled={!links.prev}
            >
              Anterior
            </button>
            <button
              className="button-secondary"
              type="button"
              onClick={() => goToLink("next")}
              disabled={!links.next}
            >
              Siguiente
            </button>
          </div>

          <div className="inline-meta">
            <button
              className="button-secondary"
              type="button"
              onClick={() => goToLink("first")}
              disabled={!links.first}
            >
              Primera
            </button>
            <button
              className="button-secondary"
              type="button"
              onClick={() => goToLink("last")}
              disabled={!links.last}
            >
              Ultima
            </button>
          </div>
        </div>
      </div>
    </section>
  );
}

export default SessionsPage;
