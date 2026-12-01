import { Datagrid, List } from "../../components/EDS-ra/list";
import {
  DateField,
  EnumField,
  IdentityField,
  ReferenceField,
  TextField,
} from "../../components/EDS-ra/fields";
import { TextInput } from "../../components/EDS-ra/inputs";
import {
  zServiceProvidingGroupGridSuspension,
  zServiceProvidingGroupGridSuspensionHistory,
} from "../../generated-client/zod.gen";
import { useHistoryFilter } from "../../hooks/useHistoryFilter";
import { getFields } from "../../zod";

export const ServiceProvidingGroupGridSuspensionHistoryList = () => {
  const filter = useHistoryFilter([
    "service_providing_group_id",
    "service_providing_group_grid_suspension_id",
  ]);
  const fields = getFields(zServiceProvidingGroupGridSuspension.shape);
  const historyFields = getFields(
    zServiceProvidingGroupGridSuspensionHistory.shape,
  );

  return (
    <List
      resource="service_providing_group_grid_suspension_history"
      filter={filter}
      disableSyncWithLocation
      perPage={25}
      sort={{ field: "recorded_at", order: "DESC" }}
      empty={false}
      filters={[
        <TextInput
          key="service_providing_group_grid_suspension_id"
          type="number"
          {...historyFields.service_providing_group_grid_suspension_id}
        />,
      ]}
    >
      <Datagrid rowClick={false}>
        <TextField {...fields.id} />
        <TextField
          {...historyFields.service_providing_group_grid_suspension_id}
        />
        <ReferenceField
          {...fields.service_providing_group_id}
          reference="service_providing_group"
        >
          <TextField source="name" />
        </ReferenceField>
        <ReferenceField
          {...fields.impacted_system_operator_id}
          reference="party"
        >
          <TextField source="name" />
        </ReferenceField>
        <EnumField
          {...fields.reason}
          enumKey="service_providing_group_grid_suspension.reason"
        />
        <DateField {...fields.recorded_at} showTime />
        <IdentityField {...fields.recorded_by} />
        <DateField {...historyFields.replaced_at} showTime />
        <IdentityField {...historyFields.replaced_by} />
      </Datagrid>
    </List>
  );
};
