// Loads accepted participants for a session.
import { useEffect, useState } from "react";
import { PARTICIPATION_STATUS } from "../constants/domain";
import { fetchSessionParticipants } from "../data/sessionsApi";

const initialState = {
  status: "idle",
  items: [],
  error: null,
};

function buildError(key, values) {
  return { key, values };
}

export function useSessionParticipants({ sessionId }) {
  const [state, setState] = useState(initialState);

  useEffect(() => {
    const abortController = new AbortController();

    async function loadParticipants() {
      setState((current) => ({
        ...current,
        status: "loading",
        error: null,
      }));

      try {
        const response = await fetchSessionParticipants({
          sessionId,
          status: PARTICIPATION_STATUS.accepted,
          signal: abortController.signal,
        });

        if (response.status === 204) {
          setState({ status: "empty", items: [], error: null });
          return;
        }

        if (response.status !== 200) {
          setState({
            status: "error",
            items: [],
            error: buildError("errors.participants.requestFailed"),
          });
          return;
        }

        setState({
          status: response.items.length > 0 ? "success" : "empty",
          items: response.items,
          error: null,
        });
      } catch (error) {
        if (error.name === "CanceledError" || error.name === "AbortError") {
          return;
        }

        setState({
          status: "error",
          items: [],
          error: buildError("errors.participants.network"),
        });
      }
    }

    loadParticipants();

    return () => {
      abortController.abort();
    };
  }, [sessionId]);

  return state;
}
