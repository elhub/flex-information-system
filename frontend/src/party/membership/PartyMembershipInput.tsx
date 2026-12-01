import { Form, useRecordContext } from "ra-core";
import { useMemo } from "react";
import { useCreatePageDefaults } from "../../hooks/useCreatePageDefaults";
import { zPartyMembershipCreateRequest } from "../../generated-client/zod.gen";
import { getFields, unTypedZodResolver } from "../../zod";
import { FormContainer, Heading } from "../../components/ui";
import {
  TextInput,
  AutocompleteReferenceInput,
  PartyReferenceInput,
  FormToolbar,
  ScopesInput,
} from "../../components/EDS-ra/inputs";

const filterRecord = ({ party_id, entity_id, scopes }: any) => ({
  party_id,
  entity_id,
  scopes,
});

const fields = getFields(zPartyMembershipCreateRequest.shape);

export const PartyMembershipInput = () => {
  const overrideRecord = useCreatePageDefaults();
  const actualRecord = useRecordContext();

  const record = useMemo(
    () => filterRecord({ ...actualRecord, ...overrideRecord }),
    [actualRecord, overrideRecord],
  );

  return (
    <Form
      record={record}
      resolver={unTypedZodResolver(zPartyMembershipCreateRequest)}
      sanitizeEmptyValues
    >
      <FormContainer>
        <Heading level={3} size="medium">
          Basic information
        </Heading>
        <div className="flex flex-col gap-3">
          <PartyReferenceInput {...fields.party_id} readOnly />
          {overrideRecord?.showTechnicalEntityID ? (
            <TextInput {...fields.entity_id} type="number" readOnly />
          ) : (
            <AutocompleteReferenceInput
              {...fields.entity_id}
              reference="entity"
            />
          )}
          <ScopesInput source="scopes" />
        </div>
        <FormToolbar />
      </FormContainer>
    </Form>
  );
};
