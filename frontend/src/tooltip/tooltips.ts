// AUTO-GENERATED FILE (scripts/resources_to_intl.py)

export const tooltips = {
  "controllable_unit.id": "Unique surrogate key.",
  "controllable_unit.business_id":
    "Unique business identifier for the controllable unit.",
  "controllable_unit.name": "Free text name of the controllable unit.",
  "controllable_unit.start_date":
    "The usage date when the controllable unit is first active.",
  "controllable_unit.status": "The status of the controllable unit.",
  "controllable_unit.regulation_direction":
    "The regulation direction of the controllable unit. `up` means it can be used to increase production or decrease consumption, while `down` means to decrease production or increase consumption.",
  "controllable_unit.maximum_active_power":
    "Maximum continuous active power (flexible power) that the controllable unit can produce or consume, i.e. deliver for balancing and congestion services, in kilowatts.",
  "controllable_unit.is_small":
    "Whether the controllable unit is small or not, following NCDR. Current threshold for this to be true is <= 50 kW of flexible power.",
  "controllable_unit.accounting_point_id":
    "Reference to the accounting point that the controllable unit is connected to.",
  "controllable_unit.additional_information":
    "Free text field for extra information about the controllable unit if needed.",
  "controllable_unit.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "controllable_unit.recorded_by": "The identity that recorded the resource.",
  "controllable_unit_history.id": "Unique surrogate identifier.",
  "controllable_unit_history.business_id":
    "Unique business identifier for the controllable unit.",
  "controllable_unit_history.name": "Free text name of the controllable unit.",
  "controllable_unit_history.start_date":
    "The usage date when the controllable unit is first active.",
  "controllable_unit_history.status": "The status of the controllable unit.",
  "controllable_unit_history.regulation_direction":
    "The regulation direction of the controllable unit. `up` means it can be used to increase production or decrease consumption, while `down` means to decrease production or increase consumption.",
  "controllable_unit_history.maximum_active_power":
    "Maximum continuous active power (flexible power) that the controllable unit can produce or consume, i.e. deliver for balancing and congestion services, in kilowatts.",
  "controllable_unit_history.is_small":
    "Whether the controllable unit is small or not, following NCDR. Current threshold for this to be true is <= 50 kW of flexible power.",
  "controllable_unit_history.accounting_point_id":
    "Reference to the accounting point that the controllable unit is connected to.",
  "controllable_unit_history.additional_information":
    "Free text field for extra information about the controllable unit if needed.",
  "controllable_unit_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "controllable_unit_history.recorded_by":
    "The identity that recorded the resource.",
  "controllable_unit_history.controllable_unit_id":
    "Unique surrogate identifier.",
  "controllable_unit_history.replaced_at": "When the resource was replaced.",
  "controllable_unit_history.replaced_by":
    "The identity that replaced the resource.",
  "controllable_unit_suspension.id": "Unique surrogate identifier.",
  "controllable_unit_suspension.controllable_unit_id":
    "Reference to the suspended controllable unit.",
  "controllable_unit_suspension.impacted_system_operator_id":
    "Reference to the impacted system operator suspending the controllable unit.",
  "controllable_unit_suspension.reason": "The reason for the suspension.",
  "controllable_unit_suspension.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "controllable_unit_suspension.recorded_by":
    "The identity that recorded the resource.",
  "controllable_unit_suspension_history.id": "Unique surrogate identifier.",
  "controllable_unit_suspension_history.controllable_unit_id":
    "Reference to the suspended controllable unit.",
  "controllable_unit_suspension_history.impacted_system_operator_id":
    "Reference to the impacted system operator suspending the controllable unit.",
  "controllable_unit_suspension_history.reason":
    "The reason for the suspension.",
  "controllable_unit_suspension_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "controllable_unit_suspension_history.recorded_by":
    "The identity that recorded the resource.",
  "controllable_unit_suspension_history.controllable_unit_suspension_id":
    "Unique surrogate identifier.",
  "controllable_unit_suspension_history.replaced_at":
    "When the resource was replaced.",
  "controllable_unit_suspension_history.replaced_by":
    "The identity that replaced the resource.",
  "controllable_unit_suspension_comment.id": "Unique surrogate identifier.",
  "controllable_unit_suspension_comment.created_by":
    "The identity that created the comment.",
  "controllable_unit_suspension_comment.visibility":
    "The level of visibility of the comment.",
  "controllable_unit_suspension_comment.content":
    "Free text content of the comment.",
  "controllable_unit_suspension_comment.created_at":
    "When the comment was added to the resource.",
  "controllable_unit_suspension_comment.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "controllable_unit_suspension_comment.recorded_by":
    "The identity that recorded the resource.",
  "controllable_unit_suspension_comment.controllable_unit_suspension_id":
    "Unique surrogate identifier.",
  "controllable_unit_suspension_comment_history.id":
    "Unique surrogate identifier.",
  "controllable_unit_suspension_comment_history.created_by":
    "The identity that created the comment.",
  "controllable_unit_suspension_comment_history.visibility":
    "The level of visibility of the comment.",
  "controllable_unit_suspension_comment_history.content":
    "Free text content of the comment.",
  "controllable_unit_suspension_comment_history.created_at":
    "When the comment was added to the resource.",
  "controllable_unit_suspension_comment_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "controllable_unit_suspension_comment_history.recorded_by":
    "The identity that recorded the resource.",
  "controllable_unit_suspension_comment_history.controllable_unit_suspension_id":
    "Unique surrogate identifier.",
  "controllable_unit_suspension_comment_history.controllable_unit_suspension_comment_id":
    "Comment ID",
  "controllable_unit_suspension_comment_history.replaced_at":
    "When the comment was replaced.",
  "controllable_unit_suspension_comment_history.replaced_by":
    "The identity that replaced the comment.",
  "controllable_unit_service_provider.id": "Unique surrogate key.",
  "controllable_unit_service_provider.controllable_unit_id":
    "Reference to the controllable unit this relation links to a service provider.",
  "controllable_unit_service_provider.service_provider_id":
    "Reference to the `party` (service provider) this relation links to a controllable unit.",
  "controllable_unit_service_provider.end_user_id":
    "Technical ID of the end user behind the accounting point.",
  "controllable_unit_service_provider.contract_reference":
    "The service providers internal reference to the contract with the end user. Typically an internal identifier to a stored document or consent record.",
  "controllable_unit_service_provider.valid_from":
    "The date from which the relation between the controllable unit and the service provider is valid. Midnight aligned on Norwegian timezone.",
  "controllable_unit_service_provider.valid_to":
    "The date until which the relation between the controllable unit and the service provider is valid. Midnight aligned on Norwegian timezone.",
  "controllable_unit_service_provider.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "controllable_unit_service_provider.recorded_by":
    "The identity that recorded the resource.",
  "controllable_unit_service_provider_history.id":
    "Unique surrogate identifier.",
  "controllable_unit_service_provider_history.controllable_unit_id":
    "Reference to the controllable unit this relation links to a service provider.",
  "controllable_unit_service_provider_history.service_provider_id":
    "Reference to the `party` (service provider) this relation links to a controllable unit.",
  "controllable_unit_service_provider_history.end_user_id":
    "Technical ID of the end user behind the accounting point.",
  "controllable_unit_service_provider_history.contract_reference":
    "The service providers internal reference to the contract with the end user. Typically an internal identifier to a stored document or consent record.",
  "controllable_unit_service_provider_history.valid_from":
    "The date from which the relation between the controllable unit and the service provider is valid. Midnight aligned on Norwegian timezone.",
  "controllable_unit_service_provider_history.valid_to":
    "The date until which the relation between the controllable unit and the service provider is valid. Midnight aligned on Norwegian timezone.",
  "controllable_unit_service_provider_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "controllable_unit_service_provider_history.recorded_by":
    "The identity that recorded the resource.",
  "controllable_unit_service_provider_history.controllable_unit_service_provider_id":
    "Unique surrogate identifier.",
  "controllable_unit_service_provider_history.replaced_at":
    "When the resource was replaced.",
  "controllable_unit_service_provider_history.replaced_by":
    "The identity that replaced the resource.",
  "controllable_unit_summary.id":
    "Unique surrogate key (controllable unit ID).",
  "controllable_unit_summary.controllable_unit_id":
    "The ID of the controllable unit this resource is a summary of.",
  "controllable_unit_summary.technical_resource":
    "Aggregated statistics on technical resources belonging to the controllable unit, including counts and maximum active power breakdowns (sum, average, min, max) by category and technology.",
  "service_providing_group_power_per_substation.id":
    "Unique surrogate key (service providing group ID).",
  "service_providing_group_power_per_substation.service_providing_group_id":
    "The ID of the service providing group this resource is a breakdown of.",
  "service_providing_group_power_per_substation.substations":
    "List of per-substation aggregates for the controllable units currently in the service providing group. Each element contains the substation identifier and name, plus controllable unit and technical resource aggregates. An element with null substation fields groups controllable units whose grid location has not yet been assigned.",
  "service_providing_group_grid_prequalification_substation_power.service_providing_group_grid_prequalification_id":
    "The ID of the service providing group grid prequalification.",
  "service_providing_group_grid_prequalification_substation_power.substation_name":
    "Name of the substation.",
  "service_providing_group_grid_prequalification_substation_power.controllable_unit_count":
    "Number of controllable units currently in the service providing group at the substation.",
  "service_providing_group_grid_prequalification_substation_power.maximum_active_power":
    "Sum of the maximum active power of the controllable units currently in the service providing group at the substation, in kW.",
  "service_providing_group_grid_prequalification_substation_power.total_approved_maximum_active_power":
    "Total approved flexible power at the substation, in kW. It is the sum of the maximum active power, as it was at the time of the approval, of the controllable units of all service providing groups with an approved or conditionally approved grid prequalification for the same impacted system operator, each controllable unit counted once. If a controllable unit has been approved more than once, the power at the most recent approval is used. A later change of the maximum active power does not change the approved power. Controllable units added to a group after its approval are not included until the changes are approved. Controllable units without a substation are not included. Zero when nothing is approved.",
  "service_providing_group_summary.id":
    "Unique surrogate key (service providing group ID).",
  "service_providing_group_summary.service_providing_group_id":
    "The ID of the service providing group this resource is a summary of.",
  "service_providing_group_summary.controllable_unit":
    "Aggregated statistics on controllable units currently in the service providing group, including count and maximum active power information (sum, average, min, max).",
  "service_providing_group_summary.technical_resource":
    "Aggregated statistics on technical resources belonging to controllable units with active membership in the service providing group, including counts and maximum active power breakdowns (sum, average, min, max) by category and technology.",
  "service_providing_group.id": "Unique surrogate key.",
  "service_providing_group.name":
    "Free text name of the service providing group.",
  "service_providing_group.service_provider_id":
    "Reference to the `party` (service provider) managing the group.",
  "service_providing_group.bidding_zone":
    "The bidding zone that restricts which CUs that can be added to the group. Also known as scheduling area or price area for TSO.",
  "service_providing_group.status": "The status of the group.",
  "service_providing_group.additional_information":
    "Free text field for extra information about the service providing group if needed.",
  "service_providing_group.created_at":
    "When the service providing group was first created.",
  "service_providing_group.business_id":
    "The business identifier of the service providing group. Format depends on `business_id_type`.",
  "service_providing_group.business_id_type":
    "The type of the business identifier.",
  "service_providing_group.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_history.id": "Unique surrogate identifier.",
  "service_providing_group_history.name":
    "Free text name of the service providing group.",
  "service_providing_group_history.service_provider_id":
    "Reference to the `party` (service provider) managing the group.",
  "service_providing_group_history.bidding_zone":
    "The bidding zone that restricts which CUs that can be added to the group. Also known as scheduling area or price area for TSO.",
  "service_providing_group_history.status": "The status of the group.",
  "service_providing_group_history.additional_information":
    "Free text field for extra information about the service providing group if needed.",
  "service_providing_group_history.created_at":
    "When the service providing group was first created.",
  "service_providing_group_history.business_id":
    "The business identifier of the service providing group. Format depends on `business_id_type`.",
  "service_providing_group_history.business_id_type":
    "The type of the business identifier.",
  "service_providing_group_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_history.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_history.service_providing_group_id":
    "Unique surrogate identifier.",
  "service_providing_group_history.replaced_at":
    "When the resource was replaced.",
  "service_providing_group_history.replaced_by":
    "The identity that replaced the resource.",
  "service_providing_group_membership.id": "Unique surrogate key.",
  "service_providing_group_membership.controllable_unit_id":
    "Reference to the controllable unit this relation links to a service providing group.",
  "service_providing_group_membership.service_providing_group_id":
    "Reference to the service providing group this relation links to a controllable unit.",
  "service_providing_group_membership.valid_from":
    "The date from which the relation between the controllable unit and the service providing group is valid. Midnight aligned on Norwegian timezone.",
  "service_providing_group_membership.valid_to":
    "The date until which the relation between the controllable unit and the service providing group is valid. Midnight aligned on Norwegian timezone.",
  "service_providing_group_membership.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_membership.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_membership_history.id":
    "Unique surrogate identifier.",
  "service_providing_group_membership_history.controllable_unit_id":
    "Reference to the controllable unit this relation links to a service providing group.",
  "service_providing_group_membership_history.service_providing_group_id":
    "Reference to the service providing group this relation links to a controllable unit.",
  "service_providing_group_membership_history.valid_from":
    "The date from which the relation between the controllable unit and the service providing group is valid. Midnight aligned on Norwegian timezone.",
  "service_providing_group_membership_history.valid_to":
    "The date until which the relation between the controllable unit and the service providing group is valid. Midnight aligned on Norwegian timezone.",
  "service_providing_group_membership_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_membership_history.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_membership_history.service_providing_group_membership_id":
    "Unique surrogate identifier.",
  "service_providing_group_membership_history.replaced_at":
    "When the resource was replaced.",
  "service_providing_group_membership_history.replaced_by":
    "The identity that replaced the resource.",
  "service_providing_group_grid_prequalification.id": "Unique surrogate key.",
  "service_providing_group_grid_prequalification.service_providing_group_id":
    "Reference to the service providing group whose grid prequalification is tracked by the current resource.",
  "service_providing_group_grid_prequalification.impacted_system_operator_id":
    "Reference to the `party` that is the impacted system operator.",
  "service_providing_group_grid_prequalification.status":
    "The status of the grid prequalification for this service providing group.",
  "service_providing_group_grid_prequalification.prequalified_at":
    "When the current grid prequalification was last approved.",
  "service_providing_group_grid_prequalification.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_grid_prequalification.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_grid_prequalification_history.id":
    "Unique surrogate identifier.",
  "service_providing_group_grid_prequalification_history.service_providing_group_id":
    "Reference to the service providing group whose grid prequalification is tracked by the current resource.",
  "service_providing_group_grid_prequalification_history.impacted_system_operator_id":
    "Reference to the `party` that is the impacted system operator.",
  "service_providing_group_grid_prequalification_history.status":
    "The status of the grid prequalification for this service providing group.",
  "service_providing_group_grid_prequalification_history.prequalified_at":
    "When the current grid prequalification was last approved.",
  "service_providing_group_grid_prequalification_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_grid_prequalification_history.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_grid_prequalification_history.service_providing_group_grid_prequalification_id":
    "Unique surrogate identifier.",
  "service_providing_group_grid_prequalification_history.replaced_at":
    "When the resource was replaced.",
  "service_providing_group_grid_prequalification_history.replaced_by":
    "The identity that replaced the resource.",
  "service_providing_group_grid_prequalification_comment.id":
    "Unique surrogate identifier.",
  "service_providing_group_grid_prequalification_comment.created_by":
    "The identity that created the comment.",
  "service_providing_group_grid_prequalification_comment.visibility":
    "The level of visibility of the comment.",
  "service_providing_group_grid_prequalification_comment.content":
    "Free text content of the comment.",
  "service_providing_group_grid_prequalification_comment.created_at":
    "When the comment was added to the resource.",
  "service_providing_group_grid_prequalification_comment.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_grid_prequalification_comment.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_grid_prequalification_comment.service_providing_group_grid_prequalification_id":
    "Unique surrogate identifier.",
  "service_providing_group_grid_prequalification_comment_history.id":
    "Unique surrogate identifier.",
  "service_providing_group_grid_prequalification_comment_history.created_by":
    "The identity that created the comment.",
  "service_providing_group_grid_prequalification_comment_history.visibility":
    "The level of visibility of the comment.",
  "service_providing_group_grid_prequalification_comment_history.content":
    "Free text content of the comment.",
  "service_providing_group_grid_prequalification_comment_history.created_at":
    "When the comment was added to the resource.",
  "service_providing_group_grid_prequalification_comment_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_grid_prequalification_comment_history.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_grid_prequalification_comment_history.service_providing_group_grid_prequalification_id":
    "Unique surrogate identifier.",
  "service_providing_group_grid_prequalification_comment_history.service_providing_group_grid_prequalification_comment_id":
    "Comment ID",
  "service_providing_group_grid_prequalification_comment_history.replaced_at":
    "When the comment was replaced.",
  "service_providing_group_grid_prequalification_comment_history.replaced_by":
    "The identity that replaced the comment.",
  "service_providing_group_grid_suspension.id": "Unique surrogate identifier.",
  "service_providing_group_grid_suspension.impacted_system_operator_id":
    "Reference to the impacted system operator suspending the service providing group.",
  "service_providing_group_grid_suspension.service_providing_group_id":
    "Reference to the service providing group being suspended.",
  "service_providing_group_grid_suspension.reason":
    "The reason for the suspension.",
  "service_providing_group_grid_suspension.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_grid_suspension.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_grid_suspension_history.id":
    "Unique surrogate identifier.",
  "service_providing_group_grid_suspension_history.impacted_system_operator_id":
    "Reference to the impacted system operator suspending the service providing group.",
  "service_providing_group_grid_suspension_history.service_providing_group_id":
    "Reference to the service providing group being suspended.",
  "service_providing_group_grid_suspension_history.reason":
    "The reason for the suspension.",
  "service_providing_group_grid_suspension_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_grid_suspension_history.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_grid_suspension_history.service_providing_group_grid_suspension_id":
    "Unique surrogate identifier.",
  "service_providing_group_grid_suspension_history.replaced_at":
    "When the resource was replaced.",
  "service_providing_group_grid_suspension_history.replaced_by":
    "The identity that replaced the resource.",
  "service_providing_group_grid_suspension_comment.id":
    "Unique surrogate identifier.",
  "service_providing_group_grid_suspension_comment.created_by":
    "The identity that created the comment.",
  "service_providing_group_grid_suspension_comment.visibility":
    "The level of visibility of the comment.",
  "service_providing_group_grid_suspension_comment.content":
    "Free text content of the comment.",
  "service_providing_group_grid_suspension_comment.created_at":
    "When the comment was added to the resource.",
  "service_providing_group_grid_suspension_comment.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_grid_suspension_comment.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_grid_suspension_comment.service_providing_group_grid_suspension_id":
    "Unique surrogate identifier.",
  "service_providing_group_grid_suspension_comment_history.id":
    "Unique surrogate identifier.",
  "service_providing_group_grid_suspension_comment_history.created_by":
    "The identity that created the comment.",
  "service_providing_group_grid_suspension_comment_history.visibility":
    "The level of visibility of the comment.",
  "service_providing_group_grid_suspension_comment_history.content":
    "Free text content of the comment.",
  "service_providing_group_grid_suspension_comment_history.created_at":
    "When the comment was added to the resource.",
  "service_providing_group_grid_suspension_comment_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_grid_suspension_comment_history.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_grid_suspension_comment_history.service_providing_group_grid_suspension_id":
    "Unique surrogate identifier.",
  "service_providing_group_grid_suspension_comment_history.service_providing_group_grid_suspension_comment_id":
    "Comment ID",
  "service_providing_group_grid_suspension_comment_history.replaced_at":
    "When the comment was replaced.",
  "service_providing_group_grid_suspension_comment_history.replaced_by":
    "The identity that replaced the comment.",
  "entity.id": "Unique surrogate identifier.\n\nNote:\nThis is a Primary Key.",
  "entity.business_id":
    "The business identifier of the entity. Format depends on `business_id_type`.",
  "entity.business_id_type": "The type of the business identifier.",
  "entity.name": "Name of the entity. Maximum 128 characters.",
  "entity.type": "The type of the entity, e.g Person, Organisation",
  "entity.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "entity.recorded_by": "The identity that recorded the resource.",
  "entity_client.id": "Unique surrogate identifier.",
  "entity_client.entity_id":
    "Reference to the entity that this client is attached to.",
  "entity_client.name": "Name of the client.",
  "entity_client.client_id": "The identifier of the entity.",
  "entity_client.party_id":
    "Reference to the party this client allows to assume. A null value means the client cannot assume any party.",
  "entity_client.scopes":
    "List of scopes granted to the user when it logs in as an entity or when it acts as the party. When assuming a party through party membership, the least privileged set of scopes will be kept.\nScopes are inspired from OAuth 2.0 and allow refinement of access control and privilege delegation mechanisms.",
  "entity_client.public_key":
    "The public key of the entity (X.509 SubjectPublicKeyInfo). For use with JWT grant authentication method.",
  "entity_client.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "entity_client.recorded_by": "The identity that recorded the resource.",
  "party.id": "Unique surrogate identifier.",
  "party.business_id":
    "The business identifier of the party. Format depends on `business_id_type`.",
  "party.business_id_type": "The type of the business identifier.",
  "party.entity_id": "Reference to the entity that is the parent of the party.",
  "party.name": "Name of the party. Maximum 128 characters.",
  "party.role":
    "The role of the party. Currently maps to 1:1 to `type`. E.g. system_operator, service_provider.",
  "party.type": "The type of the party, e.g SystemOperator, ServiceProvider",
  "party.status": "The status of the party.",
  "party.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "party.recorded_by": "The identity that recorded the resource.",
  "party_history.id": "Unique surrogate identifier.",
  "party_history.business_id":
    "The business identifier of the party. Format depends on `business_id_type`.",
  "party_history.business_id_type": "The type of the business identifier.",
  "party_history.entity_id":
    "Reference to the entity that is the parent of the party.",
  "party_history.name": "Name of the party. Maximum 128 characters.",
  "party_history.role":
    "The role of the party. Currently maps to 1:1 to `type`. E.g. system_operator, service_provider.",
  "party_history.type":
    "The type of the party, e.g SystemOperator, ServiceProvider",
  "party_history.status": "The status of the party.",
  "party_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "party_history.recorded_by": "The identity that recorded the resource.",
  "party_history.party_id": "Unique surrogate identifier.",
  "party_history.replaced_at": "When the resource was replaced.",
  "party_history.replaced_by": "The identity that replaced the resource.",
  "party_membership.id": "Unique surrogate identifier.",
  "party_membership.party_id":
    "Reference to the party that the membership links to an entity.",
  "party_membership.entity_id":
    "Reference to the entity that the party represents.",
  "party_membership.scopes":
    "List of scopes granted to the entity when it acts as the party. Scopes are inspired from OAuth 2.0 and allow refinement of access control and privilege delegation mechanisms.",
  "party_membership.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "party_membership.recorded_by": "The identity that recorded the resource.",
  "party_membership_history.id": "Unique surrogate identifier.",
  "party_membership_history.party_id":
    "Reference to the party that the membership links to an entity.",
  "party_membership_history.entity_id":
    "Reference to the entity that the party represents.",
  "party_membership_history.scopes":
    "List of scopes granted to the entity when it acts as the party. Scopes are inspired from OAuth 2.0 and allow refinement of access control and privilege delegation mechanisms.",
  "party_membership_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "party_membership_history.recorded_by":
    "The identity that recorded the resource.",
  "party_membership_history.party_membership_id":
    "Unique surrogate identifier.",
  "party_membership_history.replaced_at": "When the resource was replaced.",
  "party_membership_history.replaced_by":
    "The identity that replaced the resource.",
  "party_membership_setting.id": "Unique surrogate identifier.",
  "party_membership_setting.party_membership_id":
    "Reference to the party membership that the settings belong to.",
  "party_membership_setting.email_notifications_enabled":
    "Whether the entity wants to receive email notifications on behalf of the party.",
  "party_membership_setting.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "party_membership_setting.recorded_by":
    "The identity that recorded the resource.",
  "identity.id": "Unique surrogate identifier.",
  "identity.entity_id": "Reference to the entity using the identity.",
  "identity.entity_name": "Name of the entity using the identity.",
  "identity.party_id": "Reference to the party assumed by the entity.",
  "identity.party_name": "Name of the party assumed by the entity.",
  "technical_resource.id": "Unique surrogate identifier.",
  "technical_resource.name":
    "Name of the technical resource. Maximum 128 characters.",
  "technical_resource.controllable_unit_id":
    "Reference to the controllable unit that this technical resource belongs to.",
  "technical_resource.technology":
    "Technologies of the technical resource. Multiple technologies can be given, e.g. solar and battery for hybrid inverters.",
  "technical_resource.category":
    "Categories derived from the technologies of the technical resource. Automatically computed based on the selected technologies.",
  "technical_resource.maximum_active_power":
    "Rated power in kilowatts. This is the maximum nominal continuous power of the device, typically defined by the manufacturer.",
  "technical_resource.device_type": "The type of device.",
  "technical_resource.make":
    "The manufacturer of the device. Required if model or business id is provided.",
  "technical_resource.model": "The model of the device.",
  "technical_resource.business_id":
    "Business identifier of the device, such as a serial number or MAC address.",
  "technical_resource.business_id_type":
    "The type of business identifier used for the device.",
  "technical_resource.additional_information":
    "Free text field for extra information about the technical resource if needed.",
  "technical_resource.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "technical_resource.recorded_by": "The identity that recorded the resource.",
  "technical_resource_history.id": "Unique surrogate identifier.",
  "technical_resource_history.name":
    "Name of the technical resource. Maximum 128 characters.",
  "technical_resource_history.controllable_unit_id":
    "Reference to the controllable unit that this technical resource belongs to.",
  "technical_resource_history.technology":
    "Technologies of the technical resource. Multiple technologies can be given, e.g. solar and battery for hybrid inverters.",
  "technical_resource_history.category":
    "Categories derived from the technologies of the technical resource. Automatically computed based on the selected technologies.",
  "technical_resource_history.maximum_active_power":
    "Rated power in kilowatts. This is the maximum nominal continuous power of the device, typically defined by the manufacturer.",
  "technical_resource_history.device_type": "The type of device.",
  "technical_resource_history.make":
    "The manufacturer of the device. Required if model or business id is provided.",
  "technical_resource_history.model": "The model of the device.",
  "technical_resource_history.business_id":
    "Business identifier of the device, such as a serial number or MAC address.",
  "technical_resource_history.business_id_type":
    "The type of business identifier used for the device.",
  "technical_resource_history.additional_information":
    "Free text field for extra information about the technical resource if needed.",
  "technical_resource_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "technical_resource_history.recorded_by":
    "The identity that recorded the resource.",
  "technical_resource_history.technical_resource_id":
    "Unique surrogate identifier.",
  "technical_resource_history.replaced_at": "When the resource was replaced.",
  "technical_resource_history.replaced_by":
    "The identity that replaced the resource.",
  "event.id": "Unique surrogate identifier.",
  "event.specversion":
    "The version of the CloudEvents specification followed by the resource.",
  "event.time": "The time at which the event was generated.",
  "event.type": "The type of the event.",
  "event.source": "The URI of the resource concerned by the event.",
  "event.subject":
    "The URI of the specific subject of the event within the resource pointed by `source`.",
  "event.data": "The data of the event.",
  "notification.id": "Unique surrogate identifier.",
  "notification.acknowledged":
    "Whether the notification was acknowledged by the target user.",
  "notification.event_id": "Reference to the event notified by this resource.",
  "notification.party_id":
    "Reference to the party concerned by this notification.",
  "notification.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "notification.recorded_by": "The identity that recorded the resource.",
  "accounting_point.id": "Unique surrogate identifier.",
  "accounting_point.business_id":
    "The GSRN metering point id of the accounting point.",
  "accounting_point.system_operator_id":
    "The system operator of the accounting point.",
  "accounting_point.location":
    "Geographic location of the accounting point (WGS84), as a GeoJSON point object.",
  "accounting_point.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "accounting_point.recorded_by": "The identity that recorded the resource.",
  "accounting_point_balance_responsible_party.accounting_point_id":
    "The ID of the accounting point.",
  "accounting_point_balance_responsible_party.balance_responsible_party_id":
    "The balance responsible party of the accounting point.",
  "accounting_point_balance_responsible_party.energy_direction":
    "The direction of the effect on the balance that the BRP takes responsibility for.",
  "accounting_point_balance_responsible_party.valid_from":
    "The date from which the relation between the accounting point and the balance responsible party is valid. Midnight aligned on Norwegian timezone.",
  "accounting_point_balance_responsible_party.valid_to":
    "The date until which the relation between the accounting point and the balance responsible party is valid. Midnight aligned on Norwegian timezone.",
  "accounting_point_bidding_zone.accounting_point_id":
    "The ID of the accounting point.",
  "accounting_point_bidding_zone.bidding_zone":
    "The bidding zone of the accounting point.",
  "accounting_point_bidding_zone.valid_from":
    "The date from which the accounting point belongs to the bidding zone. Midnight aligned on Norwegian timezone.",
  "accounting_point_bidding_zone.valid_to":
    "The date until which the accounting point belongs to the bidding zone. Midnight aligned on Norwegian timezone.",
  "accounting_point_end_user.accounting_point_id":
    "The ID of the accounting point.",
  "accounting_point_end_user.end_user_id":
    "The end user on the accounting point.",
  "accounting_point_end_user.valid_from":
    "The date from which the accounting point belongs to the end user. Midnight aligned on Norwegian timezone.",
  "accounting_point_end_user.valid_to":
    "The date until which the accounting point belongs to the end user. Midnight aligned on Norwegian timezone.",
  "accounting_point_energy_supplier.accounting_point_id":
    "The ID of the accounting point.",
  "accounting_point_energy_supplier.energy_supplier_id":
    "The energy supplier of the accounting point.",
  "accounting_point_energy_supplier.valid_from":
    "The date from which the relation between the accounting point and the energy supplier is valid. Midnight aligned on Norwegian timezone.",
  "accounting_point_energy_supplier.valid_to":
    "The date until which the relation between the accounting point and the energy supplier is valid. Midnight aligned on Norwegian timezone.",
  "metering_grid_area.id": "Unique surrogate identifier.",
  "metering_grid_area.business_id":
    "The business identifier of the metering grid area. Format depends on `business_id_type`.",
  "metering_grid_area.business_id_type": "The type of the business identifier.",
  "metering_grid_area.name": "The name of the metering grid area.",
  "metering_grid_area.status": "The status of the metering grid area.",
  "accounting_point_metering_grid_area.accounting_point_id":
    "The ID of the accounting point.",
  "accounting_point_metering_grid_area.metering_grid_area_id":
    "The metering grid area of the accounting point.",
  "accounting_point_metering_grid_area.valid_from":
    "The date from which the accounting point belongs to the metering grid area. Midnight aligned on Norwegian timezone.",
  "accounting_point_metering_grid_area.valid_to":
    "The date until which the accounting point belongs to the metering grid area. Midnight aligned on Norwegian timezone.",
  "substation_cluster.id": "Unique surrogate identifier.",
  "substation_cluster.name": "The name of the substation cluster.",
  "substation_cluster.business_id":
    "The business identifier (mRID) of the substation cluster.",
  "substation_cluster.business_id_type": "The type of the business identifier.",
  "substation_cluster.averaged_position":
    "Averaged geographic position of the substation cluster (WGS84), as a GeoJSON point object.",
  "substation_cluster.area":
    "Geographic area covered by the substation cluster (WGS84), as a GeoJSON polygon object.",
  "substation_cluster.status": "The status of the substation cluster.",
  "substation_cluster.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "substation_cluster.recorded_by": "The identity that recorded the resource.",
  "substation.id": "Unique surrogate identifier.",
  "substation.name": "The name of the substation.",
  "substation.business_id": "The business identifier (mRID) of the substation.",
  "substation.business_id_type": "The type of the business identifier.",
  "substation.kind": "The type of substation.",
  "substation.primary_concessionaire":
    "The name of the primary grid concessionaire responsible for this substation.",
  "substation.substation_cluster_id":
    "The substation cluster this substation belongs to.",
  "substation.voltage_levels":
    "List of nominal voltage levels present at the substation, in kilovolt (kV).",
  "substation.position":
    "Geographic position of the substation (WGS84), as a GeoJSON point object.",
  "substation.status": "The status of the substation.",
  "substation.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "substation.recorded_by": "The identity that recorded the resource.",
  "line.id": "Unique surrogate identifier.",
  "line.name": "The name of the line.",
  "line.business_id": "The business identifier (mRID) of the line.",
  "line.business_id_type": "The type of the business identifier.",
  "line.from_substation_cluster_id":
    "The substation cluster at the start of the line.",
  "line.to_substation_cluster_id":
    "The substation cluster at the end of the line.",
  "line.line":
    "Geographic path of the line (WGS84), as a GeoJSON linestring object.",
  "line.status": "The status of the line.",
  "line.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "line.recorded_by": "The identity that recorded the resource.",
  "area.id": "Unique surrogate identifier.",
  "area.name": "The name of the area.",
  "area.business_id": "The business identifier of the area.",
  "area.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "area.recorded_by": "The identity that recorded the resource.",
  "area_member.id": "Unique surrogate identifier.",
  "area_member.area_id": "The area that the substation (and line) belongs to.",
  "area_member.substation_cluster_id":
    "The substation cluster that is part of the area.",
  "area_member.line_id": "The line that is part of the area, if any.",
  "area_member.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "area_member.recorded_by": "The identity that recorded the resource.",
  "accounting_point_grid_location.id": "Unique surrogate key.",
  "accounting_point_grid_location.accounting_point_id":
    "The accounting point this grid location belongs to.",
  "accounting_point_grid_location.object_type":
    "The type of object in the common grid model that the accounting point is at.",
  "accounting_point_grid_location.business_id":
    "Business identifier (mRID) referencing the object in the common grid model (NEMO).",
  "accounting_point_grid_location.name":
    "Name of the grid model object at the location.",
  "accounting_point_grid_location.nominal_voltage":
    "Nominal voltage level at the grid location, in kilovolt (kV).",
  "accounting_point_grid_location.additional_information":
    "Free text field for extra information about the grid location if needed.",
  "accounting_point_grid_location.source":
    "How the grid location was determined. When a system operator creates or updates a grid location, this field is set automatically: `cso` if the SO is the connecting system operator, `so` otherwise.",
  "accounting_point_grid_location.quality":
    "Indicates how the grid location was determined. Guessed means that Flexibility Information System has estimated the location, while confirmed means that someone has verified it.",
  "accounting_point_grid_location.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "accounting_point_grid_location.recorded_by":
    "The identity that recorded the resource.",
  "accounting_point_grid_location_history.id": "Unique surrogate identifier.",
  "accounting_point_grid_location_history.accounting_point_id":
    "The accounting point this grid location belongs to.",
  "accounting_point_grid_location_history.object_type":
    "The type of object in the common grid model that the accounting point is at.",
  "accounting_point_grid_location_history.business_id":
    "Business identifier (mRID) referencing the object in the common grid model (NEMO).",
  "accounting_point_grid_location_history.name":
    "Name of the grid model object at the location.",
  "accounting_point_grid_location_history.nominal_voltage":
    "Nominal voltage level at the grid location, in kilovolt (kV).",
  "accounting_point_grid_location_history.additional_information":
    "Free text field for extra information about the grid location if needed.",
  "accounting_point_grid_location_history.source":
    "How the grid location was determined. When a system operator creates or updates a grid location, this field is set automatically: `cso` if the SO is the connecting system operator, `so` otherwise.",
  "accounting_point_grid_location_history.quality":
    "Indicates how the grid location was determined. Guessed means that Flexibility Information System has estimated the location, while confirmed means that someone has verified it.",
  "accounting_point_grid_location_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "accounting_point_grid_location_history.recorded_by":
    "The identity that recorded the resource.",
  "accounting_point_grid_location_history.accounting_point_grid_location_id":
    "Unique surrogate identifier.",
  "accounting_point_grid_location_history.replaced_at":
    "When the resource was replaced.",
  "accounting_point_grid_location_history.replaced_by":
    "The identity that replaced the resource.",
  "product_type.id": "Unique surrogate identifier.",
  "product_type.business_id": "The code for this product type.",
  "product_type.name": "The name of the product type.",
  "product_type.service": "The service offered by the product type.",
  "product_type.products":
    "Examples of products belonging to this product type.",
  "product_type.product_group":
    "The group of product types that share application data, for example the Frequency Containment Normal and Disturbance product types.",
  "system_operator_product_type.id": "Unique surrogate identifier.",
  "system_operator_product_type.system_operator_id":
    "Reference to the system operator.",
  "system_operator_product_type.product_type_id":
    "Reference to the product type.",
  "system_operator_product_type.status": "The status of the relation.",
  "system_operator_product_type.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "system_operator_product_type.recorded_by":
    "The identity that recorded the resource.",
  "system_operator_product_type_history.id": "Unique surrogate identifier.",
  "system_operator_product_type_history.system_operator_id":
    "Reference to the system operator.",
  "system_operator_product_type_history.product_type_id":
    "Reference to the product type.",
  "system_operator_product_type_history.status": "The status of the relation.",
  "system_operator_product_type_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "system_operator_product_type_history.recorded_by":
    "The identity that recorded the resource.",
  "system_operator_product_type_history.system_operator_product_type_id":
    "Unique surrogate identifier.",
  "system_operator_product_type_history.replaced_at":
    "When the resource was replaced.",
  "system_operator_product_type_history.replaced_by":
    "The identity that replaced the resource.",
  "service_provider_product_application.id": "Unique surrogate identifier.",
  "service_provider_product_application.service_provider_id":
    "Reference to the service provider.",
  "service_provider_product_application.system_operator_id":
    "Reference to the system operator.",
  "service_provider_product_application.product_type_ids":
    "References to the product types.",
  "service_provider_product_application.status":
    "The status of the application.",
  "service_provider_product_application.qualified_at":
    "When the product application was last validated.",
  "service_provider_product_application.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_provider_product_application.recorded_by":
    "The identity that recorded the resource.",
  "service_provider_product_application_history.id":
    "Unique surrogate identifier.",
  "service_provider_product_application_history.service_provider_id":
    "Reference to the service provider.",
  "service_provider_product_application_history.system_operator_id":
    "Reference to the system operator.",
  "service_provider_product_application_history.product_type_ids":
    "References to the product types.",
  "service_provider_product_application_history.status":
    "The status of the application.",
  "service_provider_product_application_history.qualified_at":
    "When the product application was last validated.",
  "service_provider_product_application_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_provider_product_application_history.recorded_by":
    "The identity that recorded the resource.",
  "service_provider_product_application_history.service_provider_product_application_id":
    "Unique surrogate identifier.",
  "service_provider_product_application_history.replaced_at":
    "When the resource was replaced.",
  "service_provider_product_application_history.replaced_by":
    "The identity that replaced the resource.",
  "service_provider_product_application_comment.id":
    "Unique surrogate identifier.",
  "service_provider_product_application_comment.created_by":
    "The identity that created the comment.",
  "service_provider_product_application_comment.visibility":
    "The level of visibility of the comment.",
  "service_provider_product_application_comment.content":
    "Free text content of the comment.",
  "service_provider_product_application_comment.created_at":
    "When the comment was added to the resource.",
  "service_provider_product_application_comment.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_provider_product_application_comment.recorded_by":
    "The identity that recorded the resource.",
  "service_provider_product_application_comment.service_provider_product_application_id":
    "Unique surrogate identifier.",
  "service_provider_product_application_comment_history.id":
    "Unique surrogate identifier.",
  "service_provider_product_application_comment_history.created_by":
    "The identity that created the comment.",
  "service_provider_product_application_comment_history.visibility":
    "The level of visibility of the comment.",
  "service_provider_product_application_comment_history.content":
    "Free text content of the comment.",
  "service_provider_product_application_comment_history.created_at":
    "When the comment was added to the resource.",
  "service_provider_product_application_comment_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_provider_product_application_comment_history.recorded_by":
    "The identity that recorded the resource.",
  "service_provider_product_application_comment_history.service_provider_product_application_id":
    "Unique surrogate identifier.",
  "service_provider_product_application_comment_history.service_provider_product_application_comment_id":
    "Comment ID",
  "service_provider_product_application_comment_history.replaced_at":
    "When the comment was replaced.",
  "service_provider_product_application_comment_history.replaced_by":
    "The identity that replaced the comment.",
  "service_provider_product_suspension.id": "Unique surrogate identifier.",
  "service_provider_product_suspension.procuring_system_operator_id":
    "Reference to the procuring system operator suspending the service provider.",
  "service_provider_product_suspension.service_provider_id":
    "Reference to the service provider being suspended.",
  "service_provider_product_suspension.product_type_ids":
    "References to the suspended product types.",
  "service_provider_product_suspension.reason":
    "The reason for the suspension.",
  "service_provider_product_suspension.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_provider_product_suspension.recorded_by":
    "The identity that recorded the resource.",
  "service_provider_product_suspension_history.id":
    "Unique surrogate identifier.",
  "service_provider_product_suspension_history.procuring_system_operator_id":
    "Reference to the procuring system operator suspending the service provider.",
  "service_provider_product_suspension_history.service_provider_id":
    "Reference to the service provider being suspended.",
  "service_provider_product_suspension_history.product_type_ids":
    "References to the suspended product types.",
  "service_provider_product_suspension_history.reason":
    "The reason for the suspension.",
  "service_provider_product_suspension_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_provider_product_suspension_history.recorded_by":
    "The identity that recorded the resource.",
  "service_provider_product_suspension_history.service_provider_product_suspension_id":
    "Unique surrogate identifier.",
  "service_provider_product_suspension_history.replaced_at":
    "When the resource was replaced.",
  "service_provider_product_suspension_history.replaced_by":
    "The identity that replaced the resource.",
  "service_provider_product_suspension_comment.id":
    "Unique surrogate identifier.",
  "service_provider_product_suspension_comment.created_by":
    "The identity that created the comment.",
  "service_provider_product_suspension_comment.visibility":
    "The level of visibility of the comment.",
  "service_provider_product_suspension_comment.content":
    "Free text content of the comment.",
  "service_provider_product_suspension_comment.created_at":
    "When the comment was added to the resource.",
  "service_provider_product_suspension_comment.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_provider_product_suspension_comment.recorded_by":
    "The identity that recorded the resource.",
  "service_provider_product_suspension_comment.service_provider_product_suspension_id":
    "Unique surrogate identifier.",
  "service_provider_product_suspension_comment_history.id":
    "Unique surrogate identifier.",
  "service_provider_product_suspension_comment_history.created_by":
    "The identity that created the comment.",
  "service_provider_product_suspension_comment_history.visibility":
    "The level of visibility of the comment.",
  "service_provider_product_suspension_comment_history.content":
    "Free text content of the comment.",
  "service_provider_product_suspension_comment_history.created_at":
    "When the comment was added to the resource.",
  "service_provider_product_suspension_comment_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_provider_product_suspension_comment_history.recorded_by":
    "The identity that recorded the resource.",
  "service_provider_product_suspension_comment_history.service_provider_product_suspension_id":
    "Unique surrogate identifier.",
  "service_provider_product_suspension_comment_history.service_provider_product_suspension_comment_id":
    "Comment ID",
  "service_provider_product_suspension_comment_history.replaced_at":
    "When the comment was replaced.",
  "service_provider_product_suspension_comment_history.replaced_by":
    "The identity that replaced the comment.",
  "service_providing_group_product_application.id":
    "Unique surrogate identifier.",
  "service_providing_group_product_application.service_providing_group_id":
    "Reference to the service providing group.",
  "service_providing_group_product_application.procuring_system_operator_id":
    "Reference to the procuring system operator.",
  "service_providing_group_product_application.product_type_ids":
    "References to the product types.",
  "service_providing_group_product_application.status":
    "The status of the application.",
  "service_providing_group_product_application.maximum_active_power_up":
    "The maximum active power applied for in regulation direction up. Stored in kilowatts.",
  "service_providing_group_product_application.maximum_active_power_down":
    "The maximum active power applied for in regulation direction down. Stored in kilowatts.",
  "service_providing_group_product_application.additional_information":
    "Free text field for extra information about the application if needed (bidding periods, unavailabilities, etc).",
  "service_providing_group_product_application.prequalified_at":
    "When the product application was last prequalified.",
  "service_providing_group_product_application.verified_at":
    "When the product application was last verified.",
  "service_providing_group_product_application.ramping_capability":
    "Whether the service providing group can ramp in accordance with the product requirements during both activation and deactivation.",
  "service_providing_group_product_application.ramping_description":
    "Free text description of ramping details. Only required for product Manual Frequency Restoration (mFRR).",
  "service_providing_group_product_application.created_at":
    "When the application was first created.",
  "service_providing_group_product_application.complete_at":
    "When the application was last marked complete by the procuring system operator.",
  "service_providing_group_product_application.requested_at":
    "When the product application was put to requested.",
  "service_providing_group_product_application.prequalification_expires_at":
    "When the prequalification expires.",
  "service_providing_group_product_application.application_details":
    "What the service provider applies for, keyed by product group and then by product type.",
  "service_providing_group_product_application.assessment_details":
    "The response of the procuring system operator, keyed by product group and then by product type.",
  "service_providing_group_product_application.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_product_application.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_product_application_history.id":
    "Unique surrogate identifier.",
  "service_providing_group_product_application_history.service_providing_group_id":
    "Reference to the service providing group.",
  "service_providing_group_product_application_history.procuring_system_operator_id":
    "Reference to the procuring system operator.",
  "service_providing_group_product_application_history.product_type_ids":
    "References to the product types.",
  "service_providing_group_product_application_history.status":
    "The status of the application.",
  "service_providing_group_product_application_history.maximum_active_power_up":
    "The maximum active power applied for in regulation direction up. Stored in kilowatts.",
  "service_providing_group_product_application_history.maximum_active_power_down":
    "The maximum active power applied for in regulation direction down. Stored in kilowatts.",
  "service_providing_group_product_application_history.additional_information":
    "Free text field for extra information about the application if needed (bidding periods, unavailabilities, etc).",
  "service_providing_group_product_application_history.prequalified_at":
    "When the product application was last prequalified.",
  "service_providing_group_product_application_history.verified_at":
    "When the product application was last verified.",
  "service_providing_group_product_application_history.ramping_capability":
    "Whether the service providing group can ramp in accordance with the product requirements during both activation and deactivation.",
  "service_providing_group_product_application_history.ramping_description":
    "Free text description of ramping details. Only required for product Manual Frequency Restoration (mFRR).",
  "service_providing_group_product_application_history.created_at":
    "When the application was first created.",
  "service_providing_group_product_application_history.complete_at":
    "When the application was last marked complete by the procuring system operator.",
  "service_providing_group_product_application_history.requested_at":
    "When the product application was put to requested.",
  "service_providing_group_product_application_history.prequalification_expires_at":
    "When the prequalification expires.",
  "service_providing_group_product_application_history.application_details":
    "What the service provider applies for, keyed by product group and then by product type.",
  "service_providing_group_product_application_history.assessment_details":
    "The response of the procuring system operator, keyed by product group and then by product type.",
  "service_providing_group_product_application_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_product_application_history.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_product_application_history.service_providing_group_product_application_id":
    "Unique surrogate identifier.",
  "service_providing_group_product_application_history.replaced_at":
    "When the resource was replaced.",
  "service_providing_group_product_application_history.replaced_by":
    "The identity that replaced the resource.",
  "service_providing_group_product_application_comment.id":
    "Unique surrogate identifier.",
  "service_providing_group_product_application_comment.created_by":
    "The identity that created the comment.",
  "service_providing_group_product_application_comment.visibility":
    "The level of visibility of the comment.",
  "service_providing_group_product_application_comment.content":
    "Free text content of the comment.",
  "service_providing_group_product_application_comment.created_at":
    "When the comment was added to the resource.",
  "service_providing_group_product_application_comment.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_product_application_comment.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_product_application_comment.service_providing_group_product_application_id":
    "Unique surrogate identifier.",
  "service_providing_group_product_application_comment_history.id":
    "Unique surrogate identifier.",
  "service_providing_group_product_application_comment_history.created_by":
    "The identity that created the comment.",
  "service_providing_group_product_application_comment_history.visibility":
    "The level of visibility of the comment.",
  "service_providing_group_product_application_comment_history.content":
    "Free text content of the comment.",
  "service_providing_group_product_application_comment_history.created_at":
    "When the comment was added to the resource.",
  "service_providing_group_product_application_comment_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_product_application_comment_history.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_product_application_comment_history.service_providing_group_product_application_id":
    "Unique surrogate identifier.",
  "service_providing_group_product_application_comment_history.service_providing_group_product_application_comment_id":
    "Comment ID",
  "service_providing_group_product_application_comment_history.replaced_at":
    "When the comment was replaced.",
  "service_providing_group_product_application_comment_history.replaced_by":
    "The identity that replaced the comment.",
  "service_providing_group_product_suspension.id":
    "Unique surrogate identifier.",
  "service_providing_group_product_suspension.procuring_system_operator_id":
    "Reference to the procuring system operator suspending the service providing group.",
  "service_providing_group_product_suspension.service_providing_group_id":
    "Reference to the service providing group being suspended.",
  "service_providing_group_product_suspension.product_type_ids":
    "References to the suspended product types.",
  "service_providing_group_product_suspension.reason":
    "The reason for the suspension.",
  "service_providing_group_product_suspension.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_product_suspension.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_product_suspension_history.id":
    "Unique surrogate identifier.",
  "service_providing_group_product_suspension_history.procuring_system_operator_id":
    "Reference to the procuring system operator suspending the service providing group.",
  "service_providing_group_product_suspension_history.service_providing_group_id":
    "Reference to the service providing group being suspended.",
  "service_providing_group_product_suspension_history.product_type_ids":
    "References to the suspended product types.",
  "service_providing_group_product_suspension_history.reason":
    "The reason for the suspension.",
  "service_providing_group_product_suspension_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_product_suspension_history.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_product_suspension_history.service_providing_group_product_suspension_id":
    "Unique surrogate identifier.",
  "service_providing_group_product_suspension_history.replaced_at":
    "When the resource was replaced.",
  "service_providing_group_product_suspension_history.replaced_by":
    "The identity that replaced the resource.",
  "service_providing_group_product_suspension_comment.id":
    "Unique surrogate identifier.",
  "service_providing_group_product_suspension_comment.created_by":
    "The identity that created the comment.",
  "service_providing_group_product_suspension_comment.visibility":
    "The level of visibility of the comment.",
  "service_providing_group_product_suspension_comment.content":
    "Free text content of the comment.",
  "service_providing_group_product_suspension_comment.created_at":
    "When the comment was added to the resource.",
  "service_providing_group_product_suspension_comment.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_product_suspension_comment.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_product_suspension_comment.service_providing_group_product_suspension_id":
    "Unique surrogate identifier.",
  "service_providing_group_product_suspension_comment_history.id":
    "Unique surrogate identifier.",
  "service_providing_group_product_suspension_comment_history.created_by":
    "The identity that created the comment.",
  "service_providing_group_product_suspension_comment_history.visibility":
    "The level of visibility of the comment.",
  "service_providing_group_product_suspension_comment_history.content":
    "Free text content of the comment.",
  "service_providing_group_product_suspension_comment_history.created_at":
    "When the comment was added to the resource.",
  "service_providing_group_product_suspension_comment_history.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "service_providing_group_product_suspension_comment_history.recorded_by":
    "The identity that recorded the resource.",
  "service_providing_group_product_suspension_comment_history.service_providing_group_product_suspension_id":
    "Unique surrogate identifier.",
  "service_providing_group_product_suspension_comment_history.service_providing_group_product_suspension_comment_id":
    "Comment ID",
  "service_providing_group_product_suspension_comment_history.replaced_at":
    "When the comment was replaced.",
  "service_providing_group_product_suspension_comment_history.replaced_by":
    "The identity that replaced the comment.",
  "notice.id": "Unique surrogate identifier.",
  "notice.status": "The status of the notice.",
  "notice.party_id": "Reference to the party targeted by the notice.",
  "notice.type": "The type of the notice.",
  "notice.source": "The URI of the resource concerned by the event.",
  "notice.data": "The data of the notice.",
  "notice.recorded_at":
    "When the resource was recorded (created or updated) in the system.",
  "notice.recorded_by": "The identity that recorded the resource.",
};
export type TooltipKey = keyof typeof tooltips;
