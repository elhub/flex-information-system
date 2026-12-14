import { zodResolver } from "@hookform/resolvers/zod";
import z, { ZodRawShape, ZodType } from "zod";
import { $ZodRawIssue, $ZodTypeInternals } from "zod/v4/core";
import { Resolver } from "react-hook-form";

// this is the type react admin uses internally for the form values
type FieldValues = Record<string, any>;
type Schema = ZodType<
  unknown,
  FieldValues,
  $ZodTypeInternals<unknown, FieldValues>
> & { shape: ZodRawShape };

const customErrorHandler = (schema: ZodRawShape, issue: $ZodRawIssue) => {
  if (issue.code === "invalid_format" && issue.format === "regex") {
    // Handle the regex
    return "Wrong format";
  }

  if (
    issue.code === "invalid_type" &&
    (issue.input === null || issue.input === undefined)
  ) {
    // Fix "Invalid input: expected string, received null" error messages,
    // also for missing fields of nested objects
    return "Required";
  }

  return issue.message;
};

type ResolverOptions = {
  // checks across fields, which run once the fields are valid
  refine?: (data: FieldValues, ctx: z.RefinementCtx) => void;
  // turns the valid values into the values that are submitted
  transform?: (data: FieldValues) => FieldValues;
};

// React admin does not support required fields in the schema, so we need to untype the resolver
export const unTypedZodResolver = (
  schema: Schema,
  { refine, transform }: ResolverOptions = {},
) => {
  const fields = getFields(schema.shape);
  // For optional fields, null and empty strings are normalized to null when the field is
  // nullable, so a cleared field is sent as an explicit null on update (an undefined value
  // would be dropped from the PATCH body and leave the old value in place). Optional fields
  // that are not nullable are normalized to undefined. The data provider strips nulls on create.
  const normalizedSchema = z.object(
    Object.fromEntries(
      Object.entries(fields).map(([key, value]) => {
        const fieldSchema = schema.shape[value.source];
        if (value.required) return [key, fieldSchema];
        const empty = isNullable(fieldSchema) ? null : undefined;
        return [
          key,
          z.preprocess(
            (v) => (v === null || v === "" ? empty : v),
            fieldSchema,
          ),
        ];
      }),
    ),
  );

  const refinedSchema = refine
    ? normalizedSchema.superRefine(refine)
    : normalizedSchema;
  const finalSchema = transform
    ? refinedSchema.transform(transform)
    : refinedSchema;

  return zodResolver(finalSchema, {
    error: (issue) => customErrorHandler(schema.shape, issue),
  }) as Resolver<FieldValues>;
};

// A schema is nullable only if it keeps null as null. Checking for success alone is not enough,
// since e.g. z.coerce.number().optional() parses null to 0.
const isNullable = (schema: unknown) => {
  if (typeof schema !== "object" || schema === null || !("safeParse" in schema))
    return false;
  const result = (schema as ZodType<unknown>).safeParse(null);
  return result.success && result.data === null;
};

// Use Zod schema to get the keys of the fields and if they are required.
export const getFields = <T extends ZodRawShape>(schema: T) => {
  return Object.entries(schema).reduce(
    (acc, [key, value]) => {
      const isNullable =
        "safeParse" in value
          ? (value as ZodType<unknown>).safeParse(undefined).success
          : false;
      acc[key as keyof T] = { required: !isNullable, source: key as keyof T };
      return acc;
    },
    {} as Record<keyof T, { required: boolean; source: keyof T }>,
  );
};
