import { cleanup, render } from "@testing-library/react";
import { MemoryRouter, Route, Routes, useLocation } from "react-router-dom";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { LogoutFailedNotice } from "./LogoutFailedNotice";

const notify = vi.fn();

vi.mock("ra-core", () => ({
  useNotify: () => notify,
  useTranslate: () => (key: string) => key,
}));

// shows where the router is, since the notice removes its flag from the URL
const Where = () => {
  const location = useLocation();
  return <div data-testid="where">{location.pathname + location.search}</div>;
};

const renderAt = (url: string) =>
  render(
    <MemoryRouter initialEntries={[url]}>
      <LogoutFailedNotice />
      <Routes>
        <Route path="*" element={<Where />} />
      </Routes>
    </MemoryRouter>,
  );

describe("LogoutFailedNotice", () => {
  beforeEach(() => notify.mockClear());
  afterEach(cleanup);

  it("tells the user, and removes the flag, when the logout failed", () => {
    const { getByTestId } = renderAt("/?logout_failed=true");

    expect(notify).toHaveBeenCalledTimes(1);
    expect(notify).toHaveBeenCalledWith("text.user_dropdown_logout_failed", {
      type: "error",
    });
    expect(getByTestId("where").textContent).toBe("/");
  });

  it("keeps the other parameters of the URL", () => {
    const { getByTestId } = renderAt("/party?a=1&logout_failed=true");

    expect(getByTestId("where").textContent).toBe("/party?a=1");
  });

  it("says nothing otherwise", () => {
    renderAt("/party?a=1");

    expect(notify).not.toHaveBeenCalled();
  });
});
