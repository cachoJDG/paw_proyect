// Loads and tracks the session detail state.
import { useEffect, useState } from "react";
import { fetchSessionDetail } from "../data/sessionsApi";

const initialState = {
  status: "idle",
  item: null,
  error: null,
};

function buildError(key, values) {
  return { key, values };
}

export function useSessionDetail({ sessionId, onUnauthorized }) {
  const [state, setState] = useState(initialState);

  useEffect(() => {
    const abortController = new AbortController();

    async function loadSessionDetail() {
      setState({ status: "loading", item: null, error: null });

      try {
        const response = await fetchSessionDetail({
          sessionId,
          signal: abortController.signal,
        });

        if (response.status === 401 || response.status === 403) {
          setState({
            status: "unauthorized",
            item: null,
            error: buildError("errors.auth.sessionExpired"),
          });
          onUnauthorized?.();
          return;
        }

        if (response.status === 404) {
          setState({
            status: "not_found",
            item: null,
            error: buildError("errors.sessionDetail.notFound"),
          });
          return;
        }

        if (response.status !== 200 || !response.item) {
          setState({
            status: "error",
            item: null,
            error: buildError("errors.sessionDetail.requestFailed", { status: response.status }),
          });
          return;
        }

        setState({
          status: "success",
          item: response.item,
          error: null,
        });
      } catch (error) {
        if (error.name === "CanceledError" || error.name === "AbortError") {
          return;
        }

        setState({
          status: "error",
          item: null,
          error: buildError("errors.sessionDetail.network"),
        });
      }
    }

    loadSessionDetail();

    return () => {
      abortController.abort();
    };
  }, [onUnauthorized, sessionId]);

  return state;
}
