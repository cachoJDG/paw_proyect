// MSW handlers for the events domain.
import { http, HttpResponse } from "msw";
import { API_ACCEPT, API_HEADERS, API_ROUTES, resolveApiBase } from "../../constants/api";

const API_BASE = resolveApiBase();

export function eventsUrl(path) {
  return `${API_BASE}${path}`;
}

export function buildEventListPayload(overrides = {}) {
  const id = overrides.id ?? 7;

  return {
    dateString: "2026-07-08",
    time: "20:00",
    location: "Palermo Arena",
    participantsJoined: 4,
    participantsLimit: 10,
    sport: "FOOTBALL",
    hasFinished: false,
    hasStatistics: false,
    links: {
      self: eventsUrl(API_ROUTES.eventDetail(id)),
      participants: eventsUrl(API_ROUTES.eventParticipants(id)),
    },
    ...overrides,
  };
}

export function buildEventStatsPayload() {
  return {
    sports: "FOOTBALL",
    team1: [
      {
        userMail: "captain@example.com",
        links: {
          user: `${API_BASE}${API_ROUTES.userDetail("22222222-2222-2222-2222-222222222222")}`,
        },
        stats: { goals: 1, assists: 0, minutesPlayed: 90, cardStatus: "none" },
      },
    ],
    team2: [],
    unassigned: [],
  };
}

export const eventsHandlers = [
  http.get(eventsUrl(API_ROUTES.events), () => {
    return HttpResponse.json([buildEventListPayload()], {
      status: 200,
      headers: {
        [API_HEADERS.contentType]: API_ACCEPT.eventList,
        [API_HEADERS.totalCount]: "1",
      },
    });
  }),

  http.get(eventsUrl(API_ROUTES.eventStats(":eventId")), () => {
    return HttpResponse.json(buildEventStatsPayload(), {
      status: 200,
      headers: {
        [API_HEADERS.contentType]: API_ACCEPT.eventStats,
      },
    });
  }),

  http.get(eventsUrl(API_ROUTES.eventDetail(":eventId")), ({ params }) => {
    const eventId = Number(params.eventId);
    return HttpResponse.json(buildEventListPayload({ id: eventId }), {
      status: 200,
      headers: {
        [API_HEADERS.contentType]: "application/vnd.sportrack.eventdetails.v1+json",
      },
    });
  }),

  http.get(eventsUrl(API_ROUTES.eventTeams(":eventId")), () => {
    return HttpResponse.json([], {
      status: 200,
      headers: {
        [API_HEADERS.contentType]: API_ACCEPT.eventTeams,
      },
    });
  }),
];
