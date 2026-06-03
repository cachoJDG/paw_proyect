function ParticipantsList({ participants }) {
  return (
    <div className="participants-list">
      {participants.map((participant) => (
        <article key={participant.userId} className="participant-card">
          <div className="participant-card__main">
            <h4 className="participant-card__title">{participant.email || "Usuario sin email"}</h4>
            <p className="participant-card__subtitle">{participant.userId}</p>
          </div>
          <div className="inline-meta">
            <span className="tag">{participant.joinType || "Sin estado"}</span>
            {participant.links?.user ? (
              <a className="button-secondary button-link" href={participant.links.user} target="_blank" rel="noreferrer">
                Ver usuario API
              </a>
            ) : null}
          </div>
        </article>
      ))}
    </div>
  );
}

export default ParticipantsList;
