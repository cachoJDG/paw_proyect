import { useEffect, useState } from "react";
import { fetchSessionsPage } from "../data/sessionsApi";

const initialState = {
  status: "idle",
  items: [],
  links: {},
  totalCount: null,
  error: "",
};

export function useSessionsPage({ page, filters, onUnauthorized }) {
  const [state, setState] = useState(initialState);
  const { groupName, location, sport, isPrivate } = filters;

  useEffect(() => {
    const abortController = new AbortController();

    async function loadSessions() {
      setState((current) => ({
        ...current,
        status: "loading",
        error: "",
      }));

      try {
        const response = await fetchSessionsPage({
          page,
          filters: { groupName, location, sport, isPrivate },
          signal: abortController.signal,
        });

        if (response.status === 401 || response.status === 403) {
          setState({
            ...initialState,
            status: "unauthorized",
            error: "La sesion ya no es valida. Volve a autenticarte.",
          });
          onUnauthorized?.();
          return;
        }

        if (response.status === 204) {
          setState({
            status: "empty",
            items: [],
            links: response.links,
            totalCount: 0,
            error: "",
          });
          return;
        }

        if (response.status !== 200) {
          setState({
            ...initialState,
            status: "error",
            error: `La API devolvio HTTP ${response.status} al pedir sesiones.`,
          });
          return;
        }

        setState({
          status: response.items.length > 0 ? "success" : "empty",
          items: response.items,
          links: response.links,
          totalCount: response.totalCount,
          error: "",
        });
      } catch (error) {
        if (error.name === "CanceledError" || error.name === "AbortError") {
          return;
        }

        setState({
          ...initialState,
          status: "error",
          error: "No se pudo conectar con el backend.",
        });
      }
    }

    loadSessions();

    return () => {
      abortController.abort();
    };
  }, [groupName, isPrivate, location, onUnauthorized, page, sport]);

  return state;
}
