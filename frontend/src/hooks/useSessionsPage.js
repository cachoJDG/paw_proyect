// Loads and tracks the sessions list state.
import { useEffect, useState } from "react";
import { fetchSessionsPage } from "../data/sessionsApi";

const initialState = {
  status: "idle",
  items: [],
  links: {},
  totalCount: null,
  error: null,
};

function buildError(key, values) {
  return { key, values };
}

export function useSessionsPage({ page, filters, onUnauthorized }) {
  const [state, setState] = useState(initialState);
  const { groupName, location, sport, isPrivate } = filters;

  useEffect(() => {
    const abortController = new AbortController();

    async function loadSessions() {
      setState((current) => ({
        ...current,
        status: "loading",
        error: null,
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
            error: buildError("errors.auth.sessionExpired"),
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
            error: null,
          });
          return;
        }

        if (response.status !== 200) {
          setState({
            ...initialState,
            status: "error",
            error: buildError("errors.sessions.requestFailed", { status: response.status }),
          });
          return;
        }

        setState({
          status: response.items.length > 0 ? "success" : "empty",
          items: response.items,
          links: response.links,
          totalCount: response.totalCount,
          error: null,
        });
      } catch (error) {
        if (error.name === "CanceledError" || error.name === "AbortError") {
          return;
        }

        setState({
          ...initialState,
          status: "error",
          error: buildError("errors.sessions.network"),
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
