import { useEffect, useState } from "react";
import { fetchSessionsPage } from "./api/sessionsApi";
import {
  buildBasicAuthorization,
  getJwtFromLocalStorage,
} from "./auth/tokenStorage";

function App() {
  const [authMode, setAuthMode] = useState("checking"); // checking | jwt | basic
  const [authError, setAuthError] = useState("");
  const [authorizationHeader, setAuthorizationHeader] = useState("");

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  const [sessionsStatus, setSessionsStatus] = useState("idle"); // idle | loading | ok | empty | error
  const [sessions, setSessions] = useState([]);
  const [page, setPage] = useState(1);
  const [links, setLinks] = useState({});
  const [totalCount, setTotalCount] = useState(null);

  useEffect(() => {
    const jwt = getJwtFromLocalStorage();
    if (jwt) {
      setAuthMode("jwt");
      setAuthorizationHeader(`Bearer ${jwt}`);
      return;
    }

    setAuthMode("basic");
    setAuthorizationHeader("");
  }, []);

  useEffect(() => {
    let active = true;

    const loadSessions = async () => {
      if (!authorizationHeader) return;

      setSessionsStatus("loading");
      setAuthError("");

      try {
        const result = await fetchSessionsPage({
          authorization: authorizationHeader,
          page,
        });

        if (!active) return;

        if (result.savedAccessToken && authMode === "basic") {
          setAuthMode("jwt");
          setAuthorizationHeader(`Bearer ${result.savedAccessToken}`);
        }

        if (result.status === 401 || result.status === 403) {
          setSessions([]);
          setLinks({});
          setTotalCount(null);
          setSessionsStatus("idle");
          if (authMode === "jwt") {
            setAuthMode("basic");
            setAuthorizationHeader("");
            setAuthError("JWT no autorizado. Ingresa usuario y password para Basic Auth.");
          } else {
            setAuthError("Credenciales Basic Auth invalidas.");
            setAuthorizationHeader("");
          }
          return;
        }

        if (result.status === 204) {
          setSessions([]);
          setLinks({});
          setTotalCount(0);
          setSessionsStatus("empty");
          return;
        }

        if (result.status !== 200) {
          setSessionsStatus("error");
          setAuthError(`Error HTTP ${result.status} al consultar /api/sessions.`);
          return;
        }

        setSessions(result.data);
        setLinks(result.links);
        setTotalCount(Number.isNaN(result.totalCount) ? null : result.totalCount);
        setSessionsStatus(
          Array.isArray(result.data) && result.data.length > 0 ? "ok" : "empty"
        );
      } catch {
        if (!active) return;
        setSessionsStatus("error");
        setAuthError("No se pudo conectar con el backend.");
      }
    };

    loadSessions();
    return () => {
      active = false;
    };
  }, [authorizationHeader, page, authMode]);

  const goToLinkPage = (rel) => {
    const target = links[rel];
    if (!target) return;

    try {
      const nextPage = Number(new URL(target).searchParams.get("page"));
      if (!Number.isNaN(nextPage) && nextPage > 0) {
        setPage(nextPage);
      }
    } catch {
      // ignore malformed link
    }
  };

  const onBasicSubmit = (event) => {
    event.preventDefault();
    if (!email.trim()) {
      setAuthError("Completa el email para Basic Auth.");
      return;
    }

    const basicHeader = buildBasicAuthorization(email, password);
    setAuthMode("basic");
    setAuthError("");
    setPage(1);
    setAuthorizationHeader(basicHeader);
  };

  if (authMode === "checking") {
    return <main className="container">Verificando credenciales...</main>;
  }

  const showBasicForm = authMode === "basic" && !authorizationHeader;

  return (
    <main className="container">
      <div className="stack">
        {showBasicForm && (
          <section className="panel">
            <h1>Basic Auth</h1>
            <p>No hay JWT valido en localStorage. Ingresa credenciales para /api/sessions.</p>

            <form className="form-grid" onSubmit={onBasicSubmit}>
              <label>
                Email
                <input
                  type="text"
                  value={email}
                  onChange={(event) => setEmail(event.target.value)}
                  placeholder="example@example.com"
                />
              </label>

              <label>
                Password
                <input
                  type="password"
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
                  placeholder="********"
                />
              </label>

              <button type="submit">Consultar /api/sessions?page=1</button>
            </form>
          </section>
        )}

        {!showBasicForm && (
          <section className="panel">
            <header className="topbar">
              <h1>Sesiones</h1>
              <div className="meta">
                <span>Auth: {authMode === "jwt" ? "JWT" : "Basic"}</span>
                <span>Pagina {page}</span>
                {totalCount !== null && <span>Total: {totalCount}</span>}
              </div>
            </header>

            {sessionsStatus === "loading" && <p>Cargando sesiones...</p>}
            {sessionsStatus === "empty" && <p>No hay sesiones disponibles.</p>}
            {sessionsStatus === "error" && <p>Error cargando sesiones.</p>}
            {authError && <p className="error-text">{authError}</p>}

            {sessionsStatus === "ok" && (
              <>
                <ul className="sessions-list">
                  {sessions.map((session) => (
                    <li key={session.id ?? session.sId ?? session.self} className="session-item">
                      <h2>{session.groupName ?? "Sin nombre"}</h2>
                      <p>{session.location ?? "Sin ubicacion"}</p>
                    </li>
                  ))}
                </ul>

                <footer className="pager">
                  <button
                    type="button"
                    onClick={() => goToLinkPage("prev")}
                    disabled={!links.prev}
                  >
                    Anterior
                  </button>
                  <button
                    type="button"
                    onClick={() => goToLinkPage("next")}
                    disabled={!links.next}
                  >
                    Siguiente
                  </button>
                </footer>
              </>
            )}
          </section>
        )}

        {showBasicForm && authError && (
          <section className="panel">
            <p className="error-text">{authError}</p>
          </section>
        )}
      </div>
    </main>
  );
}

export default App;
