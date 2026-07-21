import { useEffect, useRef, useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useNavigate, useParams } from "react-router-dom";
import { APP_ROUTES } from "../constants/routes";
import { PARTICIPATION_STATUS } from "../constants/domain";
import { saveJoinState } from "../data/sessionJoinState";
import { useAuth } from "../hooks/useAuth";
import { useHandleSessionParticipationMutation } from "../hooks/useHandleSessionParticipationMutation";

function SessionInvitationPage() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { sessionId, userId } = useParams();
  const { currentUserId } = useAuth();
  const acceptInvitationMutation = useHandleSessionParticipationMutation();
  const hasSubmittedRef = useRef(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    if (!sessionId || !userId || hasSubmittedRef.current) return;

    if (currentUserId !== userId) {
      setError({ key: "sessionInvitation.userMismatch" });
      return;
    }

    hasSubmittedRef.current = true;

    acceptInvitationMutation.mutate(
      {
        sessionId,
        userId,
        status: PARTICIPATION_STATUS.accepted,
      },
      {
        onSuccess: (participation) => {
          saveJoinState(sessionId, participation?.joinType ?? PARTICIPATION_STATUS.accepted);
          navigate(APP_ROUTES.sessionDetail(sessionId), { replace: true });
        },
        onError: (requestError) => {
          setError(requestError?.key ? requestError : { key: "errors.sessionRequests.network" });
        },
      },
    );
  }, [acceptInvitationMutation, currentUserId, navigate, sessionId, userId]);

  return (
    <section className="page">
      <div className="panel panel--padded status-panel">
        <h1 className="section-title">{t("sessionInvitation.title")}</h1>
        <p className="helper-text">
          {error
            ? error.message ?? t(error.key, error.values)
            : t("sessionInvitation.loading")}
        </p>

        {error ? (
          <div className="actions">
            <Link className="button-primary button-link" to={APP_ROUTES.sessionDetail(sessionId)}>
              {t("sessionInvitation.viewGroup")}
            </Link>
          </div>
        ) : null}
      </div>
    </section>
  );
}

export default SessionInvitationPage;
