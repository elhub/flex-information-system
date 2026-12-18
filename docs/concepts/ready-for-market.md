# Ready for Market

Before a service provider can use a service providing group (SPG) in the market,
the SPG must be ready. We can check if an SPG is ready to deliver a specific
product type to a specific SO.

This document contains a checklist for when an SPG is considered ready for
market. A prerequisite for that is understanding how to read and understand the
status of the resources in the FIS.

## Status and timestamps

Many resources in the register have a status and an associated timestamp. For
example a
[service providing group product application](../resources/service_providing_group_product_application.md)
has the fields `status` and `prequalified_at`.

A status field represents the current stage of the approval processes of
resources. This means different things for different resources, and includes:

* approval
* qualification
* prequalification
* verification

A status has a finite set of possible values such as `requested`, `prequalification`
and `prequalified`.

The timestamp indicates when the SPG was last
approved. This timestamp should be used to determine whether an SPG is
considered approved, as the status itself may change for various reasons.

If the approval of an SPG is withdrawn, the SO must update the status
accordingly and remove the timestamp.

Timestamps provide additional information about when specific events occurred.
They serve different purposes and can be divided into three categories: **process
timestamps**, **approval timestamps**, and **expiration timestamps**.

### Process timestamp

Process timestamps indicate when SPG reaches a specific
stage in the process.

* **requested_at**: Indicates when an SPG product application was requested. The
  timestamp is updated if changes to the application require a new application.
* **complete_at**: Indicates when an SPG product application was marked as
  complete. 

These timestamps are used to track the progress of an application.

Process timestamps do not indicate wether an SPG is approved or ready for
market. 

### Approval timestamp

Approval timestamps indicate when an SPG was last successfully approved,
qualified, prequalified, or verified.

Examples include prequalified_at, and verified_at.

The approval timestamp should be used to determine whether an SPG product
application has been approved, as the status itself may change for various
reasons.

For example, if changes to an SPG require a new prequalification process, the
status may change to prequalification, while the previous prequalified_at timestamp
remains. If the approval of an SPG product application is withdrawn, the SO must
update the status accordingly and remove the relevant approval timestamp.


### Expiration timestamp

Expiration timestamps indicate when an existing prequalification expires.

* **prequalification_expires_at**: Indicates when the prequalification expires.

An existing prequalified_at timestamp does not necessarily mean that the
prequalification is still valid. If the prequalification has expired, the SPG
product application is considered **not ready for market**, even if a
prequalified_at timestamp is present.


### Suspension

[Suspension](./suspension.md) is a temporary state set by SO. Suspension is
added as a separate field on the resources. On product (pre)qualification, this
takes the form of a list of suspended product types. On other resources it is
set as a boolean flag indicating that the resource is suspended. To check if
resource is suspended, these fields must be checked.

### Future checks

In addition to status and suspension checks, there are other things that might
be relevant to check in the future. Some examles are:

* Temporary limits
* Connection with conditions (like connection with conditions, UKT)

## Ready for market checklist

The following is a detailed checklist to verify that _an SPG can deliver a
product type to an SO_. If a step in the checklist results in
`not ready for market`, the SPG is considered not ready, and there is no need to
continue the checklist. If SPG passes a step, then proceed to the next step. If
all steps are passed, the SPG is ready for market.

There are three "levels" that must be checked when considering if a SPG is ready.

* `Service Provider` - The SP owning the SPG
* `Service Providing Group` - The group itself and its grid and product (pre)qualifications
* `Controllable Unit` - The individual units that are part of the SPG

The following sections outline the checklist for each level.

### Service provider checklist

We must check the service provider that owns the SPG.

| # | Process/check                           | Description                                          | Result                                                  |
|---|-----------------------------------------|------------------------------------------------------|---------------------------------------------------------|
| 1 | SP product application status           | Check SP product application status                  | If status is `not_qualified`, then not ready for market |
| 2 | SP product application status timestamp | Check if SP product application timestamp is present | If timestamp is missing, then not ready for market      |
| 3 | SP product suspension                   | Check if SP product is suspended                     | If suspended, then not ready for market                 |

### Service providing group checklist

We must then check the SPG itself.

| # | Process/check                              | Description                                                   | Result                                                                                                                                |
|---|--------------------------------------------|---------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------|
| 1 | SPG status                                 | Check SPG status                                              | If SPG is deactivated, then not ready for market                                                                                      |
| 2 | SPG grid prequalification status           | Check SPG grid prequalification status                        | If SPG grid prequalification status is  `not_approved`, then not ready for market                                                     |
| 3 | SPG grid prequalification status timestamp | Check if grid prequalification timestamp is present           | If timestamp is missing, then not ready for market                                                                                    |
| 4 | SPG grid suspension                        | Check if SPG is suspended                                     | If suspended, then not ready for market                                                                                               |
| 5 | SPG product application status             | Check SPG product application status                          | If SPG product application status is `rejected`, then not ready for market                                                            |
| 6 | SPG product application status timestamps  | Check if one of SPG product application timestamps is present | If status is not `temporary_qualified` and both `prequalified_at` and `verified_at` timestamps are missing, then not ready for market |
| 7 | SPG product supension                      | Check if SPG product is suspended                             | If suspended, then not ready for market                                                                                               |

### Controllable unit checklist

An SPG consists of one or more controllable units. When we check if the SPG is
ready, then we can check that _at least one_ CU is ready.

| # | Process/check                       | Description                          | Result                                                                         |
|---|-------------------------------------|--------------------------------------|--------------------------------------------------------------------------------|
| 1 | CU status                           | Check CU status                      | If CU is deactivated, then not ready for market                                |
| 2 | CU suspension                       | Check if CU is suspended             | If suspended, then not ready for market                                        |
