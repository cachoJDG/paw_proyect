// Join action for an event card or detail page.
import { useState } from "react";
import { useTranslation } from "react-i18next";
import { useNavigate } from "react-router-dom";
import { APP_ROUTES } from "../constants/routes";
import { getStoredUserId } from "../data/authStorage";
import { useJoinEventMutation } from "../hooks/useJoinEventMutation";

function EventJoinButton({ eventId, fallbackRoute, isFull = false }) {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const joinEventMutation = useJoinEventMutation();
  const [joined, setJoined] = useState(false);
  const [error, setError] = useState(null);

  async function handleJoin() {
    setError(null);

    const userId = getStoredUserId();
    if (!userId) {
      navigate(APP_ROUTES.login, { replace: true, state: { from: fallbackRoute } });
      return;
    }

    try {
      await joinEventMutation.mutateAsync({ eventId, userId });
      setJoined(true);
    } catch (joinError) {
      if (joinError?.key === "errors.auth.sessionExpired") {
        navigate(APP_ROUTES.login, { replace: true, state: { from: fallbackRoute } });
        return;
      }

      if (joinError?.key === "errors.eventJoin.conflict") {
        setJoined(true);
        return;
      }

      setError(joinError?.key ? joinError : { key: "errors.eventJoin.network" });
    }
  }

  return (
    <div className="session-card__join-area">
      <button
        className="button-primary"
        type="button"
        onClick={handleJoin}
        disabled={joinEventMutation.isPending || joined || isFull}
      >
        {joinEventMutation.isPending
          ? t("eventJoin.loading")
          : joined
            ? t("eventJoin.joined")
            : isFull
              ? t("eventJoin.full")
              : t("eventJoin.action")}
      </button>

      {error ? <p className="session-card__join-error">{t(error.key, error.values)}</p> : null}
    </div>
  );
}

export default EventJoinButton;
