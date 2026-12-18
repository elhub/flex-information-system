import { describe, expect, it } from "vitest";
import { firstWordSlug, formatSpgSlug } from "./formatSpgSlug";

describe("firstWordSlug", () => {
  it("returns the first word in lowercase", () => {
    expect(firstWordSlug("Fjord Energi AS")).toBe("fjord");
  });

  it("keeps dashed names as one word and removes the dash", () => {
    expect(firstWordSlug("Strøm-Kjøp AS")).toBe("stromkjop");
  });

  it("removes other special characters inside the word", () => {
    expect(firstWordSlug("Kraft_Co. AS")).toBe("kraftco");
  });

  it("replaces Nordic characters", () => {
    expect(firstWordSlug("Ærø Kraft")).toBe("aero");
    expect(firstWordSlug("Åsgård Energi")).toBe("asgard");
    expect(firstWordSlug("Sør Øst")).toBe("sor");
  });

  it("strips other accents", () => {
    expect(firstWordSlug("Café Energi")).toBe("cafe");
  });

  it("handles decomposed Nordic characters", () => {
    expect(firstWordSlug("A\u030Asgard Energi AS")).toBe("asgard");
  });

  it("skips leading words without letters or digits", () => {
    expect(firstWordSlug("  & Co Energi")).toBe("co");
  });

  it("handles empty values", () => {
    expect(firstWordSlug("")).toBe("");
    expect(firstWordSlug("  -- ")).toBe("");
    expect(firstWordSlug(undefined)).toBe("");
  });
});

describe("formatSpgSlug", () => {
  it("formats id, service provider and bidding zone in lowercase", () => {
    expect(
      formatSpgSlug({ id: 12, bidding_zone: "NO1" }, "Strøm-Kjøp AS"),
    ).toBe("flex-spg12-stromkjop-no1");
  });

  it("omits the service provider part when unknown", () => {
    expect(formatSpgSlug({ id: 12, bidding_zone: "NO3" })).toBe(
      "flex-spg12-no3",
    );
  });
});
