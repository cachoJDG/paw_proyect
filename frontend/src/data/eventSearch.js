// Shared search-state helpers for the events list.
export const EVENT_PAGE_SIZE_OPTIONS = [9, 18, 36, 72];
export const DEFAULT_EVENT_PAGE_SIZE = EVENT_PAGE_SIZE_OPTIONS[1];

export function normalizeEventPageSize(value) {
  const parsedValue = Number(value);
  return EVENT_PAGE_SIZE_OPTIONS.includes(parsedValue) ? parsedValue : DEFAULT_EVENT_PAGE_SIZE;
}
