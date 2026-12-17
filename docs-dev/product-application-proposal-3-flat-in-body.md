# Proposal 3: flat in the application body, map per product type

## FCR-N and FCR-D

```json
{
  "service_providing_group_id": 18,
  "procuring_system_operator_id": 39,
  "product_type_ids": [6, 10],
  "service_provider_contact_information": "Kari Nordmann, +47 ...",
  "technical_contact_information": "Ola Nordmann, +47 ...",
  "limited_energy_reservoir": false,
  "variable_production_consumption": true,
  "planned_prequalification_test_date": "2026-12-01",
  "maximum_active_power": {
    "automatic_frequency_containment_normal": { "up": 12, "down": 12 },
    "automatic_frequency_containment_disturbance": { "up": 12, "down": 13 }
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
  "service_provider_contact_information": "Kari Nordmann, +47 ...",
  "technical_contact_information": "Ola Nordmann, +47 ...",
  "limited_energy_reservoir": false,
  "variable_production_consumption": true,
  "planned_prequalification_test_date": "2026-12-01",
  "maximum_active_power": {
    "automatic_frequency_containment_disturbance": { "up": 12 }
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
  "ramping_capability": "partial",
  "ramping_description": "Units are connected one by one.",
  "additional_information": "Available on weekdays only."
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
  "ramping_capability": "partial",
  "ramping_description": "Units are connected one by one.",
  "additional_information": "Available on weekdays only."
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
  "additional_information": "Available on weekdays only."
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

# resources.yml
service_providing_group_product_application:
  properties:
    # the other fields of the application are unchanged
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
    maximum_active_power:
      $ref: "#/components/schemas/spgpa_maximum_active_power"
    approved_maximum_active_power:
      $ref: "#/components/schemas/spgpa_maximum_active_power"
```
