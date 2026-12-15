// AUTO-GENERATED FILE (scripts/resources_to_intl.py)

export type FieldLabel =
  | "accounting_point.business_id"
  | "accounting_point.id"
  | "accounting_point.location"
  | "accounting_point.recorded_at"
  | "accounting_point.recorded_by"
  | "accounting_point.system_operator_id"
  | "accounting_point_balance_responsible_party.accounting_point_id"
  | "accounting_point_balance_responsible_party.balance_responsible_party_id"
  | "accounting_point_balance_responsible_party.energy_direction"
  | "accounting_point_balance_responsible_party.valid_from"
  | "accounting_point_balance_responsible_party.valid_to"
  | "accounting_point_bidding_zone.accounting_point_id"
  | "accounting_point_bidding_zone.bidding_zone"
  | "accounting_point_bidding_zone.valid_from"
  | "accounting_point_bidding_zone.valid_to"
  | "accounting_point_end_user.accounting_point_id"
  | "accounting_point_end_user.end_user_id"
  | "accounting_point_end_user.valid_from"
  | "accounting_point_end_user.valid_to"
  | "accounting_point_energy_supplier.accounting_point_id"
  | "accounting_point_energy_supplier.energy_supplier_id"
  | "accounting_point_energy_supplier.valid_from"
  | "accounting_point_energy_supplier.valid_to"
  | "accounting_point_grid_location.accounting_point_id"
  | "accounting_point_grid_location.additional_information"
  | "accounting_point_grid_location.business_id"
  | "accounting_point_grid_location.id"
  | "accounting_point_grid_location.name"
  | "accounting_point_grid_location.nominal_voltage"
  | "accounting_point_grid_location.object_type"
  | "accounting_point_grid_location.quality"
  | "accounting_point_grid_location.recorded_at"
  | "accounting_point_grid_location.recorded_by"
  | "accounting_point_grid_location.source"
  | "accounting_point_grid_location_history.accounting_point_grid_location_id"
  | "accounting_point_grid_location_history.accounting_point_id"
  | "accounting_point_grid_location_history.additional_information"
  | "accounting_point_grid_location_history.business_id"
  | "accounting_point_grid_location_history.id"
  | "accounting_point_grid_location_history.name"
  | "accounting_point_grid_location_history.nominal_voltage"
  | "accounting_point_grid_location_history.object_type"
  | "accounting_point_grid_location_history.quality"
  | "accounting_point_grid_location_history.recorded_at"
  | "accounting_point_grid_location_history.recorded_by"
  | "accounting_point_grid_location_history.replaced_at"
  | "accounting_point_grid_location_history.replaced_by"
  | "accounting_point_grid_location_history.source"
  | "accounting_point_metering_grid_area.accounting_point_id"
  | "accounting_point_metering_grid_area.metering_grid_area_id"
  | "accounting_point_metering_grid_area.valid_from"
  | "accounting_point_metering_grid_area.valid_to"
  | "area.business_id"
  | "area.id"
  | "area.name"
  | "area.recorded_at"
  | "area.recorded_by"
  | "area_member.area_id"
  | "area_member.id"
  | "area_member.line_id"
  | "area_member.recorded_at"
  | "area_member.recorded_by"
  | "area_member.substation_cluster_id"
  | "controllable_unit.accounting_point_id"
  | "controllable_unit.additional_information"
  | "controllable_unit.business_id"
  | "controllable_unit.id"
  | "controllable_unit.is_small"
  | "controllable_unit.maximum_active_power"
  | "controllable_unit.name"
  | "controllable_unit.recorded_at"
  | "controllable_unit.recorded_by"
  | "controllable_unit.regulation_direction"
  | "controllable_unit.start_date"
  | "controllable_unit.status"
  | "controllable_unit_history.accounting_point_id"
  | "controllable_unit_history.additional_information"
  | "controllable_unit_history.business_id"
  | "controllable_unit_history.controllable_unit_id"
  | "controllable_unit_history.id"
  | "controllable_unit_history.is_small"
  | "controllable_unit_history.maximum_active_power"
  | "controllable_unit_history.name"
  | "controllable_unit_history.recorded_at"
  | "controllable_unit_history.recorded_by"
  | "controllable_unit_history.regulation_direction"
  | "controllable_unit_history.replaced_at"
  | "controllable_unit_history.replaced_by"
  | "controllable_unit_history.start_date"
  | "controllable_unit_history.status"
  | "controllable_unit_service_provider.contract_reference"
  | "controllable_unit_service_provider.controllable_unit_id"
  | "controllable_unit_service_provider.end_user_id"
  | "controllable_unit_service_provider.id"
  | "controllable_unit_service_provider.recorded_at"
  | "controllable_unit_service_provider.recorded_by"
  | "controllable_unit_service_provider.service_provider_id"
  | "controllable_unit_service_provider.valid_from"
  | "controllable_unit_service_provider.valid_to"
  | "controllable_unit_service_provider_history.contract_reference"
  | "controllable_unit_service_provider_history.controllable_unit_id"
  | "controllable_unit_service_provider_history.controllable_unit_service_provider_id"
  | "controllable_unit_service_provider_history.end_user_id"
  | "controllable_unit_service_provider_history.id"
  | "controllable_unit_service_provider_history.recorded_at"
  | "controllable_unit_service_provider_history.recorded_by"
  | "controllable_unit_service_provider_history.replaced_at"
  | "controllable_unit_service_provider_history.replaced_by"
  | "controllable_unit_service_provider_history.service_provider_id"
  | "controllable_unit_service_provider_history.valid_from"
  | "controllable_unit_service_provider_history.valid_to"
  | "controllable_unit_summary.controllable_unit_id"
  | "controllable_unit_summary.id"
  | "controllable_unit_summary.technical_resource"
  | "controllable_unit_suspension.controllable_unit_id"
  | "controllable_unit_suspension.id"
  | "controllable_unit_suspension.impacted_system_operator_id"
  | "controllable_unit_suspension.reason"
  | "controllable_unit_suspension.recorded_at"
  | "controllable_unit_suspension.recorded_by"
  | "controllable_unit_suspension_comment.content"
  | "controllable_unit_suspension_comment.controllable_unit_suspension_id"
  | "controllable_unit_suspension_comment.created_at"
  | "controllable_unit_suspension_comment.created_by"
  | "controllable_unit_suspension_comment.id"
  | "controllable_unit_suspension_comment.recorded_at"
  | "controllable_unit_suspension_comment.recorded_by"
  | "controllable_unit_suspension_comment.visibility"
  | "controllable_unit_suspension_comment_history.content"
  | "controllable_unit_suspension_comment_history.controllable_unit_suspension_comment_id"
  | "controllable_unit_suspension_comment_history.controllable_unit_suspension_id"
  | "controllable_unit_suspension_comment_history.created_at"
  | "controllable_unit_suspension_comment_history.created_by"
  | "controllable_unit_suspension_comment_history.id"
  | "controllable_unit_suspension_comment_history.recorded_at"
  | "controllable_unit_suspension_comment_history.recorded_by"
  | "controllable_unit_suspension_comment_history.replaced_at"
  | "controllable_unit_suspension_comment_history.replaced_by"
  | "controllable_unit_suspension_comment_history.visibility"
  | "controllable_unit_suspension_history.controllable_unit_id"
  | "controllable_unit_suspension_history.controllable_unit_suspension_id"
  | "controllable_unit_suspension_history.id"
  | "controllable_unit_suspension_history.impacted_system_operator_id"
  | "controllable_unit_suspension_history.reason"
  | "controllable_unit_suspension_history.recorded_at"
  | "controllable_unit_suspension_history.recorded_by"
  | "controllable_unit_suspension_history.replaced_at"
  | "controllable_unit_suspension_history.replaced_by"
  | "entity.business_id"
  | "entity.business_id_type"
  | "entity.id"
  | "entity.name"
  | "entity.recorded_at"
  | "entity.recorded_by"
  | "entity.type"
  | "entity_client.client_id"
  | "entity_client.entity_id"
  | "entity_client.id"
  | "entity_client.name"
  | "entity_client.party_id"
  | "entity_client.public_key"
  | "entity_client.recorded_at"
  | "entity_client.recorded_by"
  | "entity_client.scopes"
  | "event.data"
  | "event.id"
  | "event.source"
  | "event.specversion"
  | "event.subject"
  | "event.time"
  | "event.type"
  | "identity.entity_id"
  | "identity.entity_name"
  | "identity.id"
  | "identity.party_id"
  | "identity.party_name"
  | "line.business_id"
  | "line.business_id_type"
  | "line.from_substation_cluster_id"
  | "line.id"
  | "line.line"
  | "line.name"
  | "line.recorded_at"
  | "line.recorded_by"
  | "line.status"
  | "line.to_substation_cluster_id"
  | "metering_grid_area.business_id"
  | "metering_grid_area.business_id_type"
  | "metering_grid_area.id"
  | "metering_grid_area.name"
  | "metering_grid_area.status"
  | "notice.data"
  | "notice.id"
  | "notice.party_id"
  | "notice.recorded_at"
  | "notice.recorded_by"
  | "notice.source"
  | "notice.status"
  | "notice.type"
  | "notification.acknowledged"
  | "notification.event_id"
  | "notification.id"
  | "notification.party_id"
  | "notification.recorded_at"
  | "notification.recorded_by"
  | "party.business_id"
  | "party.business_id_type"
  | "party.entity_id"
  | "party.id"
  | "party.name"
  | "party.recorded_at"
  | "party.recorded_by"
  | "party.role"
  | "party.status"
  | "party.type"
  | "party_history.business_id"
  | "party_history.business_id_type"
  | "party_history.entity_id"
  | "party_history.id"
  | "party_history.name"
  | "party_history.party_id"
  | "party_history.recorded_at"
  | "party_history.recorded_by"
  | "party_history.replaced_at"
  | "party_history.replaced_by"
  | "party_history.role"
  | "party_history.status"
  | "party_history.type"
  | "party_membership.entity_id"
  | "party_membership.id"
  | "party_membership.party_id"
  | "party_membership.recorded_at"
  | "party_membership.recorded_by"
  | "party_membership.scopes"
  | "party_membership_history.entity_id"
  | "party_membership_history.id"
  | "party_membership_history.party_id"
  | "party_membership_history.party_membership_id"
  | "party_membership_history.recorded_at"
  | "party_membership_history.recorded_by"
  | "party_membership_history.replaced_at"
  | "party_membership_history.replaced_by"
  | "party_membership_history.scopes"
  | "party_membership_setting.email_notifications_enabled"
  | "party_membership_setting.id"
  | "party_membership_setting.party_membership_id"
  | "party_membership_setting.recorded_at"
  | "party_membership_setting.recorded_by"
  | "product_type.business_id"
  | "product_type.id"
  | "product_type.name"
  | "product_type.product_group"
  | "product_type.products"
  | "product_type.service"
  | "service_provider_product_application.id"
  | "service_provider_product_application.product_type_ids"
  | "service_provider_product_application.qualified_at"
  | "service_provider_product_application.recorded_at"
  | "service_provider_product_application.recorded_by"
  | "service_provider_product_application.service_provider_id"
  | "service_provider_product_application.status"
  | "service_provider_product_application.system_operator_id"
  | "service_provider_product_application_comment.content"
  | "service_provider_product_application_comment.created_at"
  | "service_provider_product_application_comment.created_by"
  | "service_provider_product_application_comment.id"
  | "service_provider_product_application_comment.recorded_at"
  | "service_provider_product_application_comment.recorded_by"
  | "service_provider_product_application_comment.service_provider_product_application_id"
  | "service_provider_product_application_comment.visibility"
  | "service_provider_product_application_comment_history.content"
  | "service_provider_product_application_comment_history.created_at"
  | "service_provider_product_application_comment_history.created_by"
  | "service_provider_product_application_comment_history.id"
  | "service_provider_product_application_comment_history.recorded_at"
  | "service_provider_product_application_comment_history.recorded_by"
  | "service_provider_product_application_comment_history.replaced_at"
  | "service_provider_product_application_comment_history.replaced_by"
  | "service_provider_product_application_comment_history.service_provider_product_application_comment_id"
  | "service_provider_product_application_comment_history.service_provider_product_application_id"
  | "service_provider_product_application_comment_history.visibility"
  | "service_provider_product_application_history.id"
  | "service_provider_product_application_history.product_type_ids"
  | "service_provider_product_application_history.qualified_at"
  | "service_provider_product_application_history.recorded_at"
  | "service_provider_product_application_history.recorded_by"
  | "service_provider_product_application_history.replaced_at"
  | "service_provider_product_application_history.replaced_by"
  | "service_provider_product_application_history.service_provider_id"
  | "service_provider_product_application_history.service_provider_product_application_id"
  | "service_provider_product_application_history.status"
  | "service_provider_product_application_history.system_operator_id"
  | "service_provider_product_suspension.id"
  | "service_provider_product_suspension.procuring_system_operator_id"
  | "service_provider_product_suspension.product_type_ids"
  | "service_provider_product_suspension.reason"
  | "service_provider_product_suspension.recorded_at"
  | "service_provider_product_suspension.recorded_by"
  | "service_provider_product_suspension.service_provider_id"
  | "service_provider_product_suspension_comment.content"
  | "service_provider_product_suspension_comment.created_at"
  | "service_provider_product_suspension_comment.created_by"
  | "service_provider_product_suspension_comment.id"
  | "service_provider_product_suspension_comment.recorded_at"
  | "service_provider_product_suspension_comment.recorded_by"
  | "service_provider_product_suspension_comment.service_provider_product_suspension_id"
  | "service_provider_product_suspension_comment.visibility"
  | "service_provider_product_suspension_comment_history.content"
  | "service_provider_product_suspension_comment_history.created_at"
  | "service_provider_product_suspension_comment_history.created_by"
  | "service_provider_product_suspension_comment_history.id"
  | "service_provider_product_suspension_comment_history.recorded_at"
  | "service_provider_product_suspension_comment_history.recorded_by"
  | "service_provider_product_suspension_comment_history.replaced_at"
  | "service_provider_product_suspension_comment_history.replaced_by"
  | "service_provider_product_suspension_comment_history.service_provider_product_suspension_comment_id"
  | "service_provider_product_suspension_comment_history.service_provider_product_suspension_id"
  | "service_provider_product_suspension_comment_history.visibility"
  | "service_provider_product_suspension_history.id"
  | "service_provider_product_suspension_history.procuring_system_operator_id"
  | "service_provider_product_suspension_history.product_type_ids"
  | "service_provider_product_suspension_history.reason"
  | "service_provider_product_suspension_history.recorded_at"
  | "service_provider_product_suspension_history.recorded_by"
  | "service_provider_product_suspension_history.replaced_at"
  | "service_provider_product_suspension_history.replaced_by"
  | "service_provider_product_suspension_history.service_provider_id"
  | "service_provider_product_suspension_history.service_provider_product_suspension_id"
  | "service_providing_group.additional_information"
  | "service_providing_group.bidding_zone"
  | "service_providing_group.business_id"
  | "service_providing_group.business_id_type"
  | "service_providing_group.created_at"
  | "service_providing_group.id"
  | "service_providing_group.name"
  | "service_providing_group.recorded_at"
  | "service_providing_group.recorded_by"
  | "service_providing_group.service_provider_id"
  | "service_providing_group.status"
  | "service_providing_group_grid_prequalification.id"
  | "service_providing_group_grid_prequalification.impacted_system_operator_id"
  | "service_providing_group_grid_prequalification.prequalified_at"
  | "service_providing_group_grid_prequalification.recorded_at"
  | "service_providing_group_grid_prequalification.recorded_by"
  | "service_providing_group_grid_prequalification.service_providing_group_id"
  | "service_providing_group_grid_prequalification.status"
  | "service_providing_group_grid_prequalification_comment.content"
  | "service_providing_group_grid_prequalification_comment.created_at"
  | "service_providing_group_grid_prequalification_comment.created_by"
  | "service_providing_group_grid_prequalification_comment.id"
  | "service_providing_group_grid_prequalification_comment.recorded_at"
  | "service_providing_group_grid_prequalification_comment.recorded_by"
  | "service_providing_group_grid_prequalification_comment.service_providing_group_grid_prequalification_id"
  | "service_providing_group_grid_prequalification_comment.visibility"
  | "service_providing_group_grid_prequalification_comment_history.content"
  | "service_providing_group_grid_prequalification_comment_history.created_at"
  | "service_providing_group_grid_prequalification_comment_history.created_by"
  | "service_providing_group_grid_prequalification_comment_history.id"
  | "service_providing_group_grid_prequalification_comment_history.recorded_at"
  | "service_providing_group_grid_prequalification_comment_history.recorded_by"
  | "service_providing_group_grid_prequalification_comment_history.replaced_at"
  | "service_providing_group_grid_prequalification_comment_history.replaced_by"
  | "service_providing_group_grid_prequalification_comment_history.service_providing_group_grid_prequalification_comment_id"
  | "service_providing_group_grid_prequalification_comment_history.service_providing_group_grid_prequalification_id"
  | "service_providing_group_grid_prequalification_comment_history.visibility"
  | "service_providing_group_grid_prequalification_history.id"
  | "service_providing_group_grid_prequalification_history.impacted_system_operator_id"
  | "service_providing_group_grid_prequalification_history.prequalified_at"
  | "service_providing_group_grid_prequalification_history.recorded_at"
  | "service_providing_group_grid_prequalification_history.recorded_by"
  | "service_providing_group_grid_prequalification_history.replaced_at"
  | "service_providing_group_grid_prequalification_history.replaced_by"
  | "service_providing_group_grid_prequalification_history.service_providing_group_grid_prequalification_id"
  | "service_providing_group_grid_prequalification_history.service_providing_group_id"
  | "service_providing_group_grid_prequalification_history.status"
  | "service_providing_group_grid_prequalification_substation_power.controllable_unit_count"
  | "service_providing_group_grid_prequalification_substation_power.maximum_active_power"
  | "service_providing_group_grid_prequalification_substation_power.service_providing_group_grid_prequalification_id"
  | "service_providing_group_grid_prequalification_substation_power.substation_name"
  | "service_providing_group_grid_prequalification_substation_power.total_approved_maximum_active_power"
  | "service_providing_group_grid_suspension.id"
  | "service_providing_group_grid_suspension.impacted_system_operator_id"
  | "service_providing_group_grid_suspension.reason"
  | "service_providing_group_grid_suspension.recorded_at"
  | "service_providing_group_grid_suspension.recorded_by"
  | "service_providing_group_grid_suspension.service_providing_group_id"
  | "service_providing_group_grid_suspension_comment.content"
  | "service_providing_group_grid_suspension_comment.created_at"
  | "service_providing_group_grid_suspension_comment.created_by"
  | "service_providing_group_grid_suspension_comment.id"
  | "service_providing_group_grid_suspension_comment.recorded_at"
  | "service_providing_group_grid_suspension_comment.recorded_by"
  | "service_providing_group_grid_suspension_comment.service_providing_group_grid_suspension_id"
  | "service_providing_group_grid_suspension_comment.visibility"
  | "service_providing_group_grid_suspension_comment_history.content"
  | "service_providing_group_grid_suspension_comment_history.created_at"
  | "service_providing_group_grid_suspension_comment_history.created_by"
  | "service_providing_group_grid_suspension_comment_history.id"
  | "service_providing_group_grid_suspension_comment_history.recorded_at"
  | "service_providing_group_grid_suspension_comment_history.recorded_by"
  | "service_providing_group_grid_suspension_comment_history.replaced_at"
  | "service_providing_group_grid_suspension_comment_history.replaced_by"
  | "service_providing_group_grid_suspension_comment_history.service_providing_group_grid_suspension_comment_id"
  | "service_providing_group_grid_suspension_comment_history.service_providing_group_grid_suspension_id"
  | "service_providing_group_grid_suspension_comment_history.visibility"
  | "service_providing_group_grid_suspension_history.id"
  | "service_providing_group_grid_suspension_history.impacted_system_operator_id"
  | "service_providing_group_grid_suspension_history.reason"
  | "service_providing_group_grid_suspension_history.recorded_at"
  | "service_providing_group_grid_suspension_history.recorded_by"
  | "service_providing_group_grid_suspension_history.replaced_at"
  | "service_providing_group_grid_suspension_history.replaced_by"
  | "service_providing_group_grid_suspension_history.service_providing_group_grid_suspension_id"
  | "service_providing_group_grid_suspension_history.service_providing_group_id"
  | "service_providing_group_history.additional_information"
  | "service_providing_group_history.bidding_zone"
  | "service_providing_group_history.business_id"
  | "service_providing_group_history.business_id_type"
  | "service_providing_group_history.created_at"
  | "service_providing_group_history.id"
  | "service_providing_group_history.name"
  | "service_providing_group_history.recorded_at"
  | "service_providing_group_history.recorded_by"
  | "service_providing_group_history.replaced_at"
  | "service_providing_group_history.replaced_by"
  | "service_providing_group_history.service_provider_id"
  | "service_providing_group_history.service_providing_group_id"
  | "service_providing_group_history.status"
  | "service_providing_group_membership.controllable_unit_id"
  | "service_providing_group_membership.id"
  | "service_providing_group_membership.recorded_at"
  | "service_providing_group_membership.recorded_by"
  | "service_providing_group_membership.service_providing_group_id"
  | "service_providing_group_membership.valid_from"
  | "service_providing_group_membership.valid_to"
  | "service_providing_group_membership_history.controllable_unit_id"
  | "service_providing_group_membership_history.id"
  | "service_providing_group_membership_history.recorded_at"
  | "service_providing_group_membership_history.recorded_by"
  | "service_providing_group_membership_history.replaced_at"
  | "service_providing_group_membership_history.replaced_by"
  | "service_providing_group_membership_history.service_providing_group_id"
  | "service_providing_group_membership_history.service_providing_group_membership_id"
  | "service_providing_group_membership_history.valid_from"
  | "service_providing_group_membership_history.valid_to"
  | "service_providing_group_power_per_substation.id"
  | "service_providing_group_power_per_substation.service_providing_group_id"
  | "service_providing_group_power_per_substation.substations"
  | "service_providing_group_product_application.additional_information"
  | "service_providing_group_product_application.application_details"
  | "service_providing_group_product_application.assessment_details"
  | "service_providing_group_product_application.complete_at"
  | "service_providing_group_product_application.created_at"
  | "service_providing_group_product_application.id"
  | "service_providing_group_product_application.maximum_active_power_down"
  | "service_providing_group_product_application.maximum_active_power_up"
  | "service_providing_group_product_application.prequalification_expires_at"
  | "service_providing_group_product_application.prequalified_at"
  | "service_providing_group_product_application.procuring_system_operator_id"
  | "service_providing_group_product_application.product_type_ids"
  | "service_providing_group_product_application.ramping_capability"
  | "service_providing_group_product_application.ramping_description"
  | "service_providing_group_product_application.recorded_at"
  | "service_providing_group_product_application.recorded_by"
  | "service_providing_group_product_application.requested_at"
  | "service_providing_group_product_application.service_providing_group_id"
  | "service_providing_group_product_application.status"
  | "service_providing_group_product_application.verified_at"
  | "service_providing_group_product_application_comment.content"
  | "service_providing_group_product_application_comment.created_at"
  | "service_providing_group_product_application_comment.created_by"
  | "service_providing_group_product_application_comment.id"
  | "service_providing_group_product_application_comment.recorded_at"
  | "service_providing_group_product_application_comment.recorded_by"
  | "service_providing_group_product_application_comment.service_providing_group_product_application_id"
  | "service_providing_group_product_application_comment.visibility"
  | "service_providing_group_product_application_comment_history.content"
  | "service_providing_group_product_application_comment_history.created_at"
  | "service_providing_group_product_application_comment_history.created_by"
  | "service_providing_group_product_application_comment_history.id"
  | "service_providing_group_product_application_comment_history.recorded_at"
  | "service_providing_group_product_application_comment_history.recorded_by"
  | "service_providing_group_product_application_comment_history.replaced_at"
  | "service_providing_group_product_application_comment_history.replaced_by"
  | "service_providing_group_product_application_comment_history.service_providing_group_product_application_comment_id"
  | "service_providing_group_product_application_comment_history.service_providing_group_product_application_id"
  | "service_providing_group_product_application_comment_history.visibility"
  | "service_providing_group_product_application_history.additional_information"
  | "service_providing_group_product_application_history.application_details"
  | "service_providing_group_product_application_history.assessment_details"
  | "service_providing_group_product_application_history.complete_at"
  | "service_providing_group_product_application_history.created_at"
  | "service_providing_group_product_application_history.id"
  | "service_providing_group_product_application_history.maximum_active_power_down"
  | "service_providing_group_product_application_history.maximum_active_power_up"
  | "service_providing_group_product_application_history.prequalification_expires_at"
  | "service_providing_group_product_application_history.prequalified_at"
  | "service_providing_group_product_application_history.procuring_system_operator_id"
  | "service_providing_group_product_application_history.product_type_ids"
  | "service_providing_group_product_application_history.ramping_capability"
  | "service_providing_group_product_application_history.ramping_description"
  | "service_providing_group_product_application_history.recorded_at"
  | "service_providing_group_product_application_history.recorded_by"
  | "service_providing_group_product_application_history.replaced_at"
  | "service_providing_group_product_application_history.replaced_by"
  | "service_providing_group_product_application_history.requested_at"
  | "service_providing_group_product_application_history.service_providing_group_id"
  | "service_providing_group_product_application_history.service_providing_group_product_application_id"
  | "service_providing_group_product_application_history.status"
  | "service_providing_group_product_application_history.verified_at"
  | "service_providing_group_product_suspension.id"
  | "service_providing_group_product_suspension.procuring_system_operator_id"
  | "service_providing_group_product_suspension.product_type_ids"
  | "service_providing_group_product_suspension.reason"
  | "service_providing_group_product_suspension.recorded_at"
  | "service_providing_group_product_suspension.recorded_by"
  | "service_providing_group_product_suspension.service_providing_group_id"
  | "service_providing_group_product_suspension_comment.content"
  | "service_providing_group_product_suspension_comment.created_at"
  | "service_providing_group_product_suspension_comment.created_by"
  | "service_providing_group_product_suspension_comment.id"
  | "service_providing_group_product_suspension_comment.recorded_at"
  | "service_providing_group_product_suspension_comment.recorded_by"
  | "service_providing_group_product_suspension_comment.service_providing_group_product_suspension_id"
  | "service_providing_group_product_suspension_comment.visibility"
  | "service_providing_group_product_suspension_comment_history.content"
  | "service_providing_group_product_suspension_comment_history.created_at"
  | "service_providing_group_product_suspension_comment_history.created_by"
  | "service_providing_group_product_suspension_comment_history.id"
  | "service_providing_group_product_suspension_comment_history.recorded_at"
  | "service_providing_group_product_suspension_comment_history.recorded_by"
  | "service_providing_group_product_suspension_comment_history.replaced_at"
  | "service_providing_group_product_suspension_comment_history.replaced_by"
  | "service_providing_group_product_suspension_comment_history.service_providing_group_product_suspension_comment_id"
  | "service_providing_group_product_suspension_comment_history.service_providing_group_product_suspension_id"
  | "service_providing_group_product_suspension_comment_history.visibility"
  | "service_providing_group_product_suspension_history.id"
  | "service_providing_group_product_suspension_history.procuring_system_operator_id"
  | "service_providing_group_product_suspension_history.product_type_ids"
  | "service_providing_group_product_suspension_history.reason"
  | "service_providing_group_product_suspension_history.recorded_at"
  | "service_providing_group_product_suspension_history.recorded_by"
  | "service_providing_group_product_suspension_history.replaced_at"
  | "service_providing_group_product_suspension_history.replaced_by"
  | "service_providing_group_product_suspension_history.service_providing_group_id"
  | "service_providing_group_product_suspension_history.service_providing_group_product_suspension_id"
  | "service_providing_group_summary.controllable_unit"
  | "service_providing_group_summary.id"
  | "service_providing_group_summary.service_providing_group_id"
  | "service_providing_group_summary.technical_resource"
  | "substation.business_id"
  | "substation.business_id_type"
  | "substation.id"
  | "substation.kind"
  | "substation.name"
  | "substation.position"
  | "substation.primary_concessionaire"
  | "substation.recorded_at"
  | "substation.recorded_by"
  | "substation.status"
  | "substation.substation_cluster_id"
  | "substation.voltage_levels"
  | "substation_cluster.area"
  | "substation_cluster.averaged_position"
  | "substation_cluster.business_id"
  | "substation_cluster.business_id_type"
  | "substation_cluster.id"
  | "substation_cluster.name"
  | "substation_cluster.recorded_at"
  | "substation_cluster.recorded_by"
  | "substation_cluster.status"
  | "system_operator_product_type.id"
  | "system_operator_product_type.product_type_id"
  | "system_operator_product_type.recorded_at"
  | "system_operator_product_type.recorded_by"
  | "system_operator_product_type.status"
  | "system_operator_product_type.system_operator_id"
  | "system_operator_product_type_history.id"
  | "system_operator_product_type_history.product_type_id"
  | "system_operator_product_type_history.recorded_at"
  | "system_operator_product_type_history.recorded_by"
  | "system_operator_product_type_history.replaced_at"
  | "system_operator_product_type_history.replaced_by"
  | "system_operator_product_type_history.status"
  | "system_operator_product_type_history.system_operator_id"
  | "system_operator_product_type_history.system_operator_product_type_id"
  | "technical_resource.additional_information"
  | "technical_resource.business_id"
  | "technical_resource.business_id_type"
  | "technical_resource.category"
  | "technical_resource.controllable_unit_id"
  | "technical_resource.device_type"
  | "technical_resource.id"
  | "technical_resource.make"
  | "technical_resource.maximum_active_power"
  | "technical_resource.model"
  | "technical_resource.name"
  | "technical_resource.recorded_at"
  | "technical_resource.recorded_by"
  | "technical_resource.technology"
  | "technical_resource_history.additional_information"
  | "technical_resource_history.business_id"
  | "technical_resource_history.business_id_type"
  | "technical_resource_history.category"
  | "technical_resource_history.controllable_unit_id"
  | "technical_resource_history.device_type"
  | "technical_resource_history.id"
  | "technical_resource_history.make"
  | "technical_resource_history.maximum_active_power"
  | "technical_resource_history.model"
  | "technical_resource_history.name"
  | "technical_resource_history.recorded_at"
  | "technical_resource_history.recorded_by"
  | "technical_resource_history.replaced_at"
  | "technical_resource_history.replaced_by"
  | "technical_resource_history.technical_resource_id"
  | "technical_resource_history.technology";

export const fieldLabels: Record<string, Record<FieldLabel, string>> = {
  en: {
    "controllable_unit.id": "ID",
    "controllable_unit.business_id": "Business ID",
    "controllable_unit.name": "Name",
    "controllable_unit.start_date": "Start date",
    "controllable_unit.status": "Status",
    "controllable_unit.regulation_direction": "Regulation direction",
    "controllable_unit.maximum_active_power": "Flexible power",
    "controllable_unit.is_small": "Small",
    "controllable_unit.accounting_point_id": "Accounting point ID",
    "controllable_unit.additional_information": "Additional information",
    "controllable_unit.recorded_at": "Recorded at",
    "controllable_unit.recorded_by": "Recorded by",
    "controllable_unit_history.id": "ID",
    "controllable_unit_history.business_id": "Business ID",
    "controllable_unit_history.name": "Name",
    "controllable_unit_history.start_date": "Start date",
    "controllable_unit_history.status": "Status",
    "controllable_unit_history.regulation_direction": "Regulation direction",
    "controllable_unit_history.maximum_active_power": "Flexible power",
    "controllable_unit_history.is_small": "Small",
    "controllable_unit_history.accounting_point_id": "Accounting point ID",
    "controllable_unit_history.additional_information":
      "Additional information",
    "controllable_unit_history.recorded_at": "Recorded at",
    "controllable_unit_history.recorded_by": "Recorded by",
    "controllable_unit_history.controllable_unit_id": "Controllable Unit",
    "controllable_unit_history.replaced_at": "Replaced at",
    "controllable_unit_history.replaced_by": "Replaced by",
    "controllable_unit_suspension.id": "ID",
    "controllable_unit_suspension.controllable_unit_id": "Controllable Unit",
    "controllable_unit_suspension.impacted_system_operator_id":
      "Impacted system operator",
    "controllable_unit_suspension.reason": "Reason",
    "controllable_unit_suspension.recorded_at": "Recorded at",
    "controllable_unit_suspension.recorded_by": "Recorded by",
    "controllable_unit_suspension_history.id": "ID",
    "controllable_unit_suspension_history.controllable_unit_id":
      "Controllable Unit",
    "controllable_unit_suspension_history.impacted_system_operator_id":
      "Impacted system operator",
    "controllable_unit_suspension_history.reason": "Reason",
    "controllable_unit_suspension_history.recorded_at": "Recorded at",
    "controllable_unit_suspension_history.recorded_by": "Recorded by",
    "controllable_unit_suspension_history.controllable_unit_suspension_id":
      "Controllable Unit Suspension",
    "controllable_unit_suspension_history.replaced_at": "Replaced at",
    "controllable_unit_suspension_history.replaced_by": "Replaced by",
    "controllable_unit_suspension_comment.id": "ID",
    "controllable_unit_suspension_comment.created_by": "Created by",
    "controllable_unit_suspension_comment.visibility": "Visibility",
    "controllable_unit_suspension_comment.content": "Content",
    "controllable_unit_suspension_comment.created_at": "Created at",
    "controllable_unit_suspension_comment.recorded_at": "Recorded at",
    "controllable_unit_suspension_comment.recorded_by": "Recorded by",
    "controllable_unit_suspension_comment.controllable_unit_suspension_id":
      "Controllable Unit Suspension",
    "controllable_unit_suspension_comment_history.id": "ID",
    "controllable_unit_suspension_comment_history.created_by": "Created by",
    "controllable_unit_suspension_comment_history.visibility": "Visibility",
    "controllable_unit_suspension_comment_history.content": "Content",
    "controllable_unit_suspension_comment_history.created_at": "Created at",
    "controllable_unit_suspension_comment_history.recorded_at": "Recorded at",
    "controllable_unit_suspension_comment_history.recorded_by": "Recorded by",
    "controllable_unit_suspension_comment_history.controllable_unit_suspension_id":
      "Controllable Unit Suspension",
    "controllable_unit_suspension_comment_history.controllable_unit_suspension_comment_id":
      "Comment ID",
    "controllable_unit_suspension_comment_history.replaced_at": "Replaced at",
    "controllable_unit_suspension_comment_history.replaced_by": "Replaced by",
    "controllable_unit_service_provider.id": "ID",
    "controllable_unit_service_provider.controllable_unit_id":
      "Controllable unit",
    "controllable_unit_service_provider.service_provider_id":
      "Service provider",
    "controllable_unit_service_provider.end_user_id": "End user",
    "controllable_unit_service_provider.contract_reference":
      "Contract reference",
    "controllable_unit_service_provider.valid_from": "Valid from",
    "controllable_unit_service_provider.valid_to": "Valid to",
    "controllable_unit_service_provider.recorded_at": "Recorded at",
    "controllable_unit_service_provider.recorded_by": "Recorded by",
    "controllable_unit_service_provider_history.id": "ID",
    "controllable_unit_service_provider_history.controllable_unit_id":
      "Controllable unit",
    "controllable_unit_service_provider_history.service_provider_id":
      "Service provider",
    "controllable_unit_service_provider_history.end_user_id": "End user",
    "controllable_unit_service_provider_history.contract_reference":
      "Contract reference",
    "controllable_unit_service_provider_history.valid_from": "Valid from",
    "controllable_unit_service_provider_history.valid_to": "Valid to",
    "controllable_unit_service_provider_history.recorded_at": "Recorded at",
    "controllable_unit_service_provider_history.recorded_by": "Recorded by",
    "controllable_unit_service_provider_history.controllable_unit_service_provider_id":
      "Controllable Unit Service Provider",
    "controllable_unit_service_provider_history.replaced_at": "Replaced at",
    "controllable_unit_service_provider_history.replaced_by": "Replaced by",
    "controllable_unit_summary.id": "ID",
    "controllable_unit_summary.controllable_unit_id": "ID",
    "controllable_unit_summary.technical_resource":
      "Technical resource aggregates",
    "service_providing_group_power_per_substation.id": "ID",
    "service_providing_group_power_per_substation.service_providing_group_id":
      "Service Providing Group ID",
    "service_providing_group_power_per_substation.substations":
      "Per-substation aggregates",
    "service_providing_group_grid_prequalification_substation_power.service_providing_group_grid_prequalification_id":
      "Service Providing Group Grid Prequalification ID",
    "service_providing_group_grid_prequalification_substation_power.substation_name":
      "Substation Name",
    "service_providing_group_grid_prequalification_substation_power.controllable_unit_count":
      "Controllable unit count",
    "service_providing_group_grid_prequalification_substation_power.maximum_active_power":
      "Maximum active power",
    "service_providing_group_grid_prequalification_substation_power.total_approved_maximum_active_power":
      "Total approved maximum active power",
    "service_providing_group_summary.id": "ID",
    "service_providing_group_summary.service_providing_group_id":
      "Service Providing Group ID",
    "service_providing_group_summary.controllable_unit":
      "Controllable unit aggregates",
    "service_providing_group_summary.technical_resource":
      "Technical resource aggregates",
    "service_providing_group.id": "ID",
    "service_providing_group.name": "Name",
    "service_providing_group.service_provider_id": "Service provider",
    "service_providing_group.bidding_zone": "Bidding zone",
    "service_providing_group.status": "Status",
    "service_providing_group.additional_information": "Additional information",
    "service_providing_group.created_at": "Created at",
    "service_providing_group.business_id": "Business ID",
    "service_providing_group.business_id_type": "Business ID type",
    "service_providing_group.recorded_at": "Recorded at",
    "service_providing_group.recorded_by": "Recorded by",
    "service_providing_group_history.id": "ID",
    "service_providing_group_history.name": "Name",
    "service_providing_group_history.service_provider_id": "Service provider",
    "service_providing_group_history.bidding_zone": "Bidding zone",
    "service_providing_group_history.status": "Status",
    "service_providing_group_history.additional_information":
      "Additional information",
    "service_providing_group_history.created_at": "Created at",
    "service_providing_group_history.business_id": "Business ID",
    "service_providing_group_history.business_id_type": "Business ID type",
    "service_providing_group_history.recorded_at": "Recorded at",
    "service_providing_group_history.recorded_by": "Recorded by",
    "service_providing_group_history.service_providing_group_id":
      "Service Providing Group",
    "service_providing_group_history.replaced_at": "Replaced at",
    "service_providing_group_history.replaced_by": "Replaced by",
    "service_providing_group_membership.id": "ID",
    "service_providing_group_membership.controllable_unit_id":
      "Controllable unit",
    "service_providing_group_membership.service_providing_group_id":
      "Service providing group",
    "service_providing_group_membership.valid_from": "Valid from",
    "service_providing_group_membership.valid_to": "Valid to",
    "service_providing_group_membership.recorded_at": "Recorded at",
    "service_providing_group_membership.recorded_by": "Recorded by",
    "service_providing_group_membership_history.id": "ID",
    "service_providing_group_membership_history.controllable_unit_id":
      "Controllable unit",
    "service_providing_group_membership_history.service_providing_group_id":
      "Service providing group",
    "service_providing_group_membership_history.valid_from": "Valid from",
    "service_providing_group_membership_history.valid_to": "Valid to",
    "service_providing_group_membership_history.recorded_at": "Recorded at",
    "service_providing_group_membership_history.recorded_by": "Recorded by",
    "service_providing_group_membership_history.service_providing_group_membership_id":
      "Service Providing Group Membership",
    "service_providing_group_membership_history.replaced_at": "Replaced at",
    "service_providing_group_membership_history.replaced_by": "Replaced by",
    "service_providing_group_grid_prequalification.id": "ID",
    "service_providing_group_grid_prequalification.service_providing_group_id":
      "Service providing group",
    "service_providing_group_grid_prequalification.impacted_system_operator_id":
      "Impacted system operator",
    "service_providing_group_grid_prequalification.status": "Status",
    "service_providing_group_grid_prequalification.prequalified_at":
      "Prequalified at",
    "service_providing_group_grid_prequalification.recorded_at": "Recorded at",
    "service_providing_group_grid_prequalification.recorded_by": "Recorded by",
    "service_providing_group_grid_prequalification_history.id": "ID",
    "service_providing_group_grid_prequalification_history.service_providing_group_id":
      "Service providing group",
    "service_providing_group_grid_prequalification_history.impacted_system_operator_id":
      "Impacted system operator",
    "service_providing_group_grid_prequalification_history.status": "Status",
    "service_providing_group_grid_prequalification_history.prequalified_at":
      "Prequalified at",
    "service_providing_group_grid_prequalification_history.recorded_at":
      "Recorded at",
    "service_providing_group_grid_prequalification_history.recorded_by":
      "Recorded by",
    "service_providing_group_grid_prequalification_history.service_providing_group_grid_prequalification_id":
      "Service Providing Group Grid Prequalification",
    "service_providing_group_grid_prequalification_history.replaced_at":
      "Replaced at",
    "service_providing_group_grid_prequalification_history.replaced_by":
      "Replaced by",
    "service_providing_group_grid_prequalification_comment.id": "ID",
    "service_providing_group_grid_prequalification_comment.created_by":
      "Created by",
    "service_providing_group_grid_prequalification_comment.visibility":
      "Visibility",
    "service_providing_group_grid_prequalification_comment.content": "Content",
    "service_providing_group_grid_prequalification_comment.created_at":
      "Created at",
    "service_providing_group_grid_prequalification_comment.recorded_at":
      "Recorded at",
    "service_providing_group_grid_prequalification_comment.recorded_by":
      "Recorded by",
    "service_providing_group_grid_prequalification_comment.service_providing_group_grid_prequalification_id":
      "Service Providing Group Grid Prequalification",
    "service_providing_group_grid_prequalification_comment_history.id": "ID",
    "service_providing_group_grid_prequalification_comment_history.created_by":
      "Created by",
    "service_providing_group_grid_prequalification_comment_history.visibility":
      "Visibility",
    "service_providing_group_grid_prequalification_comment_history.content":
      "Content",
    "service_providing_group_grid_prequalification_comment_history.created_at":
      "Created at",
    "service_providing_group_grid_prequalification_comment_history.recorded_at":
      "Recorded at",
    "service_providing_group_grid_prequalification_comment_history.recorded_by":
      "Recorded by",
    "service_providing_group_grid_prequalification_comment_history.service_providing_group_grid_prequalification_id":
      "Service Providing Group Grid Prequalification",
    "service_providing_group_grid_prequalification_comment_history.service_providing_group_grid_prequalification_comment_id":
      "Comment ID",
    "service_providing_group_grid_prequalification_comment_history.replaced_at":
      "Replaced at",
    "service_providing_group_grid_prequalification_comment_history.replaced_by":
      "Replaced by",
    "service_providing_group_grid_suspension.id": "ID",
    "service_providing_group_grid_suspension.impacted_system_operator_id":
      "Impacted system operator",
    "service_providing_group_grid_suspension.service_providing_group_id":
      "Service providing group",
    "service_providing_group_grid_suspension.reason": "Reason",
    "service_providing_group_grid_suspension.recorded_at": "Recorded at",
    "service_providing_group_grid_suspension.recorded_by": "Recorded by",
    "service_providing_group_grid_suspension_history.id": "ID",
    "service_providing_group_grid_suspension_history.impacted_system_operator_id":
      "Impacted system operator",
    "service_providing_group_grid_suspension_history.service_providing_group_id":
      "Service providing group",
    "service_providing_group_grid_suspension_history.reason": "Reason",
    "service_providing_group_grid_suspension_history.recorded_at":
      "Recorded at",
    "service_providing_group_grid_suspension_history.recorded_by":
      "Recorded by",
    "service_providing_group_grid_suspension_history.service_providing_group_grid_suspension_id":
      "Service Providing Group Grid Suspension",
    "service_providing_group_grid_suspension_history.replaced_at":
      "Replaced at",
    "service_providing_group_grid_suspension_history.replaced_by":
      "Replaced by",
    "service_providing_group_grid_suspension_comment.id": "ID",
    "service_providing_group_grid_suspension_comment.created_by": "Created by",
    "service_providing_group_grid_suspension_comment.visibility": "Visibility",
    "service_providing_group_grid_suspension_comment.content": "Content",
    "service_providing_group_grid_suspension_comment.created_at": "Created at",
    "service_providing_group_grid_suspension_comment.recorded_at":
      "Recorded at",
    "service_providing_group_grid_suspension_comment.recorded_by":
      "Recorded by",
    "service_providing_group_grid_suspension_comment.service_providing_group_grid_suspension_id":
      "Service Providing Group Grid Suspension",
    "service_providing_group_grid_suspension_comment_history.id": "ID",
    "service_providing_group_grid_suspension_comment_history.created_by":
      "Created by",
    "service_providing_group_grid_suspension_comment_history.visibility":
      "Visibility",
    "service_providing_group_grid_suspension_comment_history.content":
      "Content",
    "service_providing_group_grid_suspension_comment_history.created_at":
      "Created at",
    "service_providing_group_grid_suspension_comment_history.recorded_at":
      "Recorded at",
    "service_providing_group_grid_suspension_comment_history.recorded_by":
      "Recorded by",
    "service_providing_group_grid_suspension_comment_history.service_providing_group_grid_suspension_id":
      "Service Providing Group Grid Suspension",
    "service_providing_group_grid_suspension_comment_history.service_providing_group_grid_suspension_comment_id":
      "Comment ID",
    "service_providing_group_grid_suspension_comment_history.replaced_at":
      "Replaced at",
    "service_providing_group_grid_suspension_comment_history.replaced_by":
      "Replaced by",
    "entity.id": "ID",
    "entity.business_id": "Business ID",
    "entity.business_id_type": "Business ID type",
    "entity.name": "Name",
    "entity.type": "Type",
    "entity.recorded_at": "Recorded at",
    "entity.recorded_by": "Recorded by",
    "entity_client.id": "ID",
    "entity_client.entity_id": "Entity",
    "entity_client.name": "Name",
    "entity_client.client_id": "Client ID",
    "entity_client.party_id": "Party",
    "entity_client.scopes": "Scopes",
    "entity_client.public_key": "Public key",
    "entity_client.recorded_at": "Recorded at",
    "entity_client.recorded_by": "Recorded by",
    "party.id": "ID",
    "party.business_id": "Business ID",
    "party.business_id_type": "Business ID type",
    "party.entity_id": "Entity",
    "party.name": "Name",
    "party.role": "Role",
    "party.type": "Type",
    "party.status": "Status",
    "party.recorded_at": "Recorded at",
    "party.recorded_by": "Recorded by",
    "party_history.id": "ID",
    "party_history.business_id": "Business ID",
    "party_history.business_id_type": "Business ID type",
    "party_history.entity_id": "Entity",
    "party_history.name": "Name",
    "party_history.role": "Role",
    "party_history.type": "Type",
    "party_history.status": "Status",
    "party_history.recorded_at": "Recorded at",
    "party_history.recorded_by": "Recorded by",
    "party_history.party_id": "Party",
    "party_history.replaced_at": "Replaced at",
    "party_history.replaced_by": "Replaced by",
    "party_membership.id": "ID",
    "party_membership.party_id": "Party",
    "party_membership.entity_id": "Entity",
    "party_membership.scopes": "Scopes",
    "party_membership.recorded_at": "Recorded at",
    "party_membership.recorded_by": "Recorded by",
    "party_membership_history.id": "ID",
    "party_membership_history.party_id": "Party",
    "party_membership_history.entity_id": "Entity",
    "party_membership_history.scopes": "Scopes",
    "party_membership_history.recorded_at": "Recorded at",
    "party_membership_history.recorded_by": "Recorded by",
    "party_membership_history.party_membership_id": "Party Membership",
    "party_membership_history.replaced_at": "Replaced at",
    "party_membership_history.replaced_by": "Replaced by",
    "party_membership_setting.id": "ID",
    "party_membership_setting.party_membership_id": "Party membership",
    "party_membership_setting.email_notifications_enabled":
      "Email notifications",
    "party_membership_setting.recorded_at": "Recorded at",
    "party_membership_setting.recorded_by": "Recorded by",
    "identity.id": "ID",
    "identity.entity_id": "Entity",
    "identity.entity_name": "Entity name",
    "identity.party_id": "Party",
    "identity.party_name": "Party name",
    "technical_resource.id": "ID",
    "technical_resource.name": "Name",
    "technical_resource.controllable_unit_id": "Controllable Unit",
    "technical_resource.technology": "Technology",
    "technical_resource.category": "Category",
    "technical_resource.maximum_active_power": "Rated power",
    "technical_resource.device_type": "Device type",
    "technical_resource.make": "Make",
    "technical_resource.model": "Model",
    "technical_resource.business_id": "Business ID",
    "technical_resource.business_id_type": "Business ID type",
    "technical_resource.additional_information": "Additional information",
    "technical_resource.recorded_at": "Recorded at",
    "technical_resource.recorded_by": "Recorded by",
    "technical_resource_history.id": "ID",
    "technical_resource_history.name": "Name",
    "technical_resource_history.controllable_unit_id": "Controllable Unit",
    "technical_resource_history.technology": "Technology",
    "technical_resource_history.category": "Category",
    "technical_resource_history.maximum_active_power": "Rated power",
    "technical_resource_history.device_type": "Device type",
    "technical_resource_history.make": "Make",
    "technical_resource_history.model": "Model",
    "technical_resource_history.business_id": "Business ID",
    "technical_resource_history.business_id_type": "Business ID type",
    "technical_resource_history.additional_information":
      "Additional information",
    "technical_resource_history.recorded_at": "Recorded at",
    "technical_resource_history.recorded_by": "Recorded by",
    "technical_resource_history.technical_resource_id": "Technical Resource",
    "technical_resource_history.replaced_at": "Replaced at",
    "technical_resource_history.replaced_by": "Replaced by",
    "event.id": "ID",
    "event.specversion": "Specification version",
    "event.time": "Time",
    "event.type": "Type",
    "event.source": "Source",
    "event.subject": "Subject",
    "event.data": "Data",
    "notification.id": "ID",
    "notification.acknowledged": "Acknowledged",
    "notification.event_id": "Event ID",
    "notification.party_id": "Party",
    "notification.recorded_at": "Recorded at",
    "notification.recorded_by": "Recorded by",
    "accounting_point.id": "ID",
    "accounting_point.business_id": "Business ID",
    "accounting_point.system_operator_id": "System operator",
    "accounting_point.location": "Location",
    "accounting_point.recorded_at": "Recorded at",
    "accounting_point.recorded_by": "Recorded by",
    "accounting_point_balance_responsible_party.accounting_point_id":
      "Accounting point",
    "accounting_point_balance_responsible_party.balance_responsible_party_id":
      "Balance responsible party",
    "accounting_point_balance_responsible_party.energy_direction":
      "Energy direction",
    "accounting_point_balance_responsible_party.valid_from": "Valid from",
    "accounting_point_balance_responsible_party.valid_to": "Valid to",
    "accounting_point_bidding_zone.accounting_point_id": "Accounting point",
    "accounting_point_bidding_zone.bidding_zone": "Bidding zone",
    "accounting_point_bidding_zone.valid_from": "Valid from",
    "accounting_point_bidding_zone.valid_to": "Valid to",
    "accounting_point_end_user.accounting_point_id": "Accounting point",
    "accounting_point_end_user.end_user_id": "End User",
    "accounting_point_end_user.valid_from": "Valid from",
    "accounting_point_end_user.valid_to": "Valid to",
    "accounting_point_energy_supplier.accounting_point_id": "Accounting point",
    "accounting_point_energy_supplier.energy_supplier_id": "Energy supplier",
    "accounting_point_energy_supplier.valid_from": "Valid from",
    "accounting_point_energy_supplier.valid_to": "Valid to",
    "metering_grid_area.id": "ID",
    "metering_grid_area.business_id": "Business ID",
    "metering_grid_area.business_id_type": "Business ID type",
    "metering_grid_area.name": "Name",
    "metering_grid_area.status": "Status",
    "accounting_point_metering_grid_area.accounting_point_id":
      "Accounting point",
    "accounting_point_metering_grid_area.metering_grid_area_id":
      "Metering grid area",
    "accounting_point_metering_grid_area.valid_from": "Valid from",
    "accounting_point_metering_grid_area.valid_to": "Valid to",
    "substation_cluster.id": "ID",
    "substation_cluster.name": "Name",
    "substation_cluster.business_id": "Business ID",
    "substation_cluster.business_id_type": "Business ID type",
    "substation_cluster.averaged_position": "Averaged position",
    "substation_cluster.area": "Area",
    "substation_cluster.status": "Status",
    "substation_cluster.recorded_at": "Recorded at",
    "substation_cluster.recorded_by": "Recorded by",
    "substation.id": "ID",
    "substation.name": "Name",
    "substation.business_id": "Business ID",
    "substation.business_id_type": "Business ID type",
    "substation.kind": "Kind",
    "substation.primary_concessionaire": "Primary concessionaire",
    "substation.substation_cluster_id": "Substation cluster",
    "substation.voltage_levels": "Voltage levels",
    "substation.position": "Position",
    "substation.status": "Status",
    "substation.recorded_at": "Recorded at",
    "substation.recorded_by": "Recorded by",
    "line.id": "ID",
    "line.name": "Name",
    "line.business_id": "Business ID",
    "line.business_id_type": "Business ID type",
    "line.from_substation_cluster_id": "From substation cluster",
    "line.to_substation_cluster_id": "To substation cluster",
    "line.line": "Line",
    "line.status": "Status",
    "line.recorded_at": "Recorded at",
    "line.recorded_by": "Recorded by",
    "area.id": "ID",
    "area.name": "Name",
    "area.business_id": "Business ID",
    "area.recorded_at": "Recorded at",
    "area.recorded_by": "Recorded by",
    "area_member.id": "ID",
    "area_member.area_id": "Area",
    "area_member.substation_cluster_id": "Substation cluster",
    "area_member.line_id": "Line",
    "area_member.recorded_at": "Recorded at",
    "area_member.recorded_by": "Recorded by",
    "accounting_point_grid_location.id": "ID",
    "accounting_point_grid_location.accounting_point_id": "Accounting point",
    "accounting_point_grid_location.object_type": "Object type",
    "accounting_point_grid_location.business_id": "Business ID",
    "accounting_point_grid_location.name": "Name",
    "accounting_point_grid_location.nominal_voltage": "Nominal voltage",
    "accounting_point_grid_location.additional_information":
      "Additional information",
    "accounting_point_grid_location.source": "Source",
    "accounting_point_grid_location.quality": "Quality",
    "accounting_point_grid_location.recorded_at": "Recorded at",
    "accounting_point_grid_location.recorded_by": "Recorded by",
    "accounting_point_grid_location_history.id": "ID",
    "accounting_point_grid_location_history.accounting_point_id":
      "Accounting point",
    "accounting_point_grid_location_history.object_type": "Object type",
    "accounting_point_grid_location_history.business_id": "Business ID",
    "accounting_point_grid_location_history.name": "Name",
    "accounting_point_grid_location_history.nominal_voltage": "Nominal voltage",
    "accounting_point_grid_location_history.additional_information":
      "Additional information",
    "accounting_point_grid_location_history.source": "Source",
    "accounting_point_grid_location_history.quality": "Quality",
    "accounting_point_grid_location_history.recorded_at": "Recorded at",
    "accounting_point_grid_location_history.recorded_by": "Recorded by",
    "accounting_point_grid_location_history.accounting_point_grid_location_id":
      "Accounting Point Grid Location",
    "accounting_point_grid_location_history.replaced_at": "Replaced at",
    "accounting_point_grid_location_history.replaced_by": "Replaced by",
    "product_type.id": "ID",
    "product_type.business_id": "Business ID",
    "product_type.name": "Name",
    "product_type.service": "Service",
    "product_type.products": "Products",
    "product_type.product_group": "Product group",
    "system_operator_product_type.id": "ID",
    "system_operator_product_type.system_operator_id": "System operator",
    "system_operator_product_type.product_type_id": "Product type",
    "system_operator_product_type.status": "Status",
    "system_operator_product_type.recorded_at": "Recorded at",
    "system_operator_product_type.recorded_by": "Recorded by",
    "system_operator_product_type_history.id": "ID",
    "system_operator_product_type_history.system_operator_id":
      "System operator",
    "system_operator_product_type_history.product_type_id": "Product type",
    "system_operator_product_type_history.status": "Status",
    "system_operator_product_type_history.recorded_at": "Recorded at",
    "system_operator_product_type_history.recorded_by": "Recorded by",
    "system_operator_product_type_history.system_operator_product_type_id":
      "System Operator Product Type",
    "system_operator_product_type_history.replaced_at": "Replaced at",
    "system_operator_product_type_history.replaced_by": "Replaced by",
    "service_provider_product_application.id": "ID",
    "service_provider_product_application.service_provider_id":
      "Service provider",
    "service_provider_product_application.system_operator_id":
      "Procuring system operator",
    "service_provider_product_application.product_type_ids": "Product types",
    "service_provider_product_application.status": "Status",
    "service_provider_product_application.qualified_at": "Qualified at",
    "service_provider_product_application.recorded_at": "Recorded at",
    "service_provider_product_application.recorded_by": "Recorded by",
    "service_provider_product_application_history.id": "ID",
    "service_provider_product_application_history.service_provider_id":
      "Service provider",
    "service_provider_product_application_history.system_operator_id":
      "Procuring system operator",
    "service_provider_product_application_history.product_type_ids":
      "Product types",
    "service_provider_product_application_history.status": "Status",
    "service_provider_product_application_history.qualified_at": "Qualified at",
    "service_provider_product_application_history.recorded_at": "Recorded at",
    "service_provider_product_application_history.recorded_by": "Recorded by",
    "service_provider_product_application_history.service_provider_product_application_id":
      "Service Provider Product Application",
    "service_provider_product_application_history.replaced_at": "Replaced at",
    "service_provider_product_application_history.replaced_by": "Replaced by",
    "service_provider_product_application_comment.id": "ID",
    "service_provider_product_application_comment.created_by": "Created by",
    "service_provider_product_application_comment.visibility": "Visibility",
    "service_provider_product_application_comment.content": "Content",
    "service_provider_product_application_comment.created_at": "Created at",
    "service_provider_product_application_comment.recorded_at": "Recorded at",
    "service_provider_product_application_comment.recorded_by": "Recorded by",
    "service_provider_product_application_comment.service_provider_product_application_id":
      "Service Provider Product Application",
    "service_provider_product_application_comment_history.id": "ID",
    "service_provider_product_application_comment_history.created_by":
      "Created by",
    "service_provider_product_application_comment_history.visibility":
      "Visibility",
    "service_provider_product_application_comment_history.content": "Content",
    "service_provider_product_application_comment_history.created_at":
      "Created at",
    "service_provider_product_application_comment_history.recorded_at":
      "Recorded at",
    "service_provider_product_application_comment_history.recorded_by":
      "Recorded by",
    "service_provider_product_application_comment_history.service_provider_product_application_id":
      "Service Provider Product Application",
    "service_provider_product_application_comment_history.service_provider_product_application_comment_id":
      "Comment ID",
    "service_provider_product_application_comment_history.replaced_at":
      "Replaced at",
    "service_provider_product_application_comment_history.replaced_by":
      "Replaced by",
    "service_provider_product_suspension.id": "ID",
    "service_provider_product_suspension.procuring_system_operator_id":
      "Procuring system operator",
    "service_provider_product_suspension.service_provider_id":
      "Service provider",
    "service_provider_product_suspension.product_type_ids": "Product types",
    "service_provider_product_suspension.reason": "Reason",
    "service_provider_product_suspension.recorded_at": "Recorded at",
    "service_provider_product_suspension.recorded_by": "Recorded by",
    "service_provider_product_suspension_history.id": "ID",
    "service_provider_product_suspension_history.procuring_system_operator_id":
      "Procuring system operator",
    "service_provider_product_suspension_history.service_provider_id":
      "Service provider",
    "service_provider_product_suspension_history.product_type_ids":
      "Product types",
    "service_provider_product_suspension_history.reason": "Reason",
    "service_provider_product_suspension_history.recorded_at": "Recorded at",
    "service_provider_product_suspension_history.recorded_by": "Recorded by",
    "service_provider_product_suspension_history.service_provider_product_suspension_id":
      "Service Provider Product Suspension",
    "service_provider_product_suspension_history.replaced_at": "Replaced at",
    "service_provider_product_suspension_history.replaced_by": "Replaced by",
    "service_provider_product_suspension_comment.id": "ID",
    "service_provider_product_suspension_comment.created_by": "Created by",
    "service_provider_product_suspension_comment.visibility": "Visibility",
    "service_provider_product_suspension_comment.content": "Content",
    "service_provider_product_suspension_comment.created_at": "Created at",
    "service_provider_product_suspension_comment.recorded_at": "Recorded at",
    "service_provider_product_suspension_comment.recorded_by": "Recorded by",
    "service_provider_product_suspension_comment.service_provider_product_suspension_id":
      "Service Provider Product Suspension",
    "service_provider_product_suspension_comment_history.id": "ID",
    "service_provider_product_suspension_comment_history.created_by":
      "Created by",
    "service_provider_product_suspension_comment_history.visibility":
      "Visibility",
    "service_provider_product_suspension_comment_history.content": "Content",
    "service_provider_product_suspension_comment_history.created_at":
      "Created at",
    "service_provider_product_suspension_comment_history.recorded_at":
      "Recorded at",
    "service_provider_product_suspension_comment_history.recorded_by":
      "Recorded by",
    "service_provider_product_suspension_comment_history.service_provider_product_suspension_id":
      "Service Provider Product Suspension",
    "service_provider_product_suspension_comment_history.service_provider_product_suspension_comment_id":
      "Comment ID",
    "service_provider_product_suspension_comment_history.replaced_at":
      "Replaced at",
    "service_provider_product_suspension_comment_history.replaced_by":
      "Replaced by",
    "service_providing_group_product_application.id": "ID",
    "service_providing_group_product_application.service_providing_group_id":
      "Service providing group",
    "service_providing_group_product_application.procuring_system_operator_id":
      "Procuring system operator",
    "service_providing_group_product_application.product_type_ids":
      "Product types",
    "service_providing_group_product_application.status": "Status",
    "service_providing_group_product_application.maximum_active_power_up":
      "Maximum active power (up)",
    "service_providing_group_product_application.maximum_active_power_down":
      "Maximum active power (down)",
    "service_providing_group_product_application.additional_information":
      "Additional information",
    "service_providing_group_product_application.prequalified_at":
      "Prequalified at",
    "service_providing_group_product_application.verified_at": "Verified at",
    "service_providing_group_product_application.ramping_capability":
      "Ramping capability",
    "service_providing_group_product_application.ramping_description":
      "Ramping description",
    "service_providing_group_product_application.created_at": "Created at",
    "service_providing_group_product_application.complete_at": "Complete at",
    "service_providing_group_product_application.requested_at": "Requested at",
    "service_providing_group_product_application.prequalification_expires_at":
      "Prequalification expires at",
    "service_providing_group_product_application.application_details":
      "Application details",
    "service_providing_group_product_application.assessment_details":
      "Assessment details",
    "service_providing_group_product_application.recorded_at": "Recorded at",
    "service_providing_group_product_application.recorded_by": "Recorded by",
    "service_providing_group_product_application_history.id": "ID",
    "service_providing_group_product_application_history.service_providing_group_id":
      "Service providing group",
    "service_providing_group_product_application_history.procuring_system_operator_id":
      "Procuring system operator",
    "service_providing_group_product_application_history.product_type_ids":
      "Product types",
    "service_providing_group_product_application_history.status": "Status",
    "service_providing_group_product_application_history.maximum_active_power_up":
      "Maximum active power (up)",
    "service_providing_group_product_application_history.maximum_active_power_down":
      "Maximum active power (down)",
    "service_providing_group_product_application_history.additional_information":
      "Additional information",
    "service_providing_group_product_application_history.prequalified_at":
      "Prequalified at",
    "service_providing_group_product_application_history.verified_at":
      "Verified at",
    "service_providing_group_product_application_history.ramping_capability":
      "Ramping capability",
    "service_providing_group_product_application_history.ramping_description":
      "Ramping description",
    "service_providing_group_product_application_history.created_at":
      "Created at",
    "service_providing_group_product_application_history.complete_at":
      "Complete at",
    "service_providing_group_product_application_history.requested_at":
      "Requested at",
    "service_providing_group_product_application_history.prequalification_expires_at":
      "Prequalification expires at",
    "service_providing_group_product_application_history.application_details":
      "Application details",
    "service_providing_group_product_application_history.assessment_details":
      "Assessment details",
    "service_providing_group_product_application_history.recorded_at":
      "Recorded at",
    "service_providing_group_product_application_history.recorded_by":
      "Recorded by",
    "service_providing_group_product_application_history.service_providing_group_product_application_id":
      "Service Providing Group Product Application",
    "service_providing_group_product_application_history.replaced_at":
      "Replaced at",
    "service_providing_group_product_application_history.replaced_by":
      "Replaced by",
    "service_providing_group_product_application_comment.id": "ID",
    "service_providing_group_product_application_comment.created_by":
      "Created by",
    "service_providing_group_product_application_comment.visibility":
      "Visibility",
    "service_providing_group_product_application_comment.content": "Content",
    "service_providing_group_product_application_comment.created_at":
      "Created at",
    "service_providing_group_product_application_comment.recorded_at":
      "Recorded at",
    "service_providing_group_product_application_comment.recorded_by":
      "Recorded by",
    "service_providing_group_product_application_comment.service_providing_group_product_application_id":
      "Service Providing Group Product Application",
    "service_providing_group_product_application_comment_history.id": "ID",
    "service_providing_group_product_application_comment_history.created_by":
      "Created by",
    "service_providing_group_product_application_comment_history.visibility":
      "Visibility",
    "service_providing_group_product_application_comment_history.content":
      "Content",
    "service_providing_group_product_application_comment_history.created_at":
      "Created at",
    "service_providing_group_product_application_comment_history.recorded_at":
      "Recorded at",
    "service_providing_group_product_application_comment_history.recorded_by":
      "Recorded by",
    "service_providing_group_product_application_comment_history.service_providing_group_product_application_id":
      "Service Providing Group Product Application",
    "service_providing_group_product_application_comment_history.service_providing_group_product_application_comment_id":
      "Comment ID",
    "service_providing_group_product_application_comment_history.replaced_at":
      "Replaced at",
    "service_providing_group_product_application_comment_history.replaced_by":
      "Replaced by",
    "service_providing_group_product_suspension.id": "ID",
    "service_providing_group_product_suspension.procuring_system_operator_id":
      "Procuring system operator",
    "service_providing_group_product_suspension.service_providing_group_id":
      "Service providing group",
    "service_providing_group_product_suspension.product_type_ids":
      "Product typer",
    "service_providing_group_product_suspension.reason": "Reason",
    "service_providing_group_product_suspension.recorded_at": "Recorded at",
    "service_providing_group_product_suspension.recorded_by": "Recorded by",
    "service_providing_group_product_suspension_history.id": "ID",
    "service_providing_group_product_suspension_history.procuring_system_operator_id":
      "Procuring system operator",
    "service_providing_group_product_suspension_history.service_providing_group_id":
      "Service providing group",
    "service_providing_group_product_suspension_history.product_type_ids":
      "Product typer",
    "service_providing_group_product_suspension_history.reason": "Reason",
    "service_providing_group_product_suspension_history.recorded_at":
      "Recorded at",
    "service_providing_group_product_suspension_history.recorded_by":
      "Recorded by",
    "service_providing_group_product_suspension_history.service_providing_group_product_suspension_id":
      "Service Providing Group Product Suspension",
    "service_providing_group_product_suspension_history.replaced_at":
      "Replaced at",
    "service_providing_group_product_suspension_history.replaced_by":
      "Replaced by",
    "service_providing_group_product_suspension_comment.id": "ID",
    "service_providing_group_product_suspension_comment.created_by":
      "Created by",
    "service_providing_group_product_suspension_comment.visibility":
      "Visibility",
    "service_providing_group_product_suspension_comment.content": "Content",
    "service_providing_group_product_suspension_comment.created_at":
      "Created at",
    "service_providing_group_product_suspension_comment.recorded_at":
      "Recorded at",
    "service_providing_group_product_suspension_comment.recorded_by":
      "Recorded by",
    "service_providing_group_product_suspension_comment.service_providing_group_product_suspension_id":
      "Service Providing Group Product Suspension",
    "service_providing_group_product_suspension_comment_history.id": "ID",
    "service_providing_group_product_suspension_comment_history.created_by":
      "Created by",
    "service_providing_group_product_suspension_comment_history.visibility":
      "Visibility",
    "service_providing_group_product_suspension_comment_history.content":
      "Content",
    "service_providing_group_product_suspension_comment_history.created_at":
      "Created at",
    "service_providing_group_product_suspension_comment_history.recorded_at":
      "Recorded at",
    "service_providing_group_product_suspension_comment_history.recorded_by":
      "Recorded by",
    "service_providing_group_product_suspension_comment_history.service_providing_group_product_suspension_id":
      "Service Providing Group Product Suspension",
    "service_providing_group_product_suspension_comment_history.service_providing_group_product_suspension_comment_id":
      "Comment ID",
    "service_providing_group_product_suspension_comment_history.replaced_at":
      "Replaced at",
    "service_providing_group_product_suspension_comment_history.replaced_by":
      "Replaced by",
    "notice.id": "ID",
    "notice.status": "Status",
    "notice.party_id": "Party",
    "notice.type": "Type",
    "notice.source": "Source",
    "notice.data": "Data",
    "notice.recorded_at": "Recorded at",
    "notice.recorded_by": "Recorded by",
  },
  nb: {
    "controllable_unit.id": "ID",
    "controllable_unit.business_id": "Forretnings-ID",
    "controllable_unit.name": "Navn",
    "controllable_unit.start_date": "Startdato",
    "controllable_unit.status": "Status",
    "controllable_unit.regulation_direction": "Reguleringsretning",
    "controllable_unit.maximum_active_power": "Fleksibel effekt",
    "controllable_unit.is_small": "Liten",
    "controllable_unit.accounting_point_id": "Avregningspunkt-ID",
    "controllable_unit.additional_information": "Tilleggsinformasjon",
    "controllable_unit.recorded_at": "Registrert",
    "controllable_unit.recorded_by": "Registrert av",
    "controllable_unit_history.id": "ID",
    "controllable_unit_history.business_id": "Forretnings-ID",
    "controllable_unit_history.name": "Navn",
    "controllable_unit_history.start_date": "Startdato",
    "controllable_unit_history.status": "Status",
    "controllable_unit_history.regulation_direction": "Reguleringsretning",
    "controllable_unit_history.maximum_active_power": "Fleksibel effekt",
    "controllable_unit_history.is_small": "Liten",
    "controllable_unit_history.accounting_point_id": "Avregningspunkt-ID",
    "controllable_unit_history.additional_information": "Tilleggsinformasjon",
    "controllable_unit_history.recorded_at": "Registrert",
    "controllable_unit_history.recorded_by": "Registrert av",
    "controllable_unit_history.controllable_unit_id": "Kontrollerbar enhet",
    "controllable_unit_history.replaced_at": "Erstattet",
    "controllable_unit_history.replaced_by": "Erstattet av",
    "controllable_unit_suspension.id": "ID",
    "controllable_unit_suspension.controllable_unit_id": "Kontrollerbar enhet",
    "controllable_unit_suspension.impacted_system_operator_id":
      "Berørt systemoperatør",
    "controllable_unit_suspension.reason": "Årsak",
    "controllable_unit_suspension.recorded_at": "Registrert",
    "controllable_unit_suspension.recorded_by": "Registrert av",
    "controllable_unit_suspension_history.id": "ID",
    "controllable_unit_suspension_history.controllable_unit_id":
      "Kontrollerbar enhet",
    "controllable_unit_suspension_history.impacted_system_operator_id":
      "Berørt systemoperatør",
    "controllable_unit_suspension_history.reason": "Årsak",
    "controllable_unit_suspension_history.recorded_at": "Registrert",
    "controllable_unit_suspension_history.recorded_by": "Registrert av",
    "controllable_unit_suspension_history.controllable_unit_suspension_id":
      "Suspensjon av kontrollerbar enhet",
    "controllable_unit_suspension_history.replaced_at": "Erstattet",
    "controllable_unit_suspension_history.replaced_by": "Erstattet av",
    "controllable_unit_suspension_comment.id": "ID",
    "controllable_unit_suspension_comment.created_by": "Opprettet av",
    "controllable_unit_suspension_comment.visibility": "Synlighet",
    "controllable_unit_suspension_comment.content": "Innhold",
    "controllable_unit_suspension_comment.created_at": "Opprettet",
    "controllable_unit_suspension_comment.recorded_at": "Registrert",
    "controllable_unit_suspension_comment.recorded_by": "Registrert av",
    "controllable_unit_suspension_comment.controllable_unit_suspension_id":
      "Suspensjon av kontrollerbar enhet",
    "controllable_unit_suspension_comment_history.id": "ID",
    "controllable_unit_suspension_comment_history.created_by": "Opprettet av",
    "controllable_unit_suspension_comment_history.visibility": "Synlighet",
    "controllable_unit_suspension_comment_history.content": "Innhold",
    "controllable_unit_suspension_comment_history.created_at": "Opprettet",
    "controllable_unit_suspension_comment_history.recorded_at": "Registrert",
    "controllable_unit_suspension_comment_history.recorded_by": "Registrert av",
    "controllable_unit_suspension_comment_history.controllable_unit_suspension_id":
      "Suspensjon av kontrollerbar enhet",
    "controllable_unit_suspension_comment_history.controllable_unit_suspension_comment_id":
      "Kommentar-ID",
    "controllable_unit_suspension_comment_history.replaced_at": "Erstattet",
    "controllable_unit_suspension_comment_history.replaced_by": "Erstattet av",
    "controllable_unit_service_provider.id": "ID",
    "controllable_unit_service_provider.controllable_unit_id":
      "Kontrollerbar enhet",
    "controllable_unit_service_provider.service_provider_id":
      "Tjenesteleverandør",
    "controllable_unit_service_provider.end_user_id": "Sluttbruker",
    "controllable_unit_service_provider.contract_reference":
      "Kontraktsreferanse",
    "controllable_unit_service_provider.valid_from": "Gyldig fra",
    "controllable_unit_service_provider.valid_to": "Gyldig til",
    "controllable_unit_service_provider.recorded_at": "Registrert",
    "controllable_unit_service_provider.recorded_by": "Registrert av",
    "controllable_unit_service_provider_history.id": "ID",
    "controllable_unit_service_provider_history.controllable_unit_id":
      "Kontrollerbar enhet",
    "controllable_unit_service_provider_history.service_provider_id":
      "Tjenesteleverandør",
    "controllable_unit_service_provider_history.end_user_id": "Sluttbruker",
    "controllable_unit_service_provider_history.contract_reference":
      "Kontraktsreferanse",
    "controllable_unit_service_provider_history.valid_from": "Gyldig fra",
    "controllable_unit_service_provider_history.valid_to": "Gyldig til",
    "controllable_unit_service_provider_history.recorded_at": "Registrert",
    "controllable_unit_service_provider_history.recorded_by": "Registrert av",
    "controllable_unit_service_provider_history.controllable_unit_service_provider_id":
      "Kontrollerbar enhet tjenesteleverandør",
    "controllable_unit_service_provider_history.replaced_at": "Erstattet",
    "controllable_unit_service_provider_history.replaced_by": "Erstattet av",
    "controllable_unit_summary.id": "ID",
    "controllable_unit_summary.controllable_unit_id": "ID",
    "controllable_unit_summary.technical_resource":
      "Aggregat om tekniske ressurser",
    "service_providing_group_power_per_substation.id": "ID",
    "service_providing_group_power_per_substation.service_providing_group_id":
      "Fleksibilitetsgruppe-ID",
    "service_providing_group_power_per_substation.substations":
      "Aggregat per transformatorstasjon",
    "service_providing_group_grid_prequalification_substation_power.service_providing_group_grid_prequalification_id":
      "Nettprekvalifisering-ID for fleksibilitetsgruppe",
    "service_providing_group_grid_prequalification_substation_power.substation_name":
      "Navn på transformatorstasjon",
    "service_providing_group_grid_prequalification_substation_power.controllable_unit_count":
      "Antall styrbare enheter",
    "service_providing_group_grid_prequalification_substation_power.maximum_active_power":
      "Maksimal aktiv effekt",
    "service_providing_group_grid_prequalification_substation_power.total_approved_maximum_active_power":
      "Total godkjent maksimal aktiv effekt",
    "service_providing_group_summary.id": "ID",
    "service_providing_group_summary.service_providing_group_id":
      "Fleksibilitetsgruppe-ID",
    "service_providing_group_summary.controllable_unit":
      "Aggregat om kontrollerbare enheter",
    "service_providing_group_summary.technical_resource":
      "Aggregat om tekniske ressurser",
    "service_providing_group.id": "ID",
    "service_providing_group.name": "Navn",
    "service_providing_group.service_provider_id": "Tjenesteleverandør",
    "service_providing_group.bidding_zone": "Budområde",
    "service_providing_group.status": "Status",
    "service_providing_group.additional_information": "Tilleggsinformasjon",
    "service_providing_group.created_at": "Opprettet",
    "service_providing_group.business_id": "Forretnings-ID",
    "service_providing_group.business_id_type": "Forretnings-ID-type",
    "service_providing_group.recorded_at": "Registrert",
    "service_providing_group.recorded_by": "Registrert av",
    "service_providing_group_history.id": "ID",
    "service_providing_group_history.name": "Navn",
    "service_providing_group_history.service_provider_id": "Tjenesteleverandør",
    "service_providing_group_history.bidding_zone": "Budområde",
    "service_providing_group_history.status": "Status",
    "service_providing_group_history.additional_information":
      "Tilleggsinformasjon",
    "service_providing_group_history.created_at": "Opprettet",
    "service_providing_group_history.business_id": "Forretnings-ID",
    "service_providing_group_history.business_id_type": "Forretnings-ID-type",
    "service_providing_group_history.recorded_at": "Registrert",
    "service_providing_group_history.recorded_by": "Registrert av",
    "service_providing_group_history.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_history.replaced_at": "Erstattet",
    "service_providing_group_history.replaced_by": "Erstattet av",
    "service_providing_group_membership.id": "ID",
    "service_providing_group_membership.controllable_unit_id":
      "Kontrollerbar enhet",
    "service_providing_group_membership.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_membership.valid_from": "Gyldig fra",
    "service_providing_group_membership.valid_to": "Gyldig til",
    "service_providing_group_membership.recorded_at": "Registrert",
    "service_providing_group_membership.recorded_by": "Registrert av",
    "service_providing_group_membership_history.id": "ID",
    "service_providing_group_membership_history.controllable_unit_id":
      "Kontrollerbar enhet",
    "service_providing_group_membership_history.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_membership_history.valid_from": "Gyldig fra",
    "service_providing_group_membership_history.valid_to": "Gyldig til",
    "service_providing_group_membership_history.recorded_at": "Registrert",
    "service_providing_group_membership_history.recorded_by": "Registrert av",
    "service_providing_group_membership_history.service_providing_group_membership_id":
      "Medlemskap i fleksibilitetsgruppe",
    "service_providing_group_membership_history.replaced_at": "Erstattet",
    "service_providing_group_membership_history.replaced_by": "Erstattet av",
    "service_providing_group_grid_prequalification.id": "ID",
    "service_providing_group_grid_prequalification.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_grid_prequalification.impacted_system_operator_id":
      "Berørt systemoperatør",
    "service_providing_group_grid_prequalification.status": "Status",
    "service_providing_group_grid_prequalification.prequalified_at":
      "Prekvalifisert",
    "service_providing_group_grid_prequalification.recorded_at": "Registrert",
    "service_providing_group_grid_prequalification.recorded_by":
      "Registrert av",
    "service_providing_group_grid_prequalification_history.id": "ID",
    "service_providing_group_grid_prequalification_history.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_grid_prequalification_history.impacted_system_operator_id":
      "Berørt systemoperatør",
    "service_providing_group_grid_prequalification_history.status": "Status",
    "service_providing_group_grid_prequalification_history.prequalified_at":
      "Prekvalifisert",
    "service_providing_group_grid_prequalification_history.recorded_at":
      "Registrert",
    "service_providing_group_grid_prequalification_history.recorded_by":
      "Registrert av",
    "service_providing_group_grid_prequalification_history.service_providing_group_grid_prequalification_id":
      "Nettprekvalifisering for fleksibilitetsgruppe",
    "service_providing_group_grid_prequalification_history.replaced_at":
      "Erstattet",
    "service_providing_group_grid_prequalification_history.replaced_by":
      "Erstattet av",
    "service_providing_group_grid_prequalification_comment.id": "ID",
    "service_providing_group_grid_prequalification_comment.created_by":
      "Opprettet av",
    "service_providing_group_grid_prequalification_comment.visibility":
      "Synlighet",
    "service_providing_group_grid_prequalification_comment.content": "Innhold",
    "service_providing_group_grid_prequalification_comment.created_at":
      "Opprettet",
    "service_providing_group_grid_prequalification_comment.recorded_at":
      "Registrert",
    "service_providing_group_grid_prequalification_comment.recorded_by":
      "Registrert av",
    "service_providing_group_grid_prequalification_comment.service_providing_group_grid_prequalification_id":
      "Nettprekvalifisering for fleksibilitetsgruppe",
    "service_providing_group_grid_prequalification_comment_history.id": "ID",
    "service_providing_group_grid_prequalification_comment_history.created_by":
      "Opprettet av",
    "service_providing_group_grid_prequalification_comment_history.visibility":
      "Synlighet",
    "service_providing_group_grid_prequalification_comment_history.content":
      "Innhold",
    "service_providing_group_grid_prequalification_comment_history.created_at":
      "Opprettet",
    "service_providing_group_grid_prequalification_comment_history.recorded_at":
      "Registrert",
    "service_providing_group_grid_prequalification_comment_history.recorded_by":
      "Registrert av",
    "service_providing_group_grid_prequalification_comment_history.service_providing_group_grid_prequalification_id":
      "Nettprekvalifisering for fleksibilitetsgruppe",
    "service_providing_group_grid_prequalification_comment_history.service_providing_group_grid_prequalification_comment_id":
      "Kommentar-ID",
    "service_providing_group_grid_prequalification_comment_history.replaced_at":
      "Erstattet",
    "service_providing_group_grid_prequalification_comment_history.replaced_by":
      "Erstattet av",
    "service_providing_group_grid_suspension.id": "ID",
    "service_providing_group_grid_suspension.impacted_system_operator_id":
      "Berørt systemoperatør",
    "service_providing_group_grid_suspension.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_grid_suspension.reason": "Årsak",
    "service_providing_group_grid_suspension.recorded_at": "Registrert",
    "service_providing_group_grid_suspension.recorded_by": "Registrert av",
    "service_providing_group_grid_suspension_history.id": "ID",
    "service_providing_group_grid_suspension_history.impacted_system_operator_id":
      "Berørt systemoperatør",
    "service_providing_group_grid_suspension_history.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_grid_suspension_history.reason": "Årsak",
    "service_providing_group_grid_suspension_history.recorded_at": "Registrert",
    "service_providing_group_grid_suspension_history.recorded_by":
      "Registrert av",
    "service_providing_group_grid_suspension_history.service_providing_group_grid_suspension_id":
      "Nettsuspensjon for fleksibilitetsgruppe",
    "service_providing_group_grid_suspension_history.replaced_at": "Erstattet",
    "service_providing_group_grid_suspension_history.replaced_by":
      "Erstattet av",
    "service_providing_group_grid_suspension_comment.id": "ID",
    "service_providing_group_grid_suspension_comment.created_by":
      "Opprettet av",
    "service_providing_group_grid_suspension_comment.visibility": "Synlighet",
    "service_providing_group_grid_suspension_comment.content": "Innhold",
    "service_providing_group_grid_suspension_comment.created_at": "Opprettet",
    "service_providing_group_grid_suspension_comment.recorded_at": "Registrert",
    "service_providing_group_grid_suspension_comment.recorded_by":
      "Registrert av",
    "service_providing_group_grid_suspension_comment.service_providing_group_grid_suspension_id":
      "Nettsuspensjon for fleksibilitetsgruppe",
    "service_providing_group_grid_suspension_comment_history.id": "ID",
    "service_providing_group_grid_suspension_comment_history.created_by":
      "Opprettet av",
    "service_providing_group_grid_suspension_comment_history.visibility":
      "Synlighet",
    "service_providing_group_grid_suspension_comment_history.content":
      "Innhold",
    "service_providing_group_grid_suspension_comment_history.created_at":
      "Opprettet",
    "service_providing_group_grid_suspension_comment_history.recorded_at":
      "Registrert",
    "service_providing_group_grid_suspension_comment_history.recorded_by":
      "Registrert av",
    "service_providing_group_grid_suspension_comment_history.service_providing_group_grid_suspension_id":
      "Nettsuspensjon for fleksibilitetsgruppe",
    "service_providing_group_grid_suspension_comment_history.service_providing_group_grid_suspension_comment_id":
      "Kommentar-ID",
    "service_providing_group_grid_suspension_comment_history.replaced_at":
      "Erstattet",
    "service_providing_group_grid_suspension_comment_history.replaced_by":
      "Erstattet av",
    "entity.id": "ID",
    "entity.business_id": "Forretnings-ID",
    "entity.business_id_type": "Forretnings-ID-type",
    "entity.name": "Navn",
    "entity.type": "Type",
    "entity.recorded_at": "Registrert",
    "entity.recorded_by": "Registrert av",
    "entity_client.id": "ID",
    "entity_client.entity_id": "Entitet",
    "entity_client.name": "Navn",
    "entity_client.client_id": "Klient-ID",
    "entity_client.party_id": "Aktør",
    "entity_client.scopes": "Scopes",
    "entity_client.public_key": "Offentlig nøkkel",
    "entity_client.recorded_at": "Registrert",
    "entity_client.recorded_by": "Registrert av",
    "party.id": "ID",
    "party.business_id": "Forretnings-ID",
    "party.business_id_type": "Forretnings-ID-type",
    "party.entity_id": "Entitet",
    "party.name": "Navn",
    "party.role": "Rolle",
    "party.type": "Type",
    "party.status": "Status",
    "party.recorded_at": "Registrert",
    "party.recorded_by": "Registrert av",
    "party_history.id": "ID",
    "party_history.business_id": "Forretnings-ID",
    "party_history.business_id_type": "Forretnings-ID-type",
    "party_history.entity_id": "Entitet",
    "party_history.name": "Navn",
    "party_history.role": "Rolle",
    "party_history.type": "Type",
    "party_history.status": "Status",
    "party_history.recorded_at": "Registrert",
    "party_history.recorded_by": "Registrert av",
    "party_history.party_id": "Aktør",
    "party_history.replaced_at": "Erstattet",
    "party_history.replaced_by": "Erstattet av",
    "party_membership.id": "ID",
    "party_membership.party_id": "Aktør",
    "party_membership.entity_id": "Entitet",
    "party_membership.scopes": "Scopes",
    "party_membership.recorded_at": "Registrert",
    "party_membership.recorded_by": "Registrert av",
    "party_membership_history.id": "ID",
    "party_membership_history.party_id": "Aktør",
    "party_membership_history.entity_id": "Entitet",
    "party_membership_history.scopes": "Scopes",
    "party_membership_history.recorded_at": "Registrert",
    "party_membership_history.recorded_by": "Registrert av",
    "party_membership_history.party_membership_id": "Aktørmedlemskap",
    "party_membership_history.replaced_at": "Erstattet",
    "party_membership_history.replaced_by": "Erstattet av",
    "party_membership_setting.id": "ID",
    "party_membership_setting.party_membership_id": "Aktørmedlemskap",
    "party_membership_setting.email_notifications_enabled": "E-postvarsler",
    "party_membership_setting.recorded_at": "Registrert",
    "party_membership_setting.recorded_by": "Registrert av",
    "identity.id": "ID",
    "identity.entity_id": "Entitet",
    "identity.entity_name": "Entitetsnavn",
    "identity.party_id": "Aktør",
    "identity.party_name": "Aktørnavn",
    "technical_resource.id": "ID",
    "technical_resource.name": "Navn",
    "technical_resource.controllable_unit_id": "Kontrollerbar enhet",
    "technical_resource.technology": "Teknologi",
    "technical_resource.category": "Kategori",
    "technical_resource.maximum_active_power": "Merkeeffekt",
    "technical_resource.device_type": "Enhetstype",
    "technical_resource.make": "Produsent",
    "technical_resource.model": "Modell",
    "technical_resource.business_id": "Forretnings-ID",
    "technical_resource.business_id_type": "Forretnings-ID-type",
    "technical_resource.additional_information": "Tilleggsinformasjon",
    "technical_resource.recorded_at": "Registrert",
    "technical_resource.recorded_by": "Registrert av",
    "technical_resource_history.id": "ID",
    "technical_resource_history.name": "Navn",
    "technical_resource_history.controllable_unit_id": "Kontrollerbar enhet",
    "technical_resource_history.technology": "Teknologi",
    "technical_resource_history.category": "Kategori",
    "technical_resource_history.maximum_active_power": "Merkeeffekt",
    "technical_resource_history.device_type": "Enhetstype",
    "technical_resource_history.make": "Produsent",
    "technical_resource_history.model": "Modell",
    "technical_resource_history.business_id": "Forretnings-ID",
    "technical_resource_history.business_id_type": "Forretnings-ID-type",
    "technical_resource_history.additional_information": "Tilleggsinformasjon",
    "technical_resource_history.recorded_at": "Registrert",
    "technical_resource_history.recorded_by": "Registrert av",
    "technical_resource_history.technical_resource_id": "Teknisk ressurs",
    "technical_resource_history.replaced_at": "Erstattet",
    "technical_resource_history.replaced_by": "Erstattet av",
    "event.id": "ID",
    "event.specversion": "Spesifikasjonsversjon",
    "event.time": "Tidspunkt",
    "event.type": "Type",
    "event.source": "Kilde",
    "event.subject": "Emne",
    "event.data": "Data",
    "notification.id": "ID",
    "notification.acknowledged": "Bekreftet",
    "notification.event_id": "Hendelse-ID",
    "notification.party_id": "Aktør",
    "notification.recorded_at": "Registrert",
    "notification.recorded_by": "Registrert av",
    "accounting_point.id": "ID",
    "accounting_point.business_id": "Forretnings-ID",
    "accounting_point.system_operator_id": "Systemoperatør",
    "accounting_point.location": "Lokasjon",
    "accounting_point.recorded_at": "Registrert",
    "accounting_point.recorded_by": "Registrert av",
    "accounting_point_balance_responsible_party.accounting_point_id":
      "Avregningspunkt",
    "accounting_point_balance_responsible_party.balance_responsible_party_id":
      "Balanseansvarlig",
    "accounting_point_balance_responsible_party.energy_direction":
      "Energiretning",
    "accounting_point_balance_responsible_party.valid_from": "Gyldig fra",
    "accounting_point_balance_responsible_party.valid_to": "Gyldig til",
    "accounting_point_bidding_zone.accounting_point_id": "Avregningspunkt",
    "accounting_point_bidding_zone.bidding_zone": "Budområde",
    "accounting_point_bidding_zone.valid_from": "Gyldig fra",
    "accounting_point_bidding_zone.valid_to": "Gyldig til",
    "accounting_point_end_user.accounting_point_id": "Avregningspunkt",
    "accounting_point_end_user.end_user_id": "Sluttbruker",
    "accounting_point_end_user.valid_from": "Gyldig fra",
    "accounting_point_end_user.valid_to": "Gyldig til",
    "accounting_point_energy_supplier.accounting_point_id": "Avregningspunkt",
    "accounting_point_energy_supplier.energy_supplier_id": "Kraftleverandør",
    "accounting_point_energy_supplier.valid_from": "Gyldig fra",
    "accounting_point_energy_supplier.valid_to": "Gyldig til",
    "metering_grid_area.id": "ID",
    "metering_grid_area.business_id": "Forretnings-ID",
    "metering_grid_area.business_id_type": "Forretnings-ID-type",
    "metering_grid_area.name": "Navn",
    "metering_grid_area.status": "Status",
    "accounting_point_metering_grid_area.accounting_point_id":
      "Avregningspunkt",
    "accounting_point_metering_grid_area.metering_grid_area_id": "Nettområde",
    "accounting_point_metering_grid_area.valid_from": "Gyldig fra",
    "accounting_point_metering_grid_area.valid_to": "Gyldig til",
    "substation_cluster.id": "ID",
    "substation_cluster.name": "Navn",
    "substation_cluster.business_id": "Forretnings-ID",
    "substation_cluster.business_id_type": "Forretnings-ID-type",
    "substation_cluster.averaged_position": "Gjennomsnittlig posisjon",
    "substation_cluster.area": "Område",
    "substation_cluster.status": "Status",
    "substation_cluster.recorded_at": "Registrert",
    "substation_cluster.recorded_by": "Registrert av",
    "substation.id": "ID",
    "substation.name": "Navn",
    "substation.business_id": "Forretnings-ID",
    "substation.business_id_type": "Forretnings-ID-type",
    "substation.kind": "Type",
    "substation.primary_concessionaire": "Primær konsesjonær",
    "substation.substation_cluster_id": "Stasjonsklynge",
    "substation.voltage_levels": "Spenningsnivåer",
    "substation.position": "Posisjon",
    "substation.status": "Status",
    "substation.recorded_at": "Registrert",
    "substation.recorded_by": "Registrert av",
    "line.id": "ID",
    "line.name": "Navn",
    "line.business_id": "Forretnings-ID",
    "line.business_id_type": "Forretnings-ID-type",
    "line.from_substation_cluster_id": "Fra stasjonsklynge",
    "line.to_substation_cluster_id": "Til stasjonsklynge",
    "line.line": "Linje",
    "line.status": "Status",
    "line.recorded_at": "Registrert",
    "line.recorded_by": "Registrert av",
    "area.id": "ID",
    "area.name": "Navn",
    "area.business_id": "Forretnings-ID",
    "area.recorded_at": "Registrert",
    "area.recorded_by": "Registrert av",
    "area_member.id": "ID",
    "area_member.area_id": "Område",
    "area_member.substation_cluster_id": "Stasjonsklynge",
    "area_member.line_id": "Linje",
    "area_member.recorded_at": "Registrert",
    "area_member.recorded_by": "Registrert av",
    "accounting_point_grid_location.id": "ID",
    "accounting_point_grid_location.accounting_point_id": "Avregningspunkt",
    "accounting_point_grid_location.object_type": "Objekttype",
    "accounting_point_grid_location.business_id": "Forretnings-ID",
    "accounting_point_grid_location.name": "Navn",
    "accounting_point_grid_location.nominal_voltage": "Nominell spenning",
    "accounting_point_grid_location.additional_information":
      "Tilleggsinformasjon",
    "accounting_point_grid_location.source": "Kilde",
    "accounting_point_grid_location.quality": "Kvalitet",
    "accounting_point_grid_location.recorded_at": "Registrert",
    "accounting_point_grid_location.recorded_by": "Registrert av",
    "accounting_point_grid_location_history.id": "ID",
    "accounting_point_grid_location_history.accounting_point_id":
      "Avregningspunkt",
    "accounting_point_grid_location_history.object_type": "Objekttype",
    "accounting_point_grid_location_history.business_id": "Forretnings-ID",
    "accounting_point_grid_location_history.name": "Navn",
    "accounting_point_grid_location_history.nominal_voltage":
      "Nominell spenning",
    "accounting_point_grid_location_history.additional_information":
      "Tilleggsinformasjon",
    "accounting_point_grid_location_history.source": "Kilde",
    "accounting_point_grid_location_history.quality": "Kvalitet",
    "accounting_point_grid_location_history.recorded_at": "Registrert",
    "accounting_point_grid_location_history.recorded_by": "Registrert av",
    "accounting_point_grid_location_history.accounting_point_grid_location_id":
      "Nettlokasjon for avregningspunkt",
    "accounting_point_grid_location_history.replaced_at": "Erstattet",
    "accounting_point_grid_location_history.replaced_by": "Erstattet av",
    "product_type.id": "ID",
    "product_type.business_id": "Forretnings-ID",
    "product_type.name": "Navn",
    "product_type.service": "Tjeneste",
    "product_type.products": "Produkter",
    "product_type.product_group": "Produktgruppe",
    "system_operator_product_type.id": "ID",
    "system_operator_product_type.system_operator_id": "Systemoperatør",
    "system_operator_product_type.product_type_id": "Produkttype",
    "system_operator_product_type.status": "Status",
    "system_operator_product_type.recorded_at": "Registrert",
    "system_operator_product_type.recorded_by": "Registrert av",
    "system_operator_product_type_history.id": "ID",
    "system_operator_product_type_history.system_operator_id": "Systemoperatør",
    "system_operator_product_type_history.product_type_id": "Produkttype",
    "system_operator_product_type_history.status": "Status",
    "system_operator_product_type_history.recorded_at": "Registrert",
    "system_operator_product_type_history.recorded_by": "Registrert av",
    "system_operator_product_type_history.system_operator_product_type_id":
      "Systemoperatør produkttype",
    "system_operator_product_type_history.replaced_at": "Erstattet",
    "system_operator_product_type_history.replaced_by": "Erstattet av",
    "service_provider_product_application.id": "ID",
    "service_provider_product_application.service_provider_id":
      "Tjenesteleverandør",
    "service_provider_product_application.system_operator_id":
      "Kjøpende systemoperatør",
    "service_provider_product_application.product_type_ids": "Produkttyper",
    "service_provider_product_application.status": "Status",
    "service_provider_product_application.qualified_at": "Kvalifisert",
    "service_provider_product_application.recorded_at": "Registrert",
    "service_provider_product_application.recorded_by": "Registrert av",
    "service_provider_product_application_history.id": "ID",
    "service_provider_product_application_history.service_provider_id":
      "Tjenesteleverandør",
    "service_provider_product_application_history.system_operator_id":
      "Kjøpende systemoperatør",
    "service_provider_product_application_history.product_type_ids":
      "Produkttyper",
    "service_provider_product_application_history.status": "Status",
    "service_provider_product_application_history.qualified_at": "Kvalifisert",
    "service_provider_product_application_history.recorded_at": "Registrert",
    "service_provider_product_application_history.recorded_by": "Registrert av",
    "service_provider_product_application_history.service_provider_product_application_id":
      "Tjenesteleverandør produktsøknad",
    "service_provider_product_application_history.replaced_at": "Erstattet",
    "service_provider_product_application_history.replaced_by": "Erstattet av",
    "service_provider_product_application_comment.id": "ID",
    "service_provider_product_application_comment.created_by": "Opprettet av",
    "service_provider_product_application_comment.visibility": "Synlighet",
    "service_provider_product_application_comment.content": "Innhold",
    "service_provider_product_application_comment.created_at": "Opprettet",
    "service_provider_product_application_comment.recorded_at": "Registrert",
    "service_provider_product_application_comment.recorded_by": "Registrert av",
    "service_provider_product_application_comment.service_provider_product_application_id":
      "Tjenesteleverandør produktsøknad",
    "service_provider_product_application_comment_history.id": "ID",
    "service_provider_product_application_comment_history.created_by":
      "Opprettet av",
    "service_provider_product_application_comment_history.visibility":
      "Synlighet",
    "service_provider_product_application_comment_history.content": "Innhold",
    "service_provider_product_application_comment_history.created_at":
      "Opprettet",
    "service_provider_product_application_comment_history.recorded_at":
      "Registrert",
    "service_provider_product_application_comment_history.recorded_by":
      "Registrert av",
    "service_provider_product_application_comment_history.service_provider_product_application_id":
      "Tjenesteleverandør produktsøknad",
    "service_provider_product_application_comment_history.service_provider_product_application_comment_id":
      "Kommentar-ID",
    "service_provider_product_application_comment_history.replaced_at":
      "Erstattet",
    "service_provider_product_application_comment_history.replaced_by":
      "Erstattet av",
    "service_provider_product_suspension.id": "ID",
    "service_provider_product_suspension.procuring_system_operator_id":
      "Kjøpende systemoperatør",
    "service_provider_product_suspension.service_provider_id":
      "Tjenesteleverandør",
    "service_provider_product_suspension.product_type_ids": "Produkttyper",
    "service_provider_product_suspension.reason": "Årsak",
    "service_provider_product_suspension.recorded_at": "Registrert",
    "service_provider_product_suspension.recorded_by": "Registrert av",
    "service_provider_product_suspension_history.id": "ID",
    "service_provider_product_suspension_history.procuring_system_operator_id":
      "Kjøpende systemoperatør",
    "service_provider_product_suspension_history.service_provider_id":
      "Tjenesteleverandør",
    "service_provider_product_suspension_history.product_type_ids":
      "Produkttyper",
    "service_provider_product_suspension_history.reason": "Årsak",
    "service_provider_product_suspension_history.recorded_at": "Registrert",
    "service_provider_product_suspension_history.recorded_by": "Registrert av",
    "service_provider_product_suspension_history.service_provider_product_suspension_id":
      "Tjenesteleverandør produktsuspensjon",
    "service_provider_product_suspension_history.replaced_at": "Erstattet",
    "service_provider_product_suspension_history.replaced_by": "Erstattet av",
    "service_provider_product_suspension_comment.id": "ID",
    "service_provider_product_suspension_comment.created_by": "Opprettet av",
    "service_provider_product_suspension_comment.visibility": "Synlighet",
    "service_provider_product_suspension_comment.content": "Innhold",
    "service_provider_product_suspension_comment.created_at": "Opprettet",
    "service_provider_product_suspension_comment.recorded_at": "Registrert",
    "service_provider_product_suspension_comment.recorded_by": "Registrert av",
    "service_provider_product_suspension_comment.service_provider_product_suspension_id":
      "Tjenesteleverandør produktsuspensjon",
    "service_provider_product_suspension_comment_history.id": "ID",
    "service_provider_product_suspension_comment_history.created_by":
      "Opprettet av",
    "service_provider_product_suspension_comment_history.visibility":
      "Synlighet",
    "service_provider_product_suspension_comment_history.content": "Innhold",
    "service_provider_product_suspension_comment_history.created_at":
      "Opprettet",
    "service_provider_product_suspension_comment_history.recorded_at":
      "Registrert",
    "service_provider_product_suspension_comment_history.recorded_by":
      "Registrert av",
    "service_provider_product_suspension_comment_history.service_provider_product_suspension_id":
      "Tjenesteleverandør produktsuspensjon",
    "service_provider_product_suspension_comment_history.service_provider_product_suspension_comment_id":
      "Kommentar-ID",
    "service_provider_product_suspension_comment_history.replaced_at":
      "Erstattet",
    "service_provider_product_suspension_comment_history.replaced_by":
      "Erstattet av",
    "service_providing_group_product_application.id": "ID",
    "service_providing_group_product_application.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_product_application.procuring_system_operator_id":
      "Kjøpende systemoperatør",
    "service_providing_group_product_application.product_type_ids":
      "Produkttyper",
    "service_providing_group_product_application.status": "Status",
    "service_providing_group_product_application.maximum_active_power_up":
      "Maksimal aktiv effekt (opp)",
    "service_providing_group_product_application.maximum_active_power_down":
      "Maksimal aktiv effekt (ned)",
    "service_providing_group_product_application.additional_information":
      "Tilleggsinformasjon",
    "service_providing_group_product_application.prequalified_at":
      "Prekvalifisert",
    "service_providing_group_product_application.verified_at": "Verifisert",
    "service_providing_group_product_application.ramping_capability":
      "Rampingevne",
    "service_providing_group_product_application.ramping_description":
      "Rampingbeskrivelse",
    "service_providing_group_product_application.created_at": "Opprettet",
    "service_providing_group_product_application.complete_at": "Fullført",
    "service_providing_group_product_application.requested_at":
      "Tidspunkt for forespørsel",
    "service_providing_group_product_application.prequalification_expires_at":
      "Prekvalifikasjonen utløper",
    "service_providing_group_product_application.application_details":
      "Søknadsdetaljer",
    "service_providing_group_product_application.assessment_details":
      "Vurderingsdetaljer",
    "service_providing_group_product_application.recorded_at": "Registrert",
    "service_providing_group_product_application.recorded_by": "Registrert av",
    "service_providing_group_product_application_history.id": "ID",
    "service_providing_group_product_application_history.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_product_application_history.procuring_system_operator_id":
      "Kjøpende systemoperatør",
    "service_providing_group_product_application_history.product_type_ids":
      "Produkttyper",
    "service_providing_group_product_application_history.status": "Status",
    "service_providing_group_product_application_history.maximum_active_power_up":
      "Maksimal aktiv effekt (opp)",
    "service_providing_group_product_application_history.maximum_active_power_down":
      "Maksimal aktiv effekt (ned)",
    "service_providing_group_product_application_history.additional_information":
      "Tilleggsinformasjon",
    "service_providing_group_product_application_history.prequalified_at":
      "Prekvalifisert",
    "service_providing_group_product_application_history.verified_at":
      "Verifisert",
    "service_providing_group_product_application_history.ramping_capability":
      "Rampingevne",
    "service_providing_group_product_application_history.ramping_description":
      "Rampingbeskrivelse",
    "service_providing_group_product_application_history.created_at":
      "Opprettet",
    "service_providing_group_product_application_history.complete_at":
      "Fullført",
    "service_providing_group_product_application_history.requested_at":
      "Tidspunkt for forespørsel",
    "service_providing_group_product_application_history.prequalification_expires_at":
      "Prekvalifikasjonen utløper",
    "service_providing_group_product_application_history.application_details":
      "Søknadsdetaljer",
    "service_providing_group_product_application_history.assessment_details":
      "Vurderingsdetaljer",
    "service_providing_group_product_application_history.recorded_at":
      "Registrert",
    "service_providing_group_product_application_history.recorded_by":
      "Registrert av",
    "service_providing_group_product_application_history.service_providing_group_product_application_id":
      "Fleksibilitetsgruppe produktsøknad",
    "service_providing_group_product_application_history.replaced_at":
      "Erstattet",
    "service_providing_group_product_application_history.replaced_by":
      "Erstattet av",
    "service_providing_group_product_application_comment.id": "ID",
    "service_providing_group_product_application_comment.created_by":
      "Opprettet av",
    "service_providing_group_product_application_comment.visibility":
      "Synlighet",
    "service_providing_group_product_application_comment.content": "Innhold",
    "service_providing_group_product_application_comment.created_at":
      "Opprettet",
    "service_providing_group_product_application_comment.recorded_at":
      "Registrert",
    "service_providing_group_product_application_comment.recorded_by":
      "Registrert av",
    "service_providing_group_product_application_comment.service_providing_group_product_application_id":
      "Fleksibilitetsgruppe produktsøknad",
    "service_providing_group_product_application_comment_history.id": "ID",
    "service_providing_group_product_application_comment_history.created_by":
      "Opprettet av",
    "service_providing_group_product_application_comment_history.visibility":
      "Synlighet",
    "service_providing_group_product_application_comment_history.content":
      "Innhold",
    "service_providing_group_product_application_comment_history.created_at":
      "Opprettet",
    "service_providing_group_product_application_comment_history.recorded_at":
      "Registrert",
    "service_providing_group_product_application_comment_history.recorded_by":
      "Registrert av",
    "service_providing_group_product_application_comment_history.service_providing_group_product_application_id":
      "Fleksibilitetsgruppe produktsøknad",
    "service_providing_group_product_application_comment_history.service_providing_group_product_application_comment_id":
      "Kommentar-ID",
    "service_providing_group_product_application_comment_history.replaced_at":
      "Erstattet",
    "service_providing_group_product_application_comment_history.replaced_by":
      "Erstattet av",
    "service_providing_group_product_suspension.id": "ID",
    "service_providing_group_product_suspension.procuring_system_operator_id":
      "Kjøpende systemoperatør",
    "service_providing_group_product_suspension.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_product_suspension.product_type_ids":
      "Produkttyper",
    "service_providing_group_product_suspension.reason": "Årsak",
    "service_providing_group_product_suspension.recorded_at": "Registrert",
    "service_providing_group_product_suspension.recorded_by": "Registrert av",
    "service_providing_group_product_suspension_history.id": "ID",
    "service_providing_group_product_suspension_history.procuring_system_operator_id":
      "Kjøpende systemoperatør",
    "service_providing_group_product_suspension_history.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_product_suspension_history.product_type_ids":
      "Produkttyper",
    "service_providing_group_product_suspension_history.reason": "Årsak",
    "service_providing_group_product_suspension_history.recorded_at":
      "Registrert",
    "service_providing_group_product_suspension_history.recorded_by":
      "Registrert av",
    "service_providing_group_product_suspension_history.service_providing_group_product_suspension_id":
      "Fleksibilitetsgruppe produktsuspensjon",
    "service_providing_group_product_suspension_history.replaced_at":
      "Erstattet",
    "service_providing_group_product_suspension_history.replaced_by":
      "Erstattet av",
    "service_providing_group_product_suspension_comment.id": "ID",
    "service_providing_group_product_suspension_comment.created_by":
      "Opprettet av",
    "service_providing_group_product_suspension_comment.visibility":
      "Synlighet",
    "service_providing_group_product_suspension_comment.content": "Innhold",
    "service_providing_group_product_suspension_comment.created_at":
      "Opprettet",
    "service_providing_group_product_suspension_comment.recorded_at":
      "Registrert",
    "service_providing_group_product_suspension_comment.recorded_by":
      "Registrert av",
    "service_providing_group_product_suspension_comment.service_providing_group_product_suspension_id":
      "Fleksibilitetsgruppe produktsuspensjon",
    "service_providing_group_product_suspension_comment_history.id": "ID",
    "service_providing_group_product_suspension_comment_history.created_by":
      "Opprettet av",
    "service_providing_group_product_suspension_comment_history.visibility":
      "Synlighet",
    "service_providing_group_product_suspension_comment_history.content":
      "Innhold",
    "service_providing_group_product_suspension_comment_history.created_at":
      "Opprettet",
    "service_providing_group_product_suspension_comment_history.recorded_at":
      "Registrert",
    "service_providing_group_product_suspension_comment_history.recorded_by":
      "Registrert av",
    "service_providing_group_product_suspension_comment_history.service_providing_group_product_suspension_id":
      "Fleksibilitetsgruppe produktsuspensjon",
    "service_providing_group_product_suspension_comment_history.service_providing_group_product_suspension_comment_id":
      "Kommentar-ID",
    "service_providing_group_product_suspension_comment_history.replaced_at":
      "Erstattet",
    "service_providing_group_product_suspension_comment_history.replaced_by":
      "Erstattet av",
    "notice.id": "ID",
    "notice.status": "Status",
    "notice.party_id": "Aktør",
    "notice.type": "Type",
    "notice.source": "Kilde",
    "notice.data": "Data",
    "notice.recorded_at": "Registrert",
    "notice.recorded_by": "Registrert av",
  },
  nn: {
    "controllable_unit.id": "ID",
    "controllable_unit.business_id": "Forretnings-ID",
    "controllable_unit.name": "Namn",
    "controllable_unit.start_date": "Startdato",
    "controllable_unit.status": "Status",
    "controllable_unit.regulation_direction": "Reguleringsretning",
    "controllable_unit.maximum_active_power": "Fleksibel effekt",
    "controllable_unit.is_small": "Liten",
    "controllable_unit.accounting_point_id": "Avregningspunkt-ID",
    "controllable_unit.additional_information": "Tilleggsinformasjon",
    "controllable_unit.recorded_at": "Registrert",
    "controllable_unit.recorded_by": "Registrert av",
    "controllable_unit_history.id": "ID",
    "controllable_unit_history.business_id": "Forretnings-ID",
    "controllable_unit_history.name": "Namn",
    "controllable_unit_history.start_date": "Startdato",
    "controllable_unit_history.status": "Status",
    "controllable_unit_history.regulation_direction": "Reguleringsretning",
    "controllable_unit_history.maximum_active_power": "Fleksibel effekt",
    "controllable_unit_history.is_small": "Liten",
    "controllable_unit_history.accounting_point_id": "Avregningspunkt-ID",
    "controllable_unit_history.additional_information": "Tilleggsinformasjon",
    "controllable_unit_history.recorded_at": "Registrert",
    "controllable_unit_history.recorded_by": "Registrert av",
    "controllable_unit_history.controllable_unit_id": "Kontrollerbar eining",
    "controllable_unit_history.replaced_at": "Erstattet",
    "controllable_unit_history.replaced_by": "Erstattet av",
    "controllable_unit_suspension.id": "ID",
    "controllable_unit_suspension.controllable_unit_id": "Kontrollerbar eining",
    "controllable_unit_suspension.impacted_system_operator_id":
      "Påverka systemoperatør",
    "controllable_unit_suspension.reason": "Årsak",
    "controllable_unit_suspension.recorded_at": "Registrert",
    "controllable_unit_suspension.recorded_by": "Registrert av",
    "controllable_unit_suspension_history.id": "ID",
    "controllable_unit_suspension_history.controllable_unit_id":
      "Kontrollerbar eining",
    "controllable_unit_suspension_history.impacted_system_operator_id":
      "Påverka systemoperatør",
    "controllable_unit_suspension_history.reason": "Årsak",
    "controllable_unit_suspension_history.recorded_at": "Registrert",
    "controllable_unit_suspension_history.recorded_by": "Registrert av",
    "controllable_unit_suspension_history.controllable_unit_suspension_id":
      "Suspensjon av kontrollerbar eining",
    "controllable_unit_suspension_history.replaced_at": "Erstattet",
    "controllable_unit_suspension_history.replaced_by": "Erstattet av",
    "controllable_unit_suspension_comment.id": "ID",
    "controllable_unit_suspension_comment.created_by": "Oppretta av",
    "controllable_unit_suspension_comment.visibility": "Synlegheit",
    "controllable_unit_suspension_comment.content": "Innhald",
    "controllable_unit_suspension_comment.created_at": "Oppretta",
    "controllable_unit_suspension_comment.recorded_at": "Registrert",
    "controllable_unit_suspension_comment.recorded_by": "Registrert av",
    "controllable_unit_suspension_comment.controllable_unit_suspension_id":
      "Suspensjon av kontrollerbar eining",
    "controllable_unit_suspension_comment_history.id": "ID",
    "controllable_unit_suspension_comment_history.created_by": "Oppretta av",
    "controllable_unit_suspension_comment_history.visibility": "Synlegheit",
    "controllable_unit_suspension_comment_history.content": "Innhald",
    "controllable_unit_suspension_comment_history.created_at": "Oppretta",
    "controllable_unit_suspension_comment_history.recorded_at": "Registrert",
    "controllable_unit_suspension_comment_history.recorded_by": "Registrert av",
    "controllable_unit_suspension_comment_history.controllable_unit_suspension_id":
      "Suspensjon av kontrollerbar eining",
    "controllable_unit_suspension_comment_history.controllable_unit_suspension_comment_id":
      "Kommentar-ID",
    "controllable_unit_suspension_comment_history.replaced_at": "Erstattet",
    "controllable_unit_suspension_comment_history.replaced_by": "Erstattet av",
    "controllable_unit_service_provider.id": "ID",
    "controllable_unit_service_provider.controllable_unit_id":
      "Kontrollerbar eining",
    "controllable_unit_service_provider.service_provider_id":
      "Tenesteleverandør",
    "controllable_unit_service_provider.end_user_id": "Sluttbrukar",
    "controllable_unit_service_provider.contract_reference":
      "Kontraktsreferanse",
    "controllable_unit_service_provider.valid_from": "Gyldig frå",
    "controllable_unit_service_provider.valid_to": "Gyldig til",
    "controllable_unit_service_provider.recorded_at": "Registrert",
    "controllable_unit_service_provider.recorded_by": "Registrert av",
    "controllable_unit_service_provider_history.id": "ID",
    "controllable_unit_service_provider_history.controllable_unit_id":
      "Kontrollerbar eining",
    "controllable_unit_service_provider_history.service_provider_id":
      "Tenesteleverandør",
    "controllable_unit_service_provider_history.end_user_id": "Sluttbrukar",
    "controllable_unit_service_provider_history.contract_reference":
      "Kontraktsreferanse",
    "controllable_unit_service_provider_history.valid_from": "Gyldig frå",
    "controllable_unit_service_provider_history.valid_to": "Gyldig til",
    "controllable_unit_service_provider_history.recorded_at": "Registrert",
    "controllable_unit_service_provider_history.recorded_by": "Registrert av",
    "controllable_unit_service_provider_history.controllable_unit_service_provider_id":
      "Kontrollerbar eining tenesteleverandør",
    "controllable_unit_service_provider_history.replaced_at": "Erstattet",
    "controllable_unit_service_provider_history.replaced_by": "Erstattet av",
    "controllable_unit_summary.id": "ID",
    "controllable_unit_summary.controllable_unit_id": "ID",
    "controllable_unit_summary.technical_resource":
      "Aggregat om tekniske ressursar",
    "service_providing_group_power_per_substation.id": "ID",
    "service_providing_group_power_per_substation.service_providing_group_id":
      "Fleksibilitetsgruppe-ID",
    "service_providing_group_power_per_substation.substations":
      "Aggregat per transformatorstasjon",
    "service_providing_group_grid_prequalification_substation_power.service_providing_group_grid_prequalification_id":
      "Nettprekvalifisering-ID for fleksibilitetsgruppe",
    "service_providing_group_grid_prequalification_substation_power.substation_name":
      "Navn på transformatorstasjon",
    "service_providing_group_grid_prequalification_substation_power.controllable_unit_count":
      "Antall styrbare enheter",
    "service_providing_group_grid_prequalification_substation_power.maximum_active_power":
      "Maksimal aktiv effekt",
    "service_providing_group_grid_prequalification_substation_power.total_approved_maximum_active_power":
      "Total godkjent maksimal aktiv effekt",
    "service_providing_group_summary.id": "ID",
    "service_providing_group_summary.service_providing_group_id":
      "Fleksibilitetsgruppe-ID",
    "service_providing_group_summary.controllable_unit":
      "Aggregat om kontrollerbere einingar",
    "service_providing_group_summary.technical_resource":
      "Aggregat om tekniske ressursar",
    "service_providing_group.id": "ID",
    "service_providing_group.name": "Namn",
    "service_providing_group.service_provider_id": "Tenesteleverandør",
    "service_providing_group.bidding_zone": "Budområde",
    "service_providing_group.status": "Status",
    "service_providing_group.additional_information": "Tilleggsinformasjon",
    "service_providing_group.created_at": "Oppretta",
    "service_providing_group.business_id": "Forretnings-ID",
    "service_providing_group.business_id_type": "Forretnings-ID-type",
    "service_providing_group.recorded_at": "Registrert",
    "service_providing_group.recorded_by": "Registrert av",
    "service_providing_group_history.id": "ID",
    "service_providing_group_history.name": "Namn",
    "service_providing_group_history.service_provider_id": "Tenesteleverandør",
    "service_providing_group_history.bidding_zone": "Budområde",
    "service_providing_group_history.status": "Status",
    "service_providing_group_history.additional_information":
      "Tilleggsinformasjon",
    "service_providing_group_history.created_at": "Oppretta",
    "service_providing_group_history.business_id": "Forretnings-ID",
    "service_providing_group_history.business_id_type": "Forretnings-ID-type",
    "service_providing_group_history.recorded_at": "Registrert",
    "service_providing_group_history.recorded_by": "Registrert av",
    "service_providing_group_history.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_history.replaced_at": "Erstattet",
    "service_providing_group_history.replaced_by": "Erstattet av",
    "service_providing_group_membership.id": "ID",
    "service_providing_group_membership.controllable_unit_id":
      "Kontrollerbar eining",
    "service_providing_group_membership.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_membership.valid_from": "Gyldig frå",
    "service_providing_group_membership.valid_to": "Gyldig til",
    "service_providing_group_membership.recorded_at": "Registrert",
    "service_providing_group_membership.recorded_by": "Registrert av",
    "service_providing_group_membership_history.id": "ID",
    "service_providing_group_membership_history.controllable_unit_id":
      "Kontrollerbar eining",
    "service_providing_group_membership_history.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_membership_history.valid_from": "Gyldig frå",
    "service_providing_group_membership_history.valid_to": "Gyldig til",
    "service_providing_group_membership_history.recorded_at": "Registrert",
    "service_providing_group_membership_history.recorded_by": "Registrert av",
    "service_providing_group_membership_history.service_providing_group_membership_id":
      "Medlemskap i fleksibilitetsgruppe",
    "service_providing_group_membership_history.replaced_at": "Erstattet",
    "service_providing_group_membership_history.replaced_by": "Erstattet av",
    "service_providing_group_grid_prequalification.id": "ID",
    "service_providing_group_grid_prequalification.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_grid_prequalification.impacted_system_operator_id":
      "Påverka systemoperatør",
    "service_providing_group_grid_prequalification.status": "Status",
    "service_providing_group_grid_prequalification.prequalified_at":
      "Prekvalifisert",
    "service_providing_group_grid_prequalification.recorded_at": "Registrert",
    "service_providing_group_grid_prequalification.recorded_by":
      "Registrert av",
    "service_providing_group_grid_prequalification_history.id": "ID",
    "service_providing_group_grid_prequalification_history.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_grid_prequalification_history.impacted_system_operator_id":
      "Påverka systemoperatør",
    "service_providing_group_grid_prequalification_history.status": "Status",
    "service_providing_group_grid_prequalification_history.prequalified_at":
      "Prekvalifisert",
    "service_providing_group_grid_prequalification_history.recorded_at":
      "Registrert",
    "service_providing_group_grid_prequalification_history.recorded_by":
      "Registrert av",
    "service_providing_group_grid_prequalification_history.service_providing_group_grid_prequalification_id":
      "Nettprekvalifisering for fleksibilitetsgruppe",
    "service_providing_group_grid_prequalification_history.replaced_at":
      "Erstattet",
    "service_providing_group_grid_prequalification_history.replaced_by":
      "Erstattet av",
    "service_providing_group_grid_prequalification_comment.id": "ID",
    "service_providing_group_grid_prequalification_comment.created_by":
      "Oppretta av",
    "service_providing_group_grid_prequalification_comment.visibility":
      "Synlegheit",
    "service_providing_group_grid_prequalification_comment.content": "Innhald",
    "service_providing_group_grid_prequalification_comment.created_at":
      "Oppretta",
    "service_providing_group_grid_prequalification_comment.recorded_at":
      "Registrert",
    "service_providing_group_grid_prequalification_comment.recorded_by":
      "Registrert av",
    "service_providing_group_grid_prequalification_comment.service_providing_group_grid_prequalification_id":
      "Nettprekvalifisering for fleksibilitetsgruppe",
    "service_providing_group_grid_prequalification_comment_history.id": "ID",
    "service_providing_group_grid_prequalification_comment_history.created_by":
      "Oppretta av",
    "service_providing_group_grid_prequalification_comment_history.visibility":
      "Synlegheit",
    "service_providing_group_grid_prequalification_comment_history.content":
      "Innhald",
    "service_providing_group_grid_prequalification_comment_history.created_at":
      "Oppretta",
    "service_providing_group_grid_prequalification_comment_history.recorded_at":
      "Registrert",
    "service_providing_group_grid_prequalification_comment_history.recorded_by":
      "Registrert av",
    "service_providing_group_grid_prequalification_comment_history.service_providing_group_grid_prequalification_id":
      "Nettprekvalifisering for fleksibilitetsgruppe",
    "service_providing_group_grid_prequalification_comment_history.service_providing_group_grid_prequalification_comment_id":
      "Kommentar-ID",
    "service_providing_group_grid_prequalification_comment_history.replaced_at":
      "Erstattet",
    "service_providing_group_grid_prequalification_comment_history.replaced_by":
      "Erstattet av",
    "service_providing_group_grid_suspension.id": "ID",
    "service_providing_group_grid_suspension.impacted_system_operator_id":
      "Påverka systemoperatør",
    "service_providing_group_grid_suspension.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_grid_suspension.reason": "Årsak",
    "service_providing_group_grid_suspension.recorded_at": "Registrert",
    "service_providing_group_grid_suspension.recorded_by": "Registrert av",
    "service_providing_group_grid_suspension_history.id": "ID",
    "service_providing_group_grid_suspension_history.impacted_system_operator_id":
      "Påverka systemoperatør",
    "service_providing_group_grid_suspension_history.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_grid_suspension_history.reason": "Årsak",
    "service_providing_group_grid_suspension_history.recorded_at": "Registrert",
    "service_providing_group_grid_suspension_history.recorded_by":
      "Registrert av",
    "service_providing_group_grid_suspension_history.service_providing_group_grid_suspension_id":
      "Nettsuspensjon for fleksibilitetsgruppe",
    "service_providing_group_grid_suspension_history.replaced_at": "Erstattet",
    "service_providing_group_grid_suspension_history.replaced_by":
      "Erstattet av",
    "service_providing_group_grid_suspension_comment.id": "ID",
    "service_providing_group_grid_suspension_comment.created_by": "Oppretta av",
    "service_providing_group_grid_suspension_comment.visibility": "Synlegheit",
    "service_providing_group_grid_suspension_comment.content": "Innhald",
    "service_providing_group_grid_suspension_comment.created_at": "Oppretta",
    "service_providing_group_grid_suspension_comment.recorded_at": "Registrert",
    "service_providing_group_grid_suspension_comment.recorded_by":
      "Registrert av",
    "service_providing_group_grid_suspension_comment.service_providing_group_grid_suspension_id":
      "Nettsuspensjon for fleksibilitetsgruppe",
    "service_providing_group_grid_suspension_comment_history.id": "ID",
    "service_providing_group_grid_suspension_comment_history.created_by":
      "Oppretta av",
    "service_providing_group_grid_suspension_comment_history.visibility":
      "Synlegheit",
    "service_providing_group_grid_suspension_comment_history.content":
      "Innhald",
    "service_providing_group_grid_suspension_comment_history.created_at":
      "Oppretta",
    "service_providing_group_grid_suspension_comment_history.recorded_at":
      "Registrert",
    "service_providing_group_grid_suspension_comment_history.recorded_by":
      "Registrert av",
    "service_providing_group_grid_suspension_comment_history.service_providing_group_grid_suspension_id":
      "Nettsuspensjon for fleksibilitetsgruppe",
    "service_providing_group_grid_suspension_comment_history.service_providing_group_grid_suspension_comment_id":
      "Kommentar-ID",
    "service_providing_group_grid_suspension_comment_history.replaced_at":
      "Erstattet",
    "service_providing_group_grid_suspension_comment_history.replaced_by":
      "Erstattet av",
    "entity.id": "ID",
    "entity.business_id": "Forretnings-ID",
    "entity.business_id_type": "Forretnings-ID-type",
    "entity.name": "Namn",
    "entity.type": "Type",
    "entity.recorded_at": "Registrert",
    "entity.recorded_by": "Registrert av",
    "entity_client.id": "ID",
    "entity_client.entity_id": "Entitet",
    "entity_client.name": "Namn",
    "entity_client.client_id": "Klient-ID",
    "entity_client.party_id": "Aktør",
    "entity_client.scopes": "Scopes",
    "entity_client.public_key": "Offentleg nøkkel",
    "entity_client.recorded_at": "Registrert",
    "entity_client.recorded_by": "Registrert av",
    "party.id": "ID",
    "party.business_id": "Forretnings-ID",
    "party.business_id_type": "Forretnings-ID-type",
    "party.entity_id": "Entitet",
    "party.name": "Namn",
    "party.role": "Rolle",
    "party.type": "Type",
    "party.status": "Status",
    "party.recorded_at": "Registrert",
    "party.recorded_by": "Registrert av",
    "party_history.id": "ID",
    "party_history.business_id": "Forretnings-ID",
    "party_history.business_id_type": "Forretnings-ID-type",
    "party_history.entity_id": "Entitet",
    "party_history.name": "Namn",
    "party_history.role": "Rolle",
    "party_history.type": "Type",
    "party_history.status": "Status",
    "party_history.recorded_at": "Registrert",
    "party_history.recorded_by": "Registrert av",
    "party_history.party_id": "Aktør",
    "party_history.replaced_at": "Erstattet",
    "party_history.replaced_by": "Erstattet av",
    "party_membership.id": "ID",
    "party_membership.party_id": "Aktør",
    "party_membership.entity_id": "Entitet",
    "party_membership.scopes": "Scopes",
    "party_membership.recorded_at": "Registrert",
    "party_membership.recorded_by": "Registrert av",
    "party_membership_history.id": "ID",
    "party_membership_history.party_id": "Aktør",
    "party_membership_history.entity_id": "Entitet",
    "party_membership_history.scopes": "Scopes",
    "party_membership_history.recorded_at": "Registrert",
    "party_membership_history.recorded_by": "Registrert av",
    "party_membership_history.party_membership_id": "Aktørmedlemskap",
    "party_membership_history.replaced_at": "Erstattet",
    "party_membership_history.replaced_by": "Erstattet av",
    "party_membership_setting.id": "ID",
    "party_membership_setting.party_membership_id": "Aktørmedlemskap",
    "party_membership_setting.email_notifications_enabled": "E-postvarsel",
    "party_membership_setting.recorded_at": "Registrert",
    "party_membership_setting.recorded_by": "Registrert av",
    "identity.id": "ID",
    "identity.entity_id": "Entitet",
    "identity.entity_name": "Entitetsnamn",
    "identity.party_id": "Aktør",
    "identity.party_name": "Aktørnamn",
    "technical_resource.id": "ID",
    "technical_resource.name": "Namn",
    "technical_resource.controllable_unit_id": "Kontrollerbar eining",
    "technical_resource.technology": "Teknologi",
    "technical_resource.category": "Kategori",
    "technical_resource.maximum_active_power": "Merkeeffekt",
    "technical_resource.device_type": "Einingstype",
    "technical_resource.make": "Produsent",
    "technical_resource.model": "Modell",
    "technical_resource.business_id": "Forretnings-ID",
    "technical_resource.business_id_type": "Forretnings-ID-type",
    "technical_resource.additional_information": "Tilleggsinformasjon",
    "technical_resource.recorded_at": "Registrert",
    "technical_resource.recorded_by": "Registrert av",
    "technical_resource_history.id": "ID",
    "technical_resource_history.name": "Namn",
    "technical_resource_history.controllable_unit_id": "Kontrollerbar eining",
    "technical_resource_history.technology": "Teknologi",
    "technical_resource_history.category": "Kategori",
    "technical_resource_history.maximum_active_power": "Merkeeffekt",
    "technical_resource_history.device_type": "Einingstype",
    "technical_resource_history.make": "Produsent",
    "technical_resource_history.model": "Modell",
    "technical_resource_history.business_id": "Forretnings-ID",
    "technical_resource_history.business_id_type": "Forretnings-ID-type",
    "technical_resource_history.additional_information": "Tilleggsinformasjon",
    "technical_resource_history.recorded_at": "Registrert",
    "technical_resource_history.recorded_by": "Registrert av",
    "technical_resource_history.technical_resource_id": "Teknisk ressurs",
    "technical_resource_history.replaced_at": "Erstattet",
    "technical_resource_history.replaced_by": "Erstattet av",
    "event.id": "ID",
    "event.specversion": "Spesifikasjonsversjon",
    "event.time": "Tidspunkt",
    "event.type": "Type",
    "event.source": "Kjelde",
    "event.subject": "Emne",
    "event.data": "Data",
    "notification.id": "ID",
    "notification.acknowledged": "Bekrefta",
    "notification.event_id": "Hending-ID",
    "notification.party_id": "Aktør",
    "notification.recorded_at": "Registrert",
    "notification.recorded_by": "Registrert av",
    "accounting_point.id": "ID",
    "accounting_point.business_id": "Forretnings-ID",
    "accounting_point.system_operator_id": "Systemoperatør",
    "accounting_point.location": "Lokasjon",
    "accounting_point.recorded_at": "Registrert",
    "accounting_point.recorded_by": "Registrert av",
    "accounting_point_balance_responsible_party.accounting_point_id":
      "Avregningspunkt",
    "accounting_point_balance_responsible_party.balance_responsible_party_id":
      "Balanseansvarleg",
    "accounting_point_balance_responsible_party.energy_direction":
      "Energiretning",
    "accounting_point_balance_responsible_party.valid_from": "Gyldig frå",
    "accounting_point_balance_responsible_party.valid_to": "Gyldig til",
    "accounting_point_bidding_zone.accounting_point_id": "Avregningspunkt",
    "accounting_point_bidding_zone.bidding_zone": "Budområde",
    "accounting_point_bidding_zone.valid_from": "Gyldig frå",
    "accounting_point_bidding_zone.valid_to": "Gyldig til",
    "accounting_point_end_user.accounting_point_id": "Avregningspunkt",
    "accounting_point_end_user.end_user_id": "Sluttbrukar",
    "accounting_point_end_user.valid_from": "Gyldig frå",
    "accounting_point_end_user.valid_to": "Gyldig til",
    "accounting_point_energy_supplier.accounting_point_id": "Avregningspunkt",
    "accounting_point_energy_supplier.energy_supplier_id": "Kraftleverandør",
    "accounting_point_energy_supplier.valid_from": "Gyldig frå",
    "accounting_point_energy_supplier.valid_to": "Gyldig til",
    "metering_grid_area.id": "ID",
    "metering_grid_area.business_id": "Forretnings-ID",
    "metering_grid_area.business_id_type": "Forretnings-ID-type",
    "metering_grid_area.name": "Namn",
    "metering_grid_area.status": "Status",
    "accounting_point_metering_grid_area.accounting_point_id":
      "Avregningspunkt",
    "accounting_point_metering_grid_area.metering_grid_area_id": "Nettområde",
    "accounting_point_metering_grid_area.valid_from": "Gyldig frå",
    "accounting_point_metering_grid_area.valid_to": "Gyldig til",
    "substation_cluster.id": "ID",
    "substation_cluster.name": "Namn",
    "substation_cluster.business_id": "Forretnings-ID",
    "substation_cluster.business_id_type": "Forretnings-ID-type",
    "substation_cluster.averaged_position": "Gjennomsnittleg posisjon",
    "substation_cluster.area": "Område",
    "substation_cluster.status": "Status",
    "substation_cluster.recorded_at": "Registrert",
    "substation_cluster.recorded_by": "Registrert av",
    "substation.id": "ID",
    "substation.name": "Namn",
    "substation.business_id": "Forretnings-ID",
    "substation.business_id_type": "Forretnings-ID-type",
    "substation.kind": "Type",
    "substation.primary_concessionaire": "Primær konsesjonær",
    "substation.substation_cluster_id": "Stasjonsklynge",
    "substation.voltage_levels": "Spenningsnivå",
    "substation.position": "Posisjon",
    "substation.status": "Status",
    "substation.recorded_at": "Registrert",
    "substation.recorded_by": "Registrert av",
    "line.id": "ID",
    "line.name": "Namn",
    "line.business_id": "Forretnings-ID",
    "line.business_id_type": "Forretnings-ID-type",
    "line.from_substation_cluster_id": "Frå stasjonsklynge",
    "line.to_substation_cluster_id": "Til stasjonsklynge",
    "line.line": "Linje",
    "line.status": "Status",
    "line.recorded_at": "Registrert",
    "line.recorded_by": "Registrert av",
    "area.id": "ID",
    "area.name": "Namn",
    "area.business_id": "Forretnings-ID",
    "area.recorded_at": "Registrert",
    "area.recorded_by": "Registrert av",
    "area_member.id": "ID",
    "area_member.area_id": "Område",
    "area_member.substation_cluster_id": "Stasjonsklynge",
    "area_member.line_id": "Linje",
    "area_member.recorded_at": "Registrert",
    "area_member.recorded_by": "Registrert av",
    "accounting_point_grid_location.id": "ID",
    "accounting_point_grid_location.accounting_point_id": "Avregningspunkt",
    "accounting_point_grid_location.object_type": "Objekttype",
    "accounting_point_grid_location.business_id": "Forretnings-ID",
    "accounting_point_grid_location.name": "Namn",
    "accounting_point_grid_location.nominal_voltage": "Nominell spenning",
    "accounting_point_grid_location.additional_information":
      "Tilleggsinformasjon",
    "accounting_point_grid_location.source": "Kjelde",
    "accounting_point_grid_location.quality": "Kvalitet",
    "accounting_point_grid_location.recorded_at": "Registrert",
    "accounting_point_grid_location.recorded_by": "Registrert av",
    "accounting_point_grid_location_history.id": "ID",
    "accounting_point_grid_location_history.accounting_point_id":
      "Avregningspunkt",
    "accounting_point_grid_location_history.object_type": "Objekttype",
    "accounting_point_grid_location_history.business_id": "Forretnings-ID",
    "accounting_point_grid_location_history.name": "Namn",
    "accounting_point_grid_location_history.nominal_voltage":
      "Nominell spenning",
    "accounting_point_grid_location_history.additional_information":
      "Tilleggsinformasjon",
    "accounting_point_grid_location_history.source": "Kjelde",
    "accounting_point_grid_location_history.quality": "Kvalitet",
    "accounting_point_grid_location_history.recorded_at": "Registrert",
    "accounting_point_grid_location_history.recorded_by": "Registrert av",
    "accounting_point_grid_location_history.accounting_point_grid_location_id":
      "Nettlokasjon for avrekningspunkt",
    "accounting_point_grid_location_history.replaced_at": "Erstattet",
    "accounting_point_grid_location_history.replaced_by": "Erstattet av",
    "product_type.id": "ID",
    "product_type.business_id": "Forretnings-ID",
    "product_type.name": "Namn",
    "product_type.service": "Teneste",
    "product_type.products": "Produkt",
    "product_type.product_group": "Produktgruppe",
    "system_operator_product_type.id": "ID",
    "system_operator_product_type.system_operator_id": "Systemoperatør",
    "system_operator_product_type.product_type_id": "Produkttype",
    "system_operator_product_type.status": "Status",
    "system_operator_product_type.recorded_at": "Registrert",
    "system_operator_product_type.recorded_by": "Registrert av",
    "system_operator_product_type_history.id": "ID",
    "system_operator_product_type_history.system_operator_id": "Systemoperatør",
    "system_operator_product_type_history.product_type_id": "Produkttype",
    "system_operator_product_type_history.status": "Status",
    "system_operator_product_type_history.recorded_at": "Registrert",
    "system_operator_product_type_history.recorded_by": "Registrert av",
    "system_operator_product_type_history.system_operator_product_type_id":
      "Systemoperatør produkttype",
    "system_operator_product_type_history.replaced_at": "Erstattet",
    "system_operator_product_type_history.replaced_by": "Erstattet av",
    "service_provider_product_application.id": "ID",
    "service_provider_product_application.service_provider_id":
      "Tenesteleverandør",
    "service_provider_product_application.system_operator_id":
      "Kjøpande systemoperatør",
    "service_provider_product_application.product_type_ids": "Produkttypar",
    "service_provider_product_application.status": "Status",
    "service_provider_product_application.qualified_at": "Kvalifisert",
    "service_provider_product_application.recorded_at": "Registrert",
    "service_provider_product_application.recorded_by": "Registrert av",
    "service_provider_product_application_history.id": "ID",
    "service_provider_product_application_history.service_provider_id":
      "Tenesteleverandør",
    "service_provider_product_application_history.system_operator_id":
      "Kjøpande systemoperatør",
    "service_provider_product_application_history.product_type_ids":
      "Produkttypar",
    "service_provider_product_application_history.status": "Status",
    "service_provider_product_application_history.qualified_at": "Kvalifisert",
    "service_provider_product_application_history.recorded_at": "Registrert",
    "service_provider_product_application_history.recorded_by": "Registrert av",
    "service_provider_product_application_history.service_provider_product_application_id":
      "Tenesteleverandør produktsøknad",
    "service_provider_product_application_history.replaced_at": "Erstattet",
    "service_provider_product_application_history.replaced_by": "Erstattet av",
    "service_provider_product_application_comment.id": "ID",
    "service_provider_product_application_comment.created_by": "Oppretta av",
    "service_provider_product_application_comment.visibility": "Synlegheit",
    "service_provider_product_application_comment.content": "Innhald",
    "service_provider_product_application_comment.created_at": "Oppretta",
    "service_provider_product_application_comment.recorded_at": "Registrert",
    "service_provider_product_application_comment.recorded_by": "Registrert av",
    "service_provider_product_application_comment.service_provider_product_application_id":
      "Tenesteleverandør produktsøknad",
    "service_provider_product_application_comment_history.id": "ID",
    "service_provider_product_application_comment_history.created_by":
      "Oppretta av",
    "service_provider_product_application_comment_history.visibility":
      "Synlegheit",
    "service_provider_product_application_comment_history.content": "Innhald",
    "service_provider_product_application_comment_history.created_at":
      "Oppretta",
    "service_provider_product_application_comment_history.recorded_at":
      "Registrert",
    "service_provider_product_application_comment_history.recorded_by":
      "Registrert av",
    "service_provider_product_application_comment_history.service_provider_product_application_id":
      "Tenesteleverandør produktsøknad",
    "service_provider_product_application_comment_history.service_provider_product_application_comment_id":
      "Kommentar-ID",
    "service_provider_product_application_comment_history.replaced_at":
      "Erstattet",
    "service_provider_product_application_comment_history.replaced_by":
      "Erstattet av",
    "service_provider_product_suspension.id": "ID",
    "service_provider_product_suspension.procuring_system_operator_id":
      "Kjøpande systemoperatør",
    "service_provider_product_suspension.service_provider_id":
      "Tenesteleverandør",
    "service_provider_product_suspension.product_type_ids": "Produkttypar",
    "service_provider_product_suspension.reason": "Årsak",
    "service_provider_product_suspension.recorded_at": "Registrert",
    "service_provider_product_suspension.recorded_by": "Registrert av",
    "service_provider_product_suspension_history.id": "ID",
    "service_provider_product_suspension_history.procuring_system_operator_id":
      "Kjøpande systemoperatør",
    "service_provider_product_suspension_history.service_provider_id":
      "Tenesteleverandør",
    "service_provider_product_suspension_history.product_type_ids":
      "Produkttypar",
    "service_provider_product_suspension_history.reason": "Årsak",
    "service_provider_product_suspension_history.recorded_at": "Registrert",
    "service_provider_product_suspension_history.recorded_by": "Registrert av",
    "service_provider_product_suspension_history.service_provider_product_suspension_id":
      "Tenesteleverandør produktsuspensjon",
    "service_provider_product_suspension_history.replaced_at": "Erstattet",
    "service_provider_product_suspension_history.replaced_by": "Erstattet av",
    "service_provider_product_suspension_comment.id": "ID",
    "service_provider_product_suspension_comment.created_by": "Oppretta av",
    "service_provider_product_suspension_comment.visibility": "Synlegheit",
    "service_provider_product_suspension_comment.content": "Innhald",
    "service_provider_product_suspension_comment.created_at": "Oppretta",
    "service_provider_product_suspension_comment.recorded_at": "Registrert",
    "service_provider_product_suspension_comment.recorded_by": "Registrert av",
    "service_provider_product_suspension_comment.service_provider_product_suspension_id":
      "Tenesteleverandør produktsuspensjon",
    "service_provider_product_suspension_comment_history.id": "ID",
    "service_provider_product_suspension_comment_history.created_by":
      "Oppretta av",
    "service_provider_product_suspension_comment_history.visibility":
      "Synlegheit",
    "service_provider_product_suspension_comment_history.content": "Innhald",
    "service_provider_product_suspension_comment_history.created_at":
      "Oppretta",
    "service_provider_product_suspension_comment_history.recorded_at":
      "Registrert",
    "service_provider_product_suspension_comment_history.recorded_by":
      "Registrert av",
    "service_provider_product_suspension_comment_history.service_provider_product_suspension_id":
      "Tenesteleverandør produktsuspensjon",
    "service_provider_product_suspension_comment_history.service_provider_product_suspension_comment_id":
      "Kommentar-ID",
    "service_provider_product_suspension_comment_history.replaced_at":
      "Erstattet",
    "service_provider_product_suspension_comment_history.replaced_by":
      "Erstattet av",
    "service_providing_group_product_application.id": "ID",
    "service_providing_group_product_application.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_product_application.procuring_system_operator_id":
      "Kjøpande systemoperatør",
    "service_providing_group_product_application.product_type_ids":
      "Produkttypar",
    "service_providing_group_product_application.status": "Status",
    "service_providing_group_product_application.maximum_active_power_up":
      "Maksimal aktiv effekt (opp)",
    "service_providing_group_product_application.maximum_active_power_down":
      "Maksimal aktiv effekt (ned)",
    "service_providing_group_product_application.additional_information":
      "Tilleggsinformasjon",
    "service_providing_group_product_application.prequalified_at":
      "Prekvalifisert",
    "service_providing_group_product_application.verified_at": "Verifisert",
    "service_providing_group_product_application.ramping_capability":
      "Rampingevne",
    "service_providing_group_product_application.ramping_description":
      "Rampingbeskriving",
    "service_providing_group_product_application.created_at": "Oppretta",
    "service_providing_group_product_application.complete_at": "Fullført",
    "service_providing_group_product_application.requested_at":
      "Tidpunkt for forespørsel",
    "service_providing_group_product_application.prequalification_expires_at":
      "Prekvalifikasjonen utløper",
    "service_providing_group_product_application.application_details":
      "Søknadsdetaljar",
    "service_providing_group_product_application.assessment_details":
      "Vurderingsdetaljar",
    "service_providing_group_product_application.recorded_at": "Registrert",
    "service_providing_group_product_application.recorded_by": "Registrert av",
    "service_providing_group_product_application_history.id": "ID",
    "service_providing_group_product_application_history.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_product_application_history.procuring_system_operator_id":
      "Kjøpande systemoperatør",
    "service_providing_group_product_application_history.product_type_ids":
      "Produkttypar",
    "service_providing_group_product_application_history.status": "Status",
    "service_providing_group_product_application_history.maximum_active_power_up":
      "Maksimal aktiv effekt (opp)",
    "service_providing_group_product_application_history.maximum_active_power_down":
      "Maksimal aktiv effekt (ned)",
    "service_providing_group_product_application_history.additional_information":
      "Tilleggsinformasjon",
    "service_providing_group_product_application_history.prequalified_at":
      "Prekvalifisert",
    "service_providing_group_product_application_history.verified_at":
      "Verifisert",
    "service_providing_group_product_application_history.ramping_capability":
      "Rampingevne",
    "service_providing_group_product_application_history.ramping_description":
      "Rampingbeskriving",
    "service_providing_group_product_application_history.created_at":
      "Oppretta",
    "service_providing_group_product_application_history.complete_at":
      "Fullført",
    "service_providing_group_product_application_history.requested_at":
      "Tidpunkt for forespørsel",
    "service_providing_group_product_application_history.prequalification_expires_at":
      "Prekvalifikasjonen utløper",
    "service_providing_group_product_application_history.application_details":
      "Søknadsdetaljar",
    "service_providing_group_product_application_history.assessment_details":
      "Vurderingsdetaljar",
    "service_providing_group_product_application_history.recorded_at":
      "Registrert",
    "service_providing_group_product_application_history.recorded_by":
      "Registrert av",
    "service_providing_group_product_application_history.service_providing_group_product_application_id":
      "Fleksibilitetsgruppe produktsøknad",
    "service_providing_group_product_application_history.replaced_at":
      "Erstattet",
    "service_providing_group_product_application_history.replaced_by":
      "Erstattet av",
    "service_providing_group_product_application_comment.id": "ID",
    "service_providing_group_product_application_comment.created_by":
      "Oppretta av",
    "service_providing_group_product_application_comment.visibility":
      "Synlegheit",
    "service_providing_group_product_application_comment.content": "Innhald",
    "service_providing_group_product_application_comment.created_at":
      "Oppretta",
    "service_providing_group_product_application_comment.recorded_at":
      "Registrert",
    "service_providing_group_product_application_comment.recorded_by":
      "Registrert av",
    "service_providing_group_product_application_comment.service_providing_group_product_application_id":
      "Fleksibilitetsgruppe produktsøknad",
    "service_providing_group_product_application_comment_history.id": "ID",
    "service_providing_group_product_application_comment_history.created_by":
      "Oppretta av",
    "service_providing_group_product_application_comment_history.visibility":
      "Synlegheit",
    "service_providing_group_product_application_comment_history.content":
      "Innhald",
    "service_providing_group_product_application_comment_history.created_at":
      "Oppretta",
    "service_providing_group_product_application_comment_history.recorded_at":
      "Registrert",
    "service_providing_group_product_application_comment_history.recorded_by":
      "Registrert av",
    "service_providing_group_product_application_comment_history.service_providing_group_product_application_id":
      "Fleksibilitetsgruppe produktsøknad",
    "service_providing_group_product_application_comment_history.service_providing_group_product_application_comment_id":
      "Kommentar-ID",
    "service_providing_group_product_application_comment_history.replaced_at":
      "Erstattet",
    "service_providing_group_product_application_comment_history.replaced_by":
      "Erstattet av",
    "service_providing_group_product_suspension.id": "ID",
    "service_providing_group_product_suspension.procuring_system_operator_id":
      "Kjøpande systemoperatør",
    "service_providing_group_product_suspension.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_product_suspension.product_type_ids":
      "Produkttypar",
    "service_providing_group_product_suspension.reason": "Årsak",
    "service_providing_group_product_suspension.recorded_at": "Registrert",
    "service_providing_group_product_suspension.recorded_by": "Registrert av",
    "service_providing_group_product_suspension_history.id": "ID",
    "service_providing_group_product_suspension_history.procuring_system_operator_id":
      "Kjøpande systemoperatør",
    "service_providing_group_product_suspension_history.service_providing_group_id":
      "Fleksibilitetsgruppe",
    "service_providing_group_product_suspension_history.product_type_ids":
      "Produkttypar",
    "service_providing_group_product_suspension_history.reason": "Årsak",
    "service_providing_group_product_suspension_history.recorded_at":
      "Registrert",
    "service_providing_group_product_suspension_history.recorded_by":
      "Registrert av",
    "service_providing_group_product_suspension_history.service_providing_group_product_suspension_id":
      "Fleksibilitetsgruppe produktsuspensjon",
    "service_providing_group_product_suspension_history.replaced_at":
      "Erstattet",
    "service_providing_group_product_suspension_history.replaced_by":
      "Erstattet av",
    "service_providing_group_product_suspension_comment.id": "ID",
    "service_providing_group_product_suspension_comment.created_by":
      "Oppretta av",
    "service_providing_group_product_suspension_comment.visibility":
      "Synlegheit",
    "service_providing_group_product_suspension_comment.content": "Innhald",
    "service_providing_group_product_suspension_comment.created_at": "Oppretta",
    "service_providing_group_product_suspension_comment.recorded_at":
      "Registrert",
    "service_providing_group_product_suspension_comment.recorded_by":
      "Registrert av",
    "service_providing_group_product_suspension_comment.service_providing_group_product_suspension_id":
      "Fleksibilitetsgruppe produktsuspensjon",
    "service_providing_group_product_suspension_comment_history.id": "ID",
    "service_providing_group_product_suspension_comment_history.created_by":
      "Oppretta av",
    "service_providing_group_product_suspension_comment_history.visibility":
      "Synlegheit",
    "service_providing_group_product_suspension_comment_history.content":
      "Innhald",
    "service_providing_group_product_suspension_comment_history.created_at":
      "Oppretta",
    "service_providing_group_product_suspension_comment_history.recorded_at":
      "Registrert",
    "service_providing_group_product_suspension_comment_history.recorded_by":
      "Registrert av",
    "service_providing_group_product_suspension_comment_history.service_providing_group_product_suspension_id":
      "Fleksibilitetsgruppe produktsuspensjon",
    "service_providing_group_product_suspension_comment_history.service_providing_group_product_suspension_comment_id":
      "Kommentar-ID",
    "service_providing_group_product_suspension_comment_history.replaced_at":
      "Erstattet",
    "service_providing_group_product_suspension_comment_history.replaced_by":
      "Erstattet av",
    "notice.id": "ID",
    "notice.status": "Status",
    "notice.party_id": "Aktør",
    "notice.type": "Type",
    "notice.source": "Kjelde",
    "notice.data": "Data",
    "notice.recorded_at": "Registrert",
    "notice.recorded_by": "Registrert av",
  },
};
