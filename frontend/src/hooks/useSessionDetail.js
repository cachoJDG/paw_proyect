import { useEffect, useState } from "react";
import { fetchSessionDetail } from "../data/sessionsApi";

const initialState = {
  status: "idle",
  item: null,
  error: "",
};

export function useSessionDetail({ sessionId, onUnauthorized }) {
  const [state, setState] = useState(initialState);

  useEffect(() => {
    const abortController = new AbortController();

    async function loadSessionDetail() {
      setState({ status: "loading", item: null, error: "" });

      try {
        const response = await fetchSessionDetail({
          sessionId,
          signal: abortController.signal,
        });

        if (response.status === 401 || response.status === 403) {
          setState({
            status: "unauthorized",
            item: null,
            error: "La sesion ya no es valida. Volve a autenticarte.",
          });
          onUnauthorized?.();
          return;
        }

        if (response.status === 404) {
          setState({
            status: "not_found",
            item: null,
            error: "La sesion que buscaste no existe o ya no esta disponible.",
          });
          return;
        }

        if (response.status !== 200 || !response.item) {
          setState({
            status: "error",
            item: null,
            error: `La API devolvio HTTP ${response.status} al pedir el detalle.`,
          });
          return;
        }

        setState({
          status: "success",
          item: response.item,
          error: "",
        });
      } catch (error) {
        if (error.name === "CanceledError" || error.name === "AbortError") {
          return;
        }

        setState({
          status: "error",
          item: null,
          error: "No se pudo conectar con el backend.",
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
