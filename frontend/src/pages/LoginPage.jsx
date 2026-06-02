import { useState } from "react";
import { Navigate, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../hooks/useAuth";

function LoginPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const { isAuthenticated, login } = useAuth();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);

  const redirectTo = location.state?.from ?? "/sessions";

  if (isAuthenticated) {
    return <Navigate to={redirectTo} replace />;
  }

  async function handleSubmit(event) {
    event.preventDefault();

    if (!email.trim()) {
      setError("Ingresa un email para autenticar contra la API.");
      return;
    }

    setIsSubmitting(true);
    setError("");

    try {
      const result = await login(email.trim(), password);
      if (!result.ok) {
        setError(result.message);
        return;
      }

      navigate(redirectTo, { replace: true });
    } catch {
      setError("No se pudo conectar con el backend.");
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <section className="auth-page">
      <div className="panel panel--padded auth-card">
        <div className="auth-card__header">
          <p className="helper-text">Acceso inicial</p>
          <h1 className="auth-card__title">Conectar la SPA con la nueva API</h1>
          <p className="muted">
            El front usa Basic Auth una sola vez para obtener tokens y dejar lista la sesion
            del navegador.
          </p>
        </div>

        <form className="auth-form" onSubmit={handleSubmit}>
          <label className="field">
            <span className="field__label">Email</span>
            <input
              type="email"
              autoComplete="username"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              placeholder="example@example.com"
            />
          </label>

          <label className="field">
            <span className="field__label">Password</span>
            <input
              type="password"
              autoComplete="current-password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              placeholder="********"
            />
          </label>

          <div className="actions">
            <button className="button-primary" type="submit" disabled={isSubmitting}>
              {isSubmitting ? "Conectando..." : "Ingresar"}
            </button>
          </div>
        </form>

        {error ? <div className="status-panel status-panel--error">{error}</div> : null}
      </div>
    </section>
  );
}

export default LoginPage;
