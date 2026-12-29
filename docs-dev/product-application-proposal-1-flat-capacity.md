# Proposal 1: `application_details` with flat map fields

## FCR-N and FCR-D

```json
{
  "service_providing_group_id": 18,
  "procuring_system_operator_id": 39,
  "product_type_ids": [6, 10],
  "application_details": {
    "kind": "automatic_frequency_containment",
    "service_provider_contact_information": "Kari Nordmann, +47 ...",
    "technical_contact_information": "Ola Nordmann, +47 ...",
    "limited_energy_reservoir": false,
    "variable_production_consumption": true,
    "planned_prequalification_test_date": "2026-12-01",
    "maximum_active_power_up": 12,
    "maximum_active_power_down": 12,
    "disturbance_maximum_active_power_up": 12,
    "disturbance_maximum_active_power_down": 13
  },
  "assessment_details": {
    "kind": "automatic_frequency_containment",
    "approved_maximum_active_power_up": 10,
    "approved_maximum_active_power_down": 10,
    "disturbance_approved_maximum_active_power_up": 10,
    "disturbance_approved_maximum_active_power_down": 11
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
    "kind": "automatic_frequency_containment",
    "service_provider_contact_information": "Kari Nordmann, +47 ...",
    "technical_contact_information": "Ola Nordmann, +47 ...",
    "limited_energy_reservoir": false,
    "variable_production_consumption": true,
    "planned_prequalification_test_date": "2026-12-01",
    "disturbance_maximum_active_power_up": 12
  },
  "assessment_details": {
    "kind": "automatic_frequency_containment",
    "disturbance_approved_maximum_active_power_up": 10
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
    "kind": "manual_frequency_restoration",
    "maximum_active_power_up": 150,
    "maximum_active_power_down": 150,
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
  "application_details": {
    "kind": "manual_frequency_restoration",
    "maximum_active_power_up": 150,
    "maximum_active_power_down": 150,
    "disturbance_maximum_active_power_up": 100,
    "disturbance_maximum_active_power_down": 100,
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
  "application_details": {
    "kind": "manual_frequency_restoration",
    "disturbance_maximum_active_power_up": 100,
    "disturbance_maximum_active_power_down": 100,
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
        # FCR-N: required if FCR-N is applied for, up and down must be equal
        maximum_active_power_up: { $ref: "#/components/schemas/active_power" }
        maximum_active_power_down: { $ref: "#/components/schemas/active_power" }
        # FCR-D: at least one direction if FCR-D is applied for
        disturbance_maximum_active_power_up: { $ref: "#/components/schemas/active_power" }
        disturbance_maximum_active_power_down: { $ref: "#/components/schemas/active_power" }
    spgpa_application_details_mfrr:
      type: object
      additionalProperties: false
      required: [kind]
      properties:
        kind:
          type: string
          const: manual_frequency_restoration
        # mFRR: required if mFRR is applied for
        maximum_active_power_up: { $ref: "#/components/schemas/active_power" }
        maximum_active_power_down: { $ref: "#/components/schemas/active_power" }
        # mFRR-D: required if mFRR-D is applied for
        disturbance_maximum_active_power_up: { $ref: "#/components/schemas/active_power" }
        disturbance_maximum_active_power_down: { $ref: "#/components/schemas/active_power" }
        # ramping only applies to mFRR, required if mFRR is applied for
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
    spgpa_assessment_details_fcr:
      type: object
      additionalProperties: false
      required: [kind]
      properties:
        kind:
          type: string
          const: automatic_frequency_containment
        approved_maximum_active_power_up: { $ref: "#/components/schemas/active_power" }
        approved_maximum_active_power_down: { $ref: "#/components/schemas/active_power" }
        disturbance_approved_maximum_active_power_up: { $ref: "#/components/schemas/active_power" }
        disturbance_approved_maximum_active_power_down: { $ref: "#/components/schemas/active_power" }
    spgpa_application_details:
      oneOf:
        - $ref: "#/components/schemas/spgpa_application_details_fcr"
        - $ref: "#/components/schemas/spgpa_application_details_mfrr"
      discriminator:
        propertyName: kind
        mapping:
          automatic_frequency_containment: "#/components/schemas/spgpa_application_details_fcr"
          manual_frequency_restoration: "#/components/schemas/spgpa_application_details_mfrr"
    spgpa_assessment_details:
      oneOf:
        - $ref: "#/components/schemas/spgpa_assessment_details_fcr"
      discriminator:
        propertyName: kind
        mapping:
          automatic_frequency_containment: "#/components/schemas/spgpa_assessment_details_fcr"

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
      description: The kind of application_details used for this product type.
      type: string
      enum:
        - automatic_frequency_containment
        - manual_frequency_restoration
```
