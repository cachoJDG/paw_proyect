import { useEffect, useState } from "react";
import { fetchSessionParticipants } from "../data/sessionsApi";

const initialState = {
  status: "idle",
  items: [],
  error: "",
};

export function useSessionParticipants({ sessionId }) {
  const [state, setState] = useState(initialState);

  useEffect(() => {
    const abortController = new AbortController();

    async function loadParticipants() {
      setState((current) => ({
        ...current,
        status: "loading",
        error: "",
      }));

      try {
        const response = await fetchSessionParticipants({
          sessionId,
          status: "ACCEPTED",
          signal: abortController.signal,
        });

        if (response.status === 204) {
          setState({ status: "empty", items: [], error: "" });
          return;
        }

        if (response.status !== 200) {
          setState({
            status: "error",
            items: [],
            error: "No se pudieron cargar los participantes de la sesion.",
          });
          return;
        }

        setState({
          status: response.items.length > 0 ? "success" : "empty",
          items: response.items,
          error: "",
        });
      } catch (error) {
        if (error.name === "CanceledError" || error.name === "AbortError") {
          return;
        }

        setState({
          status: "error",
          items: [],
          error: "No se pudo conectar con el backend para pedir participantes.",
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
