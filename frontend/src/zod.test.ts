import { describe, expect, it } from "vitest";
import z from "zod";
import { unTypedZodResolver } from "./zod";

const schema = z.object({
  name: z.string(),
  note: z.string().nullish(),
  status: z.enum(["a", "b"]).optional(),
  amount: z.coerce.number().optional(),
  nullableAmount: z.coerce.number().nullish(),
});

const resolve = async (values: Record<string, unknown>) =>
  unTypedZodResolver(schema)(values, undefined, {
    fields: {},
    shouldUseNativeValidation: false,
  });

describe("unTypedZodResolver", () => {
  it("keeps cleared nullable fields as null", async () => {
    for (const cleared of ["", null]) {
      const { values, errors } = await resolve({ name: "x", note: cleared });
      expect(errors).toEqual({});
      expect(values).toMatchObject({ name: "x", note: null });
    }
  });

  it("drops cleared optional fields that are not nullable", async () => {
    const { values, errors } = await resolve({ name: "x", status: null });
    expect(errors).toEqual({});
    expect(values.status).toBeUndefined();
  });

  it("does not turn cleared optional coerced numbers into 0", async () => {
    for (const cleared of ["", null]) {
      const { values, errors } = await resolve({ name: "x", amount: cleared });
      expect(errors).toEqual({});
      expect(values.amount).toBeUndefined();
    }
  });

  it("keeps cleared nullable coerced numbers as null", async () => {
    const { values } = await resolve({ name: "x", nullableAmount: "" });
    expect(values.nullableAmount).toBeNull();
  });

  it("keeps values", async () => {
    const { values } = await resolve({ name: "x", note: "hi", status: "a" });
    expect(values).toEqual({ name: "x", note: "hi", status: "a" });
  });

  it("still requires required fields", async () => {
    const { errors } = await resolve({ name: null });
    expect(errors).toHaveProperty("name");
  });
});
