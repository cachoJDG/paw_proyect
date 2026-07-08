// Aggregates the per-domain MSW handlers into the default set the shared
// server starts with. Add new domains here as their mock files are created
// (OrdersApiMock, SessionsApiMock, ...).
import { eventsHandlers } from "./EventsApiMock";
import { sessionsHandlers } from "./SessionsApiMock";
import { usersHandlers } from "./UsersApiMock";

export const handlers = [...usersHandlers, ...sessionsHandlers, ...eventsHandlers];
