import { useState } from "react";
import { useTranslation } from "react-i18next";

function EventActionsMenu({ onEdit, onFinish, onCancel, canFinish }) {
  const [isOpen, setIsOpen] = useState(false);
  const { t } = useTranslation();

  return (
    <div style={{ position: "relative" }}>
      <button
        className="button-secondary"
        style={{
          width: "40px",
          height: "40px",
          borderRadius: "50%",
          padding: 0,
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
          fontSize: "1.5rem",
          lineHeight: 1,
        }}
        type="button"
        onClick={() => setIsOpen((prev) => !prev)}
        aria-label="Actions"
      >
        ⋮
      </button>

      {isOpen ? (
        <>
          <div
            style={{
              position: "fixed",
              inset: 0,
              zIndex: 99,
            }}
            onClick={() => setIsOpen(false)}
          />
          <ul
            className="panel"
            style={{
              position: "absolute",
              top: "45px",
              right: 0,
              width: "160px",
              margin: 0,
              padding: "8px 0",
              listStyle: "none",
              background: "#ffffff",
              border: "1px solid var(--color-border)",
              borderRadius: "10px",
              boxShadow: "0 6px 20px rgba(0,0,0,0.1)",
              zIndex: 100,
              textAlign: "left",
            }}
          >
            <li>
              <button
                type="button"
                onClick={() => {
                  setIsOpen(false);
                  onEdit();
                }}
                style={{
                  width: "100%",
                  border: "none",
                  background: "none",
                  padding: "10px 16px",
                  borderRadius: 0,
                  textAlign: "left",
                  color: "var(--color-text-strong)",
                  fontSize: "0.95rem",
                }}
                className="dropdown-item"
              >
                ✏️ {t("eventUpdate.action")}
              </button>
            </li>
            {canFinish ? (
              <li>
                <button
                  type="button"
                  onClick={() => {
                    setIsOpen(false);
                    onFinish();
                  }}
                  style={{
                    width: "100%",
                    border: "none",
                    background: "none",
                    padding: "10px 16px",
                    borderRadius: 0,
                    textAlign: "left",
                    color: "var(--color-text-strong)",
                    fontSize: "0.95rem",
                  }}
                  className="dropdown-item"
                >
                  ✅ {t("eventFinish.action")}
                </button>
              </li>
            ) : null}
            <li>
              <button
                type="button"
                onClick={() => {
                  setIsOpen(false);
                  onCancel();
                }}
                style={{
                  width: "100%",
                  border: "none",
                  background: "none",
                  padding: "10px 16px",
                  borderRadius: 0,
                  textAlign: "left",
                  color: "var(--color-danger, #e15252)",
                  fontSize: "0.95rem",
                }}
                className="dropdown-item"
              >
                🗑️ {t("eventCancel.action")}
              </button>
            </li>
          </ul>
        </>
      ) : null}
    </div>
  );
}


export default EventActionsMenu;
