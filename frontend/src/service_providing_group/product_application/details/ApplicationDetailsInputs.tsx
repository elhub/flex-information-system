import { ReactElement, useEffect, useMemo } from "react";
import { useGetIdentity, usePermissions, useTranslate } from "ra-core";
import { useFormContext, useWatch } from "react-hook-form";
import {
  Combobox,
  FormItem,
  FormItemLabel,
  Heading,
  VerticalSpace,
} from "../../../components/ui";
import {
  DateInput,
  EnumInput,
  RadioInput,
  TextAreaInput,
  TextInput,
  UnitInput,
} from "../../../components/EDS-ra/inputs";
import { Permissions } from "../../../auth/permissions";
import { useCreateOrUpdate } from "../../../auth";
import {
  useGetProductTypesBySystemOperator,
  useProductTypes,
} from "../../../product_type/components";
import { usePartyMemberships } from "../../../party/membership/usePartyMemberships";
import {
  DetailsLayout,
  FCR_GROUP,
  FCR_NORMAL,
  MFRR,
  MFRR_GROUP,
  applicationDetailsLayout,
  sameDetails,
  selectedProductTypes,
  shapeApplicationDetails,
} from "./productApplicationDetails";

const DETAILS = "application_details";
const PERMISSION_SOURCE = DETAILS;

const POWER_UNITS = [
  { label: "kW", scale: 1 },
  { label: "MW", scale: 1000 },
];

// The selected product types, or the only one that can be selected, so that the form does not wait for a
// selection that has no alternative.
const useEffectiveProductTypeIds = (): number[] => {
  const productTypeIds = useWatch({ name: "product_type_ids" }) as
    number[] | undefined;
  const systemOperatorId = useWatch({
    name: "procuring_system_operator_id",
  }) as number | undefined;
  const { data: available } = useGetProductTypesBySystemOperator(
    systemOperatorId,
    "active",
  );

  const onlyId = available?.length === 1 ? available[0].id : undefined;

  return useMemo(
    () =>
      productTypeIds?.length ? productTypeIds : onlyId != null ? [onlyId] : [],
    [productTypeIds, onlyId],
  );
};

// The groups and sections of the application details of the selected product types.
export const useApplicationDetailsLayout = (): DetailsLayout => {
  const productTypeIds = useEffectiveProductTypeIds();
  const { data: productTypes } = useProductTypes();

  return useMemo(
    () =>
      applicationDetailsLayout(
        selectedProductTypes(productTypeIds, productTypes),
      ),
    [productTypeIds, productTypes],
  );
};

export const useCanWriteApplicationDetails = () => {
  const { permissions } = usePermissions<Permissions>();
  const createOrUpdate = useCreateOrUpdate();
  return (
    createOrUpdate != null &&
    !!permissions?.allow(
      "service_providing_group_product_application.application_details",
      createOrUpdate,
    )
  );
};

// Keeps the application details in line with the selected product types: a section per product type,
// and a group per product group.
const ApplicationDetailsSync = ({ layout }: { layout: DetailsLayout }) => {
  const { getValues, setValue } = useFormContext();

  useEffect(() => {
    const current = getValues(DETAILS);
    const shaped = shapeApplicationDetails(current, layout, {
      maximum_active_power_up: getValues("maximum_active_power_up"),
      maximum_active_power_down: getValues("maximum_active_power_down"),
      ramping_capability: getValues("ramping_capability"),
      ramping_description: getValues("ramping_description"),
      additional_information: getValues("additional_information"),
    });
    if (!sameDetails(current, shaped)) {
      setValue(DETAILS, shaped, { shouldDirty: true });
    }
  }, [layout, getValues, setValue]);

  return null;
};

const PowerInputs = ({
  path,
  description,
}: {
  path: string;
  description?: string;
}) => {
  const translate = useTranslate();
  return (
    <>
      <UnitInput
        source={`${path}.maximum_active_power_up`}
        permissionSource={PERMISSION_SOURCE}
        overrideLabel={translate(
          "field.service_providing_group_product_application.maximum_active_power_up",
        )}
        descriptionOverride={description}
        units={POWER_UNITS}
        tooltip={false}
        required
      />
      <UnitInput
        source={`${path}.maximum_active_power_down`}
        permissionSource={PERMISSION_SOURCE}
        overrideLabel={translate(
          "field.service_providing_group_product_application.maximum_active_power_down",
        )}
        descriptionOverride={description}
        units={POWER_UNITS}
        tooltip={false}
        required
      />
    </>
  );
};

const NAME_FIELD = { name: "name", type: "text" } as const;
const ORGANISATION_FIELD = { name: "organisation", type: "text" } as const;
const EMAIL_FIELD = { name: "email", type: "email" } as const;

const SERVICE_PROVIDER_CONTACT_FIELDS = [NAME_FIELD, EMAIL_FIELD] as const;
const TECHNICAL_CONTACT_FIELDS = [
  ORGANISATION_FIELD,
  NAME_FIELD,
  EMAIL_FIELD,
] as const;

const ContactInputs = ({
  path,
  title,
  fields,
  required,
}: {
  path: string;
  title: string;
  fields: readonly { name: string; type: "text" | "email" }[];
  required: boolean;
}) => {
  const translate = useTranslate();
  const label = (key: string) => translate(`text.spgpa_details.contact.${key}`);

  return (
    <div className="flex flex-col gap-4">
      <Heading level={5} size="small">
        {title}
      </Heading>
      {fields.map(({ name, type }) => (
        <TextInput
          key={name}
          source={`${path}.${name}`}
          permissionSource={PERMISSION_SOURCE}
          overrideLabel={label(name)}
          type={type}
          tooltip={false}
          required={required}
        />
      ))}
    </div>
  );
};

// The administrative contact is one of the members of the party.
const ServiceProviderContactInputs = ({
  path,
  title,
}: {
  path: string;
  title: string;
}) => {
  const translate = useTranslate();
  const { permissions } = usePermissions<Permissions>();
  const { data: identity } = useGetIdentity();
  const canReadMembers = !!permissions?.allow("party_membership", "read");
  const partyId = canReadMembers ? identity?.partyID : undefined;
  const { data: memberships } = usePartyMemberships(partyId);
  const { setValue } = useFormContext();
  const email = useWatch({ name: `${path}.email` }) as string | undefined;
  const canWrite = useCanWriteApplicationDetails();

  if (!canReadMembers || !partyId) {
    return (
      <ContactInputs
        path={path}
        title={title}
        fields={SERVICE_PROVIDER_CONTACT_FIELDS}
        required
      />
    );
  }

  const members = (memberships ?? []).flatMap((membership) =>
    membership.entity?.business_id_type === "email" ? [membership.entity] : [],
  );
  if (members.length === 0) {
    return (
      <ContactInputs
        path={path}
        title={title}
        fields={SERVICE_PROVIDER_CONTACT_FIELDS}
        required
      />
    );
  }

  const options = members.map((entity) => ({
    value: entity.business_id,
    label: entity.name + " (" + entity.business_id + ")",
  }));
  const selectedOption = options.find((option) => option.value === email);

  const select = (businessId: string) => {
    const entity = members.find((member) => member.business_id === businessId);
    if (!entity) return;
    setValue(`${path}.name`, entity.name, { shouldDirty: true });
    setValue(`${path}.email`, entity.business_id, {
      shouldDirty: true,
      shouldValidate: true,
    });
  };

  return (
    <div className="flex flex-col gap-4">
      <Heading level={5} size="small">
        {title}
      </Heading>
      <FormItem>
        <FormItemLabel size="large">
          {translate("text.spgpa_details.contact.select")}
        </FormItemLabel>
        <Combobox
          size="large"
          options={options}
          selectedOptions={selectedOption ? [selectedOption] : []}
          onToggleSelected={(value, isSelected) => {
            if (isSelected) select(value);
          }}
          disabled={!canWrite}
        />
      </FormItem>
      {SERVICE_PROVIDER_CONTACT_FIELDS.map(({ name, type }) => (
        <TextInput
          key={name}
          source={`${path}.${name}`}
          permissionSource={PERMISSION_SOURCE}
          overrideLabel={translate(`text.spgpa_details.contact.${name}`)}
          type={type}
          tooltip={false}
          required
          disabled
        />
      ))}
    </div>
  );
};

const FcrGroupInputs = ({ sections }: { sections: string[] }) => {
  const translate = useTranslate();
  const path = `${DETAILS}.${FCR_GROUP}`;
  const label = (key: string) => translate(`text.spgpa_details.${key}`);
  const yesNo = [
    { value: true, label: translate("text.yes") },
    { value: false, label: translate("text.no") },
  ];

  return (
    <>
      <ServiceProviderContactInputs
        path={`${path}.service_provider_contact_information`}
        title={label("service_provider_contact_information")}
      />
      <ContactInputs
        path={`${path}.technical_contact_information`}
        title={label("technical_contact_information")}
        fields={TECHNICAL_CONTACT_FIELDS}
        required
      />
      <RadioInput
        source={`${path}.limited_energy_reservoir`}
        options={yesNo}
        permissionSource={PERMISSION_SOURCE}
        overrideLabel={label("limited_energy_reservoir")}
        tooltipText={label("limited_energy_reservoir_tooltip")}
        required
      />
      <RadioInput
        source={`${path}.variable_production_consumption`}
        options={yesNo}
        permissionSource={PERMISSION_SOURCE}
        overrideLabel={label("variable_production_consumption")}
        tooltipText={label("variable_production_consumption_tooltip")}
        required
      />
      <DateInput
        source={`${path}.planned_prequalification_test_date`}
        permissionSource={PERMISSION_SOURCE}
        overrideLabel={label("planned_prequalification_test_date")}

        required
      />
      {sections.map((section) => (
        <div key={section} className="flex flex-col gap-4">
          <Heading level={5} size="small">
            {translate(`text.spgpa_details.section.${section}`)}
          </Heading>
          {section === FCR_NORMAL ? (
            // the same power in both directions, which the form schema sends as both
            <UnitInput
              source={`${path}.${section}.maximum_active_power_up`}
              permissionSource={PERMISSION_SOURCE}
              overrideLabel={label("maximum_active_power")}
              units={POWER_UNITS}
              tooltip={false}
              required
            />
          ) : (
            <PowerInputs
              path={`${path}.${section}`}
              description={label("zero_if_not_offered")}
            />
          )}
        </div>
      ))}
    </>
  );
};

const MfrrGroupInputs = ({
  rampingNotice,
}: {
  rampingNotice: ReactElement;
}) => {
  const path = `${DETAILS}.${MFRR_GROUP}.${MFRR}`;
  const translate = useTranslate();

  return (
    <>
      <PowerInputs path={path} />
      <EnumInput
        source={`${path}.ramping_capability`}
        permissionSource={PERMISSION_SOURCE}
        overrideLabel={translate(
          "field.service_providing_group_product_application.ramping_capability",
        )}
        enumKey="service_providing_group_product_application.ramping_capability"
        tooltip={false}
        required
      />
      <TextAreaInput
        source={`${path}.ramping_description`}
        permissionSource={PERMISSION_SOURCE}
        overrideLabel={translate(
          "field.service_providing_group_product_application.ramping_description",
        )}
        rows={5}
        tooltip={false}
        infoElement={rampingNotice}
        required
      />
    </>
  );
};

/**
 * The inputs of the application details of the selected product types, with the inputs of the deprecated
 * fields for product types that have no details.
 */
export const ApplicationDetailsInputs = ({
  rampingNotice,
  additionalInformationNotice,
}: {
  rampingNotice: ReactElement;
  additionalInformationNotice: ReactElement;
}) => {
  const translate = useTranslate();
  const layout = useApplicationDetailsLayout();
  const canWrite = useCanWriteApplicationDetails();
  const productTypeIds = useEffectiveProductTypeIds();

  const additionalInformation = (
    <TextAreaInput
      source={
        layout.length > 0
          ? `${DETAILS}.additional_information`
          : "additional_information"
      }
      permissionSource={layout.length > 0 ? PERMISSION_SOURCE : undefined}
      overrideLabel={translate(
        "field.service_providing_group_product_application.additional_information",
      )}
      rows={8}
      description
      tooltip={false}
      warning="Please remember not to write any sensitive (power/market/personal) information in this field."
      infoElement={additionalInformationNotice}
    />
  );

  const sync = canWrite && <ApplicationDetailsSync layout={layout} />;

  // the fields depend on the product types, so they are shown once one is selected
  if (!productTypeIds.length) {
    return (
      <>
        {sync}
        {additionalInformation}
      </>
    );
  }

  if (layout.length === 0) {
    return (
      <>
        {sync}
        <UnitInput
          source="maximum_active_power_up"
          units={POWER_UNITS}
          description
          tooltip={false}
          required
        />
        <UnitInput
          source="maximum_active_power_down"
          units={POWER_UNITS}
          description
          tooltip={false}
          required
        />
        {additionalInformation}
      </>
    );
  }

  return (
    <>
      {sync}
      {layout.map(({ group, sections }) => (
        <div key={group} className="flex flex-col gap-4">
          <VerticalSpace size="small" />
          <Heading level={4} size="small">
            {translate(`text.spgpa_details.group.${group}`)}
          </Heading>
          {group === FCR_GROUP && <FcrGroupInputs sections={sections} />}
          {group === MFRR_GROUP && (
            <MfrrGroupInputs rampingNotice={rampingNotice} />
          )}
        </div>
      ))}
      {additionalInformation}
    </>
  );
};
