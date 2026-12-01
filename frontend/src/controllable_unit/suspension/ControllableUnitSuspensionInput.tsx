import { Form, useGetIdentity, useRecordContext } from "ra-core";
import {
  AutocompleteReferenceInput,
  EnumInput,
  FormToolbar,
  PartyReferenceInput,
} from "../../components/EDS-ra/inputs";
import { useCreatePageDefaults } from "../../hooks/useCreatePageDefaults";
import {
  zControllableUnitSuspension,
  zControllableUnitSuspensionCreateRequest,
} from "../../generated-client/zod.gen";
import { getFields, unTypedZodResolver } from "../../zod";
import { FormContainer, Heading } from "../../components/ui";

const fields = getFields(zControllableUnitSuspensionCreateRequest.shape);

export const ControllableUnitSuspensionInput = () => {
  const createDefaults = useCreatePageDefaults();
  const overrideRecord =
    zControllableUnitSuspension.partial().safeParse(createDefaults).data ?? {};
  const actualRecord = useRecordContext();
  const { data: identity } = useGetIdentity();
  const isSystemOperator = identity?.role == "flex_system_operator";

  const record = {
    ...actualRecord,
    ...overrideRecord,
  };

  return (
    <Form
      record={record}
      resolver={unTypedZodResolver(zControllableUnitSuspensionCreateRequest)}
      sanitizeEmptyValues
    >
      <FormContainer>
        <Heading level={3} size="medium">
          Basic information
        </Heading>
        <div className="flex flex-col gap-3">
          <AutocompleteReferenceInput
            {...fields.controllable_unit_id}
            reference="controllable_unit"
            readOnly={!!record?.controllable_unit_id}
          />
          {!isSystemOperator && (
            <PartyReferenceInput
              {...fields.impacted_system_operator_id}
              filter={{ type: "system_operator" }}
            />
          )}
        </div>
        <Heading level={3} size="medium">
          Controllable unit suspension process
        </Heading>
        <div className="flex flex-col gap-3">
          <EnumInput
            {...fields.reason}
            enumKey="controllable_unit_suspension.reason"
            required
          />
        </div>
        <FormToolbar />
      </FormContainer>
    </Form>
  );
};
