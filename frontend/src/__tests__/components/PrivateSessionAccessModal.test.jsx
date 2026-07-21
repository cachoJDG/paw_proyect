import { useState } from "react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import PrivateSessionAccessModal from "../../components/PrivateSessionAccessModal";
import { renderWithProviders, screen } from "../setup/react";

describe("PrivateSessionAccessModal dismissal", () => {
  it("closes on Escape", async () => {
    const onCancel = vi.fn();
    const user = userEvent.setup();

    renderWithProviders(
      <PrivateSessionAccessModal isPending={false} feedback={null} onConfirm={vi.fn()} onCancel={onCancel} />,
    );

    await user.keyboard("{Escape}");

    expect(onCancel).toHaveBeenCalledTimes(1);
  });

  it("moves focus into the dialog and keeps Tab inside it", async () => {
    const user = userEvent.setup();

    renderWithProviders(
      <PrivateSessionAccessModal isPending={false} feedback={null} onConfirm={vi.fn()} onCancel={vi.fn()} />,
    );

    const dialog = screen.getByRole("dialog");
    expect(dialog.contains(document.activeElement)).toBe(true);

    // Cycling past the last control wraps back into the dialog instead of
    // escaping to the page behind the backdrop.
    await user.tab();
    await user.tab();
    expect(dialog.contains(document.activeElement)).toBe(true);
  });

  it("unlocks the page scroll when it closes", async () => {
    function Harness() {
      const [isOpen, setIsOpen] = useState(true);

      return (
        <>
          {isOpen ? (
            <PrivateSessionAccessModal
              isPending={false}
              feedback={null}
              onConfirm={vi.fn()}
              onCancel={() => setIsOpen(false)}
            />
          ) : null}
        </>
      );
    }

    renderWithProviders(<Harness />);
    expect(document.body.style.overflow).toBe("hidden");

    const user = userEvent.setup();
    await user.keyboard("{Escape}");

    expect(screen.queryByRole("dialog")).toBeNull();
    expect(document.body.style.overflow).toBe("");
  });
});
