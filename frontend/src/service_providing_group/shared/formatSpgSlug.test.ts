import { describe, expect, it } from "vitest";
import { firstWord, formatSpgSlug } from "./formatSpgSlug";

describe("firstWord", () => {
  it("returns the first word keeping its casing", () => {
    expect(firstWord("Fjord Energi AS")).toBe("Fjord");
  });

  it("splits on dashes and other special characters", () => {
    expect(firstWord("Kraft-Co & Sønner")).toBe("Kraft");
    expect(firstWord("Kraft_Co.")).toBe("Kraft");
  });

  it("keeps Nordic characters", () => {
    expect(firstWord("Sør Øst")).toBe("Sør");
    expect(firstWord("Ærø Åsgård")).toBe("Ærø");
  });

  it("keeps decomposed Nordic characters intact", () => {
    expect(firstWord("A\u030Asgard Energi AS")).toBe("\u00C5sgard");
  });

  it("ignores leading separators", () => {
    expect(firstWord("  --Foo bar")).toBe("Foo");
  });

  it("handles empty values", () => {
    expect(firstWord("")).toBe("");
    expect(firstWord(undefined)).toBe("");
  });
});

describe("formatSpgSlug", () => {
  it("formats id, service provider and bidding zone", () => {
    expect(
      formatSpgSlug({ id: 12, bidding_zone: "NO1" }, "Fjord Energi AS"),
    ).toBe("Flex-SPG12-Fjord-NO1");
  });

  it("omits the service provider part when unknown", () => {
    expect(formatSpgSlug({ id: 12, bidding_zone: "NO3" })).toBe(
      "Flex-SPG12-NO3",
    );
  });
});
