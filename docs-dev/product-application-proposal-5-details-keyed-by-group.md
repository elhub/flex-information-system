# Proposal 5: `application_details` keyed by group, without `kind`

## FCR-N and FCR-D

```json
{
  "service_providing_group_id": 18,
  "procuring_system_operator_id": 39,
  "product_type_ids": [6, 10],
  "application_details": {
    "maximum_active_power": {
      "automatic_frequency_containment_normal": { "up": 12, "down": 12 },
      "automatic_frequency_containment_disturbance": { "up": 12, "down": 13 }
    },
    "additional_information": "Available on weekdays only.",
    "automatic_frequency_containment": {
      "service_provider_contact_information": "Kari Nordmann, +47 ...",
      "technical_contact_information": "Ola Nordmann, +47 ...",
      "limited_energy_reservoir": false,
      "variable_production_consumption": true,
      "planned_prequalification_test_date": "2026-12-01"
    }
  },
  "assessment_details": {
    "approved_maximum_active_power": {
      "automatic_frequency_containment_normal": { "up": 10, "down": 10 },
      "automatic_frequency_containment_disturbance": { "up": 10, "down": 11 }
    }
  }
}
```

## FCR-D only

```json
{
  "service_providing_group_id": 18,
  "procuring_system_operator_id": 39,
  "product_type_ids": [10],
  "application_details": {
    "maximum_active_power": {
      "automatic_frequency_containment_disturbance": { "up": 12 }
    },
    "additional_information": "Available on weekdays only.",
    "automatic_frequency_containment": {
      "service_provider_contact_information": "Kari Nordmann, +47 ...",
      "technical_contact_information": "Ola Nordmann, +47 ...",
      "limited_energy_reservoir": false,
      "variable_production_consumption": true,
      "planned_prequalification_test_date": "2026-12-01"
    }
  },
  "assessment_details": {
    "approved_maximum_active_power": {
      "automatic_frequency_containment_disturbance": { "up": 10 }
    }
  }
}
```

## mFRR only

```json
{
  "service_providing_group_id": 18,
  "procuring_system_operator_id": 39,
  "product_type_ids": [8],
  "application_details": {
    "maximum_active_power": {
      "manual_frequency_restoration": { "up": 150, "down": 150 }
    },
    "additional_information": "Available on weekdays only.",
    "manual_frequency_restoration": {
      "ramping_capability": "partial",
      "ramping_description": "Units are connected one by one."
    }
  }
}
```

## mFRR and mFRR-D

```json
{
  "service_providing_group_id": 18,
  "procuring_system_operator_id": 39,
  "product_type_ids": [8, 9],
  "application_details": {
    "maximum_active_power": {
      "manual_frequency_restoration": { "up": 150, "down": 150 },
      "manual_frequency_restoration_disturbance": { "up": 100, "down": 100 }
    },
    "additional_information": "Available on weekdays only.",
    "manual_frequency_restoration": {
      "ramping_capability": "partial",
      "ramping_description": "Units are connected one by one."
    }
  }
}
```

## mFRR-D only

```json
{
  "service_providing_group_id": 18,
  "procuring_system_operator_id": 39,
  "product_type_ids": [9],
  "application_details": {
    "maximum_active_power": {
      "manual_frequency_restoration_disturbance": { "up": 100, "down": 100 }
    },
    "additional_information": "Available on weekdays only."
  }
}
```

## FCR-N and mFRR

```json
{
  "service_providing_group_id": 18,
  "procuring_system_operator_id": 39,
  "product_type_ids": [6, 8],
  "application_details": {
    "maximum_active_power": {
      "automatic_frequency_containment_normal": { "up": 12, "down": 12 },
      "manual_frequency_restoration": { "up": 150, "down": 150 }
    },
    "additional_information": "Available on weekdays only.",
    "automatic_frequency_containment": {
      "service_provider_contact_information": "Kari Nordmann, +47 ...",
      "technical_contact_information": "Ola Nordmann, +47 ...",
      "limited_energy_reservoir": false,
      "variable_production_consumption": true,
      "planned_prequalification_test_date": "2026-12-01"
    },
    "manual_frequency_restoration": {
      "ramping_capability": "partial",
      "ramping_description": "Units are connected one by one."
    }
  },
  "assessment_details": {
    "approved_maximum_active_power": {
      "automatic_frequency_containment_normal": { "up": 10, "down": 10 }
    }
  }
}
```

## FCR-N, FCR-D, mFRR and mFRR-D

```json
{
  "service_providing_group_id": 18,
  "procuring_system_operator_id": 39,
  "product_type_ids": [6, 10, 8, 9],
  "application_details": {
    "maximum_active_power": {
      "automatic_frequency_containment_normal": { "up": 12, "down": 12 },
      "automatic_frequency_containment_disturbance": { "up": 12, "down": 13 },
      "manual_frequency_restoration": { "up": 150, "down": 150 },
      "manual_frequency_restoration_disturbance": { "up": 100, "down": 100 }
    },
    "additional_information": "Available on weekdays only.",
    "automatic_frequency_containment": {
      "service_provider_contact_information": "Kari Nordmann, +47 ...",
      "technical_contact_information": "Ola Nordmann, +47 ...",
      "limited_energy_reservoir": false,
      "variable_production_consumption": true,
      "planned_prequalification_test_date": "2026-12-01"
    },
    "manual_frequency_restoration": {
      "ramping_capability": "partial",
      "ramping_description": "Units are connected one by one."
    }
  },
  "assessment_details": {
    "approved_maximum_active_power": {
      "automatic_frequency_containment_normal": { "up": 10, "down": 10 },
      "automatic_frequency_containment_disturbance": { "up": 10, "down": 11 }
    }
  }
}
```

## API specification

```yaml
# openapi-api-base.yml
components:
  schemas:
    active_power:
      description: Active power in kilowatts.
      type: number
      format: decimal
      minimum: 0
      maximum: 999999.999
      multipleOf: 0.001
      example: 150.5
    active_power_both_directions:
      type: object
      additionalProperties: false
      required: [up, down]
      properties:
        up: { $ref: "#/components/schemas/active_power" }
        down: { $ref: "#/components/schemas/active_power" }
    active_power_any_direction:
      type: object
      additionalProperties: false
      minProperties: 1
      properties:
        up: { $ref: "#/components/schemas/active_power" }
        down: { $ref: "#/components/schemas/active_power" }
    spgpa_maximum_active_power:
      type: object
      additionalProperties: false
      minProperties: 1
      properties:
        automatic_frequency_containment_normal:
          $ref: "#/components/schemas/active_power_both_directions"
        automatic_frequency_containment_disturbance:
          $ref: "#/components/schemas/active_power_any_direction"
        manual_frequency_restoration:
          $ref: "#/components/schemas/active_power_any_direction"
        manual_frequency_restoration_disturbance:
          $ref: "#/components/schemas/active_power_any_direction"
    spgpa_application_details_fcr:
      type: object
      additionalProperties: false
      required:
        - service_provider_contact_information
        - technical_contact_information
        - limited_energy_reservoir
        - variable_production_consumption
        - planned_prequalification_test_date
      properties:
        service_provider_contact_information:
          type: string
          format: text
        technical_contact_information:
          type: string
          format: text
        limited_energy_reservoir:
          type: boolean
        variable_production_consumption:
          type: boolean
        planned_prequalification_test_date:
          type: string
          format: date
    spgpa_application_details_mfrr:
      type: object
      additionalProperties: false
      required: [ramping_capability, ramping_description]
      properties:
        ramping_capability:
          type: string
          enum: [always, partial, never]
        ramping_description:
          type: string
          format: text
    spgpa_application_details:
      type: object
      additionalProperties: false
      required: [maximum_active_power]
      properties:
        maximum_active_power:
          $ref: "#/components/schemas/spgpa_maximum_active_power"
        additional_information:
          type: string
          format: text
          maxLength: 512
        # present if an FCR product type is applied for
        automatic_frequency_containment:
          $ref: "#/components/schemas/spgpa_application_details_fcr"
        # present if mFRR is applied for, not for mFRR-D alone
        manual_frequency_restoration:
          $ref: "#/components/schemas/spgpa_application_details_mfrr"
    spgpa_assessment_details:
      type: object
      additionalProperties: false
      required: [approved_maximum_active_power]
      properties:
        approved_maximum_active_power:
          $ref: "#/components/schemas/spgpa_maximum_active_power"

# resources.yml
service_providing_group_product_application:
  properties:
    application_details:
      $ref: "#/components/schemas/spgpa_application_details"
    assessment_details:
      $ref: "#/components/schemas/spgpa_assessment_details"

product_type:
  properties:
    application_kind:
      description: The key in application_details for this product type.
      type: string
      enum:
        - automatic_frequency_containment
        - manual_frequency_restoration
```

## For comparison: `anyOf` with `kinds`

Slik ville FCR-N og mFRR sett ut med `anyOf` i stedet for nøkler per gruppe.
`kind` er en liste (`kinds`), og feltene til begge variantene ligger flatt i
samme objekt.

```json
{
  "service_providing_group_id": 18,
  "procuring_system_operator_id": 39,
  "product_type_ids": [6, 8],
  "application_details": {
    "kinds": ["automatic_frequency_containment", "manual_frequency_restoration"],
    "maximum_active_power": {
      "automatic_frequency_containment_normal": { "up": 12, "down": 12 },
      "manual_frequency_restoration": { "up": 150, "down": 150 }
    },
    "additional_information": "Available on weekdays only.",
    "service_provider_contact_information": "Kari Nordmann, +47 ...",
    "technical_contact_information": "Ola Nordmann, +47 ...",
    "limited_energy_reservoir": false,
    "variable_production_consumption": true,
    "planned_prequalification_test_date": "2026-12-01",
    "ramping_capability": "partial",
    "ramping_description": "Units are connected one by one."
  }
}
```

## API specification with `anyOf`

```yaml
# openapi-api-base.yml
components:
  schemas:
    active_power:
      description: Active power in kilowatts.
      type: number
      format: decimal
      minimum: 0
      maximum: 999999.999
      multipleOf: 0.001
      example: 150.5
    active_power_both_directions:
      type: object
      additionalProperties: false
      required: [up, down]
      properties:
        up: { $ref: "#/components/schemas/active_power" }
        down: { $ref: "#/components/schemas/active_power" }
    active_power_any_direction:
      type: object
      additionalProperties: false
      minProperties: 1
      properties:
        up: { $ref: "#/components/schemas/active_power" }
        down: { $ref: "#/components/schemas/active_power" }
    spgpa_maximum_active_power:
      type: object
      additionalProperties: false
      minProperties: 1
      properties:
        automatic_frequency_containment_normal:
          $ref: "#/components/schemas/active_power_both_directions"
        automatic_frequency_containment_disturbance:
          $ref: "#/components/schemas/active_power_any_direction"
        manual_frequency_restoration:
          $ref: "#/components/schemas/active_power_any_direction"
        manual_frequency_restoration_disturbance:
          $ref: "#/components/schemas/active_power_any_direction"
    spgpa_application_details_fcr:
      type: object
      required:
        - kinds
        - service_provider_contact_information
        - technical_contact_information
        - limited_energy_reservoir
        - variable_production_consumption
        - planned_prequalification_test_date
      properties:
        kinds:
          type: array
          items:
            enum: [automatic_frequency_containment, manual_frequency_restoration]
        service_provider_contact_information:
          type: string
          format: text
        technical_contact_information:
          type: string
          format: text
        limited_energy_reservoir:
          type: boolean
        variable_production_consumption:
          type: boolean
        planned_prequalification_test_date:
          type: string
          format: date
    spgpa_application_details_mfrr:
      type: object
      required: [kinds, ramping_capability, ramping_description]
      properties:
        kinds:
          type: array
          items:
            enum: [automatic_frequency_containment, manual_frequency_restoration]
        ramping_capability:
          type: string
          enum: [always, partial, never]
        ramping_description:
          type: string
          format: text
    spgpa_application_details:
      anyOf:
        - $ref: "#/components/schemas/spgpa_application_details_fcr"
        - $ref: "#/components/schemas/spgpa_application_details_mfrr"
```
