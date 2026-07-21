// Loads friend requests for the current user.
import { useEffect } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  buildNetworkError,
  isUnauthorizedStatus,
} from "../data/apiErrors";
import { fetchFriendRequests } from "../data/usersApi";
import { buildPaginatedQueryState } from "./queryState";

const initialState = {
  status: "idle",
  items: [],
  links: {},
  totalCount: null,
  error: null,
};

export function useFriendRequestsQuery({ page = 1, filters, currentUserId, enabled = true, onUnauthorized }) {
  const { sentBy, sentTo, sentByMail, sentToMail, status } = filters;

  const query = useQuery({
    queryKey: ["friend-requests", page, sentBy, sentTo, sentByMail, sentToMail, status, currentUserId],
    enabled,
    retry: false,
    queryFn: async ({ signal }) => {
      try {
        return await fetchFriendRequests({
          page,
          filters: { sentBy, sentTo, sentByMail, sentToMail, status },
          currentUserId,
          signal,
        });
      } catch (error) {
        const isCanceled = error?.code === "ERR_CANCELED" || error?.name === "CanceledError";

        return {
          status: null,
          items: [],
          links: {},
          totalCount: null,
          canceled: isCanceled,
          networkError: !isCanceled,
        };
      }
    },
  });

  const responseStatus = query.data?.status;

  useEffect(() => {
    if (isUnauthorizedStatus(responseStatus)) {
      onUnauthorized?.();
    }
  }, [onUnauthorized, responseStatus]);

  if (!enabled) {
    return initialState;
  }

  if (query.isPending) {
    return {
      ...initialState,
      status: "loading",
    };
  }

  if (query.isError) {
    return {
      ...initialState,
      status: "error",
      error: buildNetworkError("errors.friendRequests.network"),
    };
  }

  if (!query.data) {
    return initialState;
  }

  if (query.data.canceled) {
    return {
      ...initialState,
      status: "loading",
    };
  }

  if (query.data.networkError) {
    return {
      ...initialState,
      status: "error",
      error: buildNetworkError("errors.friendRequests.network"),
    };
  }

  return buildPaginatedQueryState({
    query,
    initialState,
    networkErrorKey: "errors.friendRequests.network",
    requestErrorKey: "errors.friendRequests.requestFailed",
  });
}
