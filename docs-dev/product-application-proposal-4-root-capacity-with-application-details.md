# Proposal 4: map at root level and `application_details` with `kind`

## FCR-N and FCR-D

```json
{
  "service_providing_group_id": 18,
  "procuring_system_operator_id": 39,
  "product_type_ids": [6, 10],
  "maximum_active_power": {
    "automatic_frequency_containment_normal": { "up": 12, "down": 12 },
    "automatic_frequency_containment_disturbance": { "up": 12, "down": 13 }
  },
  "application_details": {
    "kind": "automatic_frequency_containment",
    "service_provider_contact_information": "Kari Nordmann, +47 ...",
    "technical_contact_information": "Ola Nordmann, +47 ...",
    "limited_energy_reservoir": false,
    "variable_production_consumption": true,
    "planned_prequalification_test_date": "2026-12-01"
  },
  "approved_maximum_active_power": {
    "automatic_frequency_containment_normal": { "up": 10, "down": 10 },
    "automatic_frequency_containment_disturbance": { "up": 10, "down": 11 }
  }
}
```

## FCR-D only

```json
{
  "service_providing_group_id": 18,
  "procuring_system_operator_id": 39,
  "product_type_ids": [10],
  "maximum_active_power": {
    "automatic_frequency_containment_disturbance": { "up": 12 }
  },
  "application_details": {
    "kind": "automatic_frequency_containment",
    "service_provider_contact_information": "Kari Nordmann, +47 ...",
    "technical_contact_information": "Ola Nordmann, +47 ...",
    "limited_energy_reservoir": false,
    "variable_production_consumption": true,
    "planned_prequalification_test_date": "2026-12-01"
  },
  "approved_maximum_active_power": {
    "automatic_frequency_containment_disturbance": { "up": 10 }
  }
}
```

## mFRR only

```json
{
  "service_providing_group_id": 18,
  "procuring_system_operator_id": 39,
  "product_type_ids": [8],
  "maximum_active_power": {
    "manual_frequency_restoration": { "up": 150, "down": 150 }
  },
  "application_details": {
    "kind": "manual_frequency_restoration",
    "ramping_capability": "partial",
    "ramping_description": "Units are connected one by one.",
    "additional_information": "Available on weekdays only."
  }
}
```

## mFRR and mFRR-D

```json
{
  "service_providing_group_id": 18,
  "procuring_system_operator_id": 39,
  "product_type_ids": [8, 9],
  "maximum_active_power": {
    "manual_frequency_restoration": { "up": 150, "down": 150 },
    "manual_frequency_restoration_disturbance": { "up": 100, "down": 100 }
  },
  "application_details": {
    "kind": "manual_frequency_restoration",
    "ramping_capability": "partial",
    "ramping_description": "Units are connected one by one.",
    "additional_information": "Available on weekdays only."
  }
}
```

## mFRR-D only

```json
{
  "service_providing_group_id": 18,
  "procuring_system_operator_id": 39,
  "product_type_ids": [9],
  "maximum_active_power": {
    "manual_frequency_restoration_disturbance": { "up": 100, "down": 100 }
  },
  "application_details": {
    "kind": "manual_frequency_restoration",
    "additional_information": "Available on weekdays only."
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
        - kind
        - service_provider_contact_information
        - technical_contact_information
        - limited_energy_reservoir
        - variable_production_consumption
        - planned_prequalification_test_date
      properties:
        kind:
          type: string
          const: automatic_frequency_containment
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
      required: [kind]
      properties:
        kind:
          type: string
          const: manual_frequency_restoration
        ramping_capability:
          type: string
          enum: [always, partial, never]
        ramping_description:
          type: string
          format: text
        additional_information:
          type: string
          format: text
          maxLength: 512
    spgpa_application_details:
      oneOf:
        - $ref: "#/components/schemas/spgpa_application_details_fcr"
        - $ref: "#/components/schemas/spgpa_application_details_mfrr"
      discriminator:
        propertyName: kind
        mapping:
          automatic_frequency_containment: "#/components/schemas/spgpa_application_details_fcr"
          manual_frequency_restoration: "#/components/schemas/spgpa_application_details_mfrr"

# resources.yml
service_providing_group_product_application:
  properties:
    # the other fields of the application are unchanged
    maximum_active_power:
      $ref: "#/components/schemas/spgpa_maximum_active_power"
    approved_maximum_active_power:
      $ref: "#/components/schemas/spgpa_maximum_active_power"
    application_details:
      $ref: "#/components/schemas/spgpa_application_details"

product_type:
  properties:
    application_kind:
      description: The kind of application_details used for this product type.
      type: string
      enum:
        - automatic_frequency_containment
        - manual_frequency_restoration
```
