// Join or request-access action for a session card.
import { useState } from "react";
import { useTranslation } from "react-i18next";
import { useNavigate } from "react-router-dom";
import { PARTICIPATION_STATUS } from "../constants/domain";
import { APP_ROUTES } from "../constants/routes";
import { getStoredJoinState, saveJoinState } from "../data/sessionJoinState";
import { useJoinSessionMutation } from "../hooks/useJoinSessionMutation";

function SessionJoinButton({ sessionId, isPrivate }) {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const joinSessionMutation = useJoinSessionMutation();
  const [joinState, setJoinState] = useState(() => getStoredJoinState(sessionId));
  const [error, setError] = useState(null);

  async function handleJoin() {
    setError(null);

    try {
      const participation = await joinSessionMutation.mutateAsync(sessionId);
      const nextJoinState = participation?.joinType ?? null;

      if (nextJoinState) {
        saveJoinState(sessionId, nextJoinState);
        setJoinState(nextJoinState);
      }
    } catch (joinError) {
      if (joinError?.key === "errors.auth.sessionExpired") {
        navigate(APP_ROUTES.login, { replace: true, state: { from: APP_ROUTES.sessions } });
        return;
      }

      if (joinError?.key === "errors.sessionJoin.conflict") {
        const nextJoinState = isPrivate ? PARTICIPATION_STATUS.pending : PARTICIPATION_STATUS.accepted;
        saveJoinState(sessionId, nextJoinState);
        setJoinState(nextJoinState);
        return;
      }

      setError(joinError?.key ? joinError : { key: "errors.sessionJoin.network" });
    }
  }

  const isAccepted = joinState === PARTICIPATION_STATUS.accepted;
  const isPending = joinState === PARTICIPATION_STATUS.pending;

  return (
    <div className="session-card__join-area">
      <button
        className="button-primary"
        type="button"
        onClick={handleJoin}
        disabled={joinSessionMutation.isPending || isAccepted || isPending}
      >
        {joinSessionMutation.isPending
          ? t("sessionJoin.loading")
          : isAccepted
            ? t("sessionJoin.joined")
            : isPending
              ? t("sessionJoin.pending")
              : isPrivate
                ? t("sessionJoin.requestAction")
                : t("sessionJoin.joinAction")}
      </button>

      {error ? <p className="session-card__join-error">{t(error.key, error.values)}</p> : null}
    </div>
  );
}

export default SessionJoinButton;
