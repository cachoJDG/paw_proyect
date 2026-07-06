// Shared MSW server instance for the test suite.
//
// Kept in its own module so individual tests can import it to override
// handlers for a single case via `server.use(...)`, while `setup.js` owns
// the global listen/reset/close lifecycle.
import { setupServer } from "msw/node";
import { handlers } from "../mocks/handlers";

export const server = setupServer(...handlers);
