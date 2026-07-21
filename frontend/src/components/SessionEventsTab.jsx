import EventCard from "./EventCard";
import { getPositiveIntegerQueryParamFromUrl } from "../data/helpers/links";

function SessionEventsTab({ state, subTab, setSubTab, setPage, isOwner, onCreate, t }) {
  function selectSubTab(nextSubTab) {
    setSubTab(nextSubTab);
    setPage(1);
  }

  function goToLinkedPage(link) {
    const page = getPositiveIntegerQueryParamFromUrl(link, "page");
    if (page) setPage(page);
  }

  return (
    <section className="panel panel--padded detail-section-card session-detail-events-tab">
      {isOwner ? (
        <div className="toolbar session-events-create-toolbar">
          <div>
            <h3 className="section-title">{t("eventCreate.title")}</h3>
            <p className="helper-text">{t("eventCreate.sectionDescription")}</p>
          </div>
          <button className="button-primary" type="button" onClick={onCreate}>+ {t("eventCreate.open")}</button>
        </div>
      ) : null}

      <div className="toolbar toolbar--start" style={{ marginBottom: "1rem" }}>
        <div>
          <h3 className="section-title">{t("session.detail.events")}</h3>
          <p className="helper-text">{t("session.detail.description")}</p>
        </div>
      </div>

      <ul className="uk-tab uk-tab--spaced" role="tablist" style={{ justifyContent: "flex-start", marginBottom: "1.5rem" }}>
        {["upcoming", "past"].map((tab) => (
          <li key={tab} className={subTab === tab ? "uk-active" : ""}>
            <button type="button" role="tab" aria-selected={subTab === tab} onClick={() => selectSubTab(tab)}>
              {t(`events.subtabs.${tab}`, tab === "upcoming" ? "Upcoming" : "Past")}
            </button>
          </li>
        ))}
      </ul>

      {state.status === "loading" ? <div className="status-panel">{t("events.loading")}</div> : null}
      {state.status === "error" ? <div className="status-panel status-panel--error">{state.error.message ?? t(state.error.key, state.error.values)}</div> : null}
      {state.status === "empty" ? (
        <div className="status-panel">
          {subTab === "upcoming"
            ? t("events.empty.upcoming", "No upcoming events are scheduled for this group.")
            : t("events.empty.past", "No past events found for this group.")}
        </div>
      ) : null}
      {state.status === "success" ? (
        <>
          <div className="sessions-grid">
            {state.items.map((event) => <EventCard key={event.id ?? event.links?.self} event={event} />)}
          </div>
          {state.links && (state.links.prev || state.links.next) ? (
            <div className="pager pager--spaced">
              <div className="actions">
                <button className="button-secondary" type="button" onClick={() => goToLinkedPage(state.links.prev)} disabled={!state.links.prev}>{t("events.pagination.prev")}</button>
                <button className="button-secondary" type="button" onClick={() => goToLinkedPage(state.links.next)} disabled={!state.links.next}>{t("events.pagination.next")}</button>
              </div>
            </div>
          ) : null}
        </>
      ) : null}
    </section>
  );
}

export default SessionEventsTab;
