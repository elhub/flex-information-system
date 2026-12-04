# Product application details: modelling alternatives

Proposal for comparing ways to model the product-specific data of an
application (`application_details` and `assessment_details`) when FCR-N and
FCR-D are added, and when mFRR and mFRR-D may be combined later.

## Why this document

The assumptions are FCR-N and FCR-D as separate product types, and a `kind`
that identifies a **variant**. Two questions are open, and they interact:

1. How to model "one application, several products with partly shared and
   partly product-specific data". This document lists the options, so the
   decision is made with all of them visible.
2. **mFRR and mFRR-D** may be combined later, and can have different
   capacity. Capacity and ramping are therefore product-specific.

## What the model has to handle

| Need | Example |
| --- | --- |
| Shared data, entered once | FCR: contact information, `limited_energy_reservoir`, test date |
| Product-specific data, can differ per product | FCR-N and FCR-D capacity |
| Different rules per product | FCR-N up = down, FCR-D at least one direction |
| Assessment per product | approved power per applied-for product |
| Several product types in one application | FCR-N + FCR-D, maybe mFRR + mFRR-D |
| Fields only some products have | mFRR ramping, not for mFRR-D |

## Options

Four options are compared. Each is shown for **FCR-N + FCR-D**, and mFRR +
mFRR-D is covered in its own section below.

### Option 1: Sections per product

Shared fields at the top level, one nested object per product. The products
applied for are given by `product_type_ids`, and the sections must match it.

```json
"application_details": {
  "kind": "automatic_frequency_containment",
  "limited_energy_reservoir": false,
  "fcr_n": { "maximum_active_power_up": 1000, "maximum_active_power_down": 1000 },
  "fcr_d": { "maximum_active_power_up": 800,  "maximum_active_power_down": 600 }
}
```

**Variant: section names are the product type `business_id`.** The sections
could be named after the product types, for example
`automatic_frequency_containment` and
`automatic_frequency_containment_disturbance`, instead of `fcr_n` and `fcr_d`.

* ✅ Validation is a direct check of section keys against `product_type_ids`,
  and `ProductVariant` needs no section-to-product map.
* ✅ Generic code can loop over `product_type_ids` and look up the section.
* ⚠️ FCR-N's `business_id` is the same as the variant `kind`, so
  `"kind": "automatic_frequency_containment"` would contain a section with the
  same name, which hides that it is FCR-N only.
* ⚠️ Long names to write by hand and in generated Kotlin properties.
* ⚠️ The API shape depends on `business_id`, so a rename breaks clients.
* Renaming the FCR-N `business_id` (for example to
  `frequency_containment_normal`) would remove the collision, but changes a
  stable id.

Short names cost one line per product in `ProductVariant`, and a unit test can
check that every product type of a variant has a section.

### Option 2: Flat with product prefixes

```json
"application_details": {
  "kind": "automatic_frequency_containment",
  "limited_energy_reservoir": false,
  "fcr_n_maximum_active_power_up": 1000,
  "fcr_n_maximum_active_power_down": 1000,
  "fcr_d_maximum_active_power_up": 800,
  "fcr_d_maximum_active_power_down": 600
}
```

### Option 3: `shared` and `products` map (sections made explicit)

Like option 1, but shared and product data are in separate containers, and
products are keyed by product type `business_id`. Top level contains no
product-specific fields at all.

```json
"application_details": {
  "kind": "automatic_frequency_containment",
  "shared": { "limited_energy_reservoir": false, "...": "..." },
  "products": {
    "automatic_frequency_containment": {
      "maximum_active_power_up": 1000,
      "maximum_active_power_down": 1000
    },
    "automatic_frequency_containment_disturbance": {
      "maximum_active_power_up": 800,
      "maximum_active_power_down": 600
    }
  }
}
```

`products` keys can be checked directly against `product_type_ids`, and the
same layout works for every variant, including mFRR.

### Option 4: Field first, product inside

The capacity field is the top-level key and the product is nested inside it.
Shared fields stay at the top level next to them.

```json
"application_details": {
  "kind": "automatic_frequency_containment",
  "limited_energy_reservoir": false,
  "maximum_active_power_up":   { "fcr_n": 1000, "fcr_d": 800 },
  "maximum_active_power_down": { "fcr_n": 1000, "fcr_d": 600 }
}
```

The assessment follows the same pattern
(`approved_maximum_active_power_up: { "fcr_n": 900, "fcr_d": 700 }`). This only
fits fields that every product in the variant has. Product-specific fields
would still need another pattern.

## Comparison

| | 1. Sections | 2. Flat prefixes | 3. `shared` + `products` | 4. Field first |
| --- | --- | --- | --- | --- |
| Shared data entered once | ✅ | ✅ | ✅ | ✅ |
| Filling in the API | ⚠️ nested per product | ✅ one level | ⚠️ nested two levels | ⚠️ nested per field |
| Per-product rules (FCR-N equal, FCR-D one of) | ✅ in section schema | ⚠️ Kotlin and zod refine | ✅ in schema per product | ❌ Kotlin and zod refine, across two maps |
| Must match `product_type_ids` | ⚠️ Kotlin check per section | ⚠️ Kotlin check per field | ⚠️ Kotlin check on keys | ⚠️ Kotlin check on keys in every map |
| Same pattern for all variants | ✅ yes | ✅ yes | ✅ yes | ⚠️ only for fields all products have |
| Consistent with `notice.data` (flat) | ⚠️ new pattern | ✅ same | ⚠️ new pattern | ⚠️ new pattern |
| Generated types (TS, Kotlin) | ⚠️ nested optional | ✅ flat | ⚠️ a keyed map is awkward in Fabrikt, optional properties work better | ⚠️ nested optional |
| Adding more products later | ✅ new section | ⚠️ top level grows | ✅ new key | ⚠️ new key in every map, and a product with other fields doesn't fit |

All four keep `product_type_ids`, one status per application and one row, so
they differ only in the **shape of the JSON**.

## mFRR and mFRR-D

mFRR applications can later be applied for together with mFRR-D. The
Statnett application form for mFRR and mFRR-D, and a clarification, give this
picture:

| Question | Answer |
| --- | --- |
| Can both be applied for in one application? | ✅ mFRR, mFRR-D or both ("Ønsket marked (kan velge begge)") |
| Separate capacity per market? | ✅ **Yes, it can differ** (clarified, the form itself has one capacity field) |
| Can mFRR-D be applied for alone? | ✅ Yes |
| Ramping questions | mFRR only. The exemption "gjelder ikke mFRR-D" |
| Additional information | One field for the whole application |

The capacity differs per product and ramping only applies to mFRR, so both are
**product-specific**. That makes the mFRR variant use sections, like FCR.

### Proposed model: a section per product

Shared fields at the top level, product-specific fields in a section per
product. The section is present if and only if the product type is in
`product_type_ids`.

```json
"application_details": {
  "kind": "manual_frequency_restoration",
  "additional_information": "Available on weekdays only.",
  "mfrr": {
    "maximum_active_power_up": 150,
    "maximum_active_power_down": 150,
    "ramping_capability": "partial",
    "ramping_description": "Units are connected one by one."
  },
  "mfrr_d": {
    "maximum_active_power_up": 100,
    "maximum_active_power_down": 100
  }
}
```

| Applied for | `mfrr` section | `mfrr_d` section |
| --- | --- | --- |
| mFRR | required | not allowed |
| mFRR-D | not allowed | required |
| mFRR + mFRR-D | required | required |

mFRR-D has no ramping fields, so its section only has the capacity.

* ✅ The same pattern as FCR, with the rules in the schema (required
  sections, ramping required for mFRR).
* ✅ Different capacity per product, and mFRR-D alone, need no special cases.
* ⚠️ The mFRR variant is not flat, and has two levels like FCR.
* ⚠️ `additional_information` could stay at the top level or be a regular column
  on the application, since it is common for all products (see the open
  questions).

### How the other layout options handle it

The same application with mFRR and mFRR-D, different capacity:

**Option 2: flat with prefixes.**

```json
"mfrr_maximum_active_power_up": 150,
"mfrr_maximum_active_power_down": 150,
"mfrr_ramping_capability": "partial",
"mfrr_d_maximum_active_power_up": 100,
"mfrr_d_maximum_active_power_down": 100
```

**Option 3: `shared` + `products`.**

```json
"shared": { "additional_information": "..." },
"products": {
  "manual_frequency_restoration": {
    "maximum_active_power_up": 150,
    "maximum_active_power_down": 150,
    "ramping_capability": "partial"
  },
  "manual_frequency_restoration_disruption": {
    "maximum_active_power_up": 100,
    "maximum_active_power_down": 100
  }
}
```

**Option 4: field first.** The capacity fits, but ramping, which only mFRR
has, does not, and needs another pattern.

```json
"maximum_active_power_up":   { "mfrr": 150, "mfrr_d": 100 },
"maximum_active_power_down": { "mfrr": 150, "mfrr_d": 100 },
"mfrr": { "ramping_capability": "partial", "ramping_description": "..." }
```

Since product-specific fields exist (ramping), option 4 ends up as a mix of two
patterns, which is a strong argument against it.

## Recommendation

1. **Use option 1 (sections)** for both FCR and mFRR. Capacity and ramping
   are product-specific, and the per-product rules (FCR-N equal, FCR-D one of,
   ramping required for mFRR) go into the section schemas. Flat (2) gives up
   the schema-level rules. Option 3 gives a uniform pattern, but adds a
   nesting level and a keyed map that generates less well. Option 4 spreads
   the rules over several maps and doesn't fit fields only one product has,
   like ramping.
2. **mFRR gets sections `mfrr` and `mfrr_d`**, with ramping only in `mfrr`.
   The section rule is then the same as for FCR.
3. **Keep fields shared by all products of a variant at the top level of that
   variant**, for example the FCR contact information, and the fields shared
   by all product types, like `additional_information`, in a place common to
   all variants. See the open questions.

## Open questions

### mFRR and mFRR-D questions

1. Should the mFRR variant have sections for mFRR and mFRR-D from the start, or
   should mFRR-D be added when it is needed?

### All product types

1. `additional_information` is common for all product types, also those without
   a variant. Should it be in the details at the top level of each variant,
   or be a regular column on the application?

### Layout

1. Should the sections be named by short names (`fcr_n`) or by product type
   `business_id`? See the variant under option 1.
