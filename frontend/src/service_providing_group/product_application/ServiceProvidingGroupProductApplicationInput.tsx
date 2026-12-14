import { Form, useGetIdentity, useRecordContext, useTranslate } from "ra-core";
import { FieldValues, useFormContext } from "react-hook-form";
import { useMemo, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { z } from "zod";
import { getFields, unTypedZodResolver } from "../../zod";
import { useCreateOrUpdate } from "../../auth";
import {
  Alert,
  FormContainer,
  Heading,
  Loader,
  VerticalSpace,
} from "../../components/ui";
import {
  EnumInput,
  AutocompleteReferenceInput,
  PartyReferenceInput,
  FormToolbarWithConfirmation,
  DateTimeInput,
  FormToolbar,
} from "../../components/EDS-ra/inputs";
import {
  SystemOperatorProductTypesInput,
  useProductTypes,
} from "../../product_type/components";
import { draftStorageKey } from "../../hooks/useSpgpaDrafts";
import { DraftAutosaveWatcher } from "./DraftAutosaveWatcher";
import {
  ApplicationDetailsInputs,
  useCanWriteApplicationDetails,
} from "./details/ApplicationDetailsInputs";
import {
  spgpaFormRefine,
  spgpaFormSchema,
  spgpaFormTransform,
} from "./details/spgpaFormSchema";

const RampingNotice = () => {
  const translate = useTranslate();
  const { watch } = useFormContext();
  const rampingCapability = watch(
    "application_details.manual_frequency_restoration.manual_frequency_restoration.ramping_capability",
  );

  return (
    <ul className="list-disc pl-4">
      <li>{translate("text.spgpa_ramping_details")}</li>
      <li>{translate("text.spgpa_ramping_rate")}</li>
      {rampingCapability !== "always" && (
        <>
          <li>{translate("text.spgpa_ramping_deviations")}</li>
          <li>{translate("text.spgpa_add_attachment")}</li>
        </>
      )}
    </ul>
  );
};

const AdditionalInformationNotice = () => {
  const translate = useTranslate();
  return (
    <>
      {translate("text.spga_additional_information_description")
        .split("\n\n")
        .map((paragraph, i) => (
          <p key={i}>{paragraph}</p>
        ))}
    </>
  );
};

// common layout to create and edit pages
export const ServiceProvidingGroupProductApplicationInput = () => {
  const translate = useTranslate();
  const navigate = useNavigate();
  // The state also carries the saved form values when restoring a draft
  const { state: overrideRecord } = useLocation();
  const actualRecord = useRecordContext();

  // Read the draft ID from location state when restoring a saved draft.
  // This must be extracted before Zod parses the state, as Zod strips unknown keys.
  const restoredDraftId = overrideRecord?.__draftId as string | undefined;

  const canWriteDetails = useCanWriteApplicationDetails();
  const { data: productTypes, isLoading: productTypesLoading } =
    useProductTypes();
  const schema = useMemo(
    () => spgpaFormSchema(canWriteDetails),
    [canWriteDetails],
  );
  const resolver = useMemo(
    () =>
      unTypedZodResolver(schema, {
        refine: spgpaFormRefine(productTypes, canWriteDetails, {
          combinationNotAllowed: translate(
            "text.spgpa_details.combination_not_allowed",
          ),
          fcrNormalEqualPower: translate(
            "text.spgpa_details.fcr_normal_equal_power",
          ),
        }),
        transform: spgpaFormTransform(productTypes),
      }),
    [schema, productTypes, canWriteDetails, translate],
  );

  // the details of a draft may be incomplete, and are checked by the form
  const parsedOverrideRecord =
    schema
      .extend({ application_details: z.any() })
      .partial()
      .safeParse(overrideRecord).data ?? {};

  const record = { ...actualRecord, ...parsedOverrideRecord };
  const createOrUpdate = useCreateOrUpdate();
  const { data: identity, isLoading: identityLoading } = useGetIdentity();

  const [draftId] = useState(() => restoredDraftId ?? crypto.randomUUID());

  const fields = getFields(schema.shape);

  const recordSpgId = record?.service_providing_group_id as number | undefined;
  const isServiceProvider = identity?.role === "flex_service_provider";

  const handleCreateSuccess = (values: FieldValues) => {
    const spgId = values.service_providing_group_id as number | undefined;

    if (spgId !== undefined) {
      localStorage.removeItem(draftStorageKey(spgId, draftId));
    }

    navigate(-1);
  };

  if (identityLoading || productTypesLoading) return <Loader />;

  return (
    <Form record={record} resolver={resolver} sanitizeEmptyValues>
      {createOrUpdate === "create" && (
        <DraftAutosaveWatcher spgId={recordSpgId} draftId={draftId} />
      )}
      <FormContainer>
        <Heading level={3} size="medium">
          {createOrUpdate === "create"
            ? "Create SPG product application"
            : "Edit  SPG product application"}
        </Heading>
        <VerticalSpace size="small" />
        {createOrUpdate === "create" && (
          <Alert variant="info">
            If not already done, a service provider product application must be
            created before creating a service providing group product
            application.
          </Alert>
        )}
        <AutocompleteReferenceInput
          {...fields.service_providing_group_id}
          filter={{ status: "active" }}
          reference="service_providing_group"
          readOnly={!!record?.service_providing_group_id}
          descriptionOverride={translate("text.spgpa_spg_override_description")}
          tooltip={false}
        />
        <PartyReferenceInput
          {...fields.procuring_system_operator_id}
          filter={{
            type: "system_operator",
            embed: "system_operator_product_type!",
            "system_operator_product_type.status": "active",
          }}
          description
          tooltip={false}
        />
        <SystemOperatorProductTypesInput
          {...fields.product_type_ids}
          systemOperatorSource="procuring_system_operator_id"
          description
          tooltip={false}
        />
        <EnumInput
          {...fields.status}
          enumKey="service_providing_group_product_application.status"
          defaultValue="requested"
          readOnly={createOrUpdate === "create"}
          description
          tooltip={false}
        />
        <ApplicationDetailsInputs
          rampingNotice={<RampingNotice />}
          additionalInformationNotice={<AdditionalInformationNotice />}
        />
        <DateTimeInput {...fields.requested_at} description tooltip={false} />
        <DateTimeInput
          {...fields.prequalified_at}
          description
          tooltip={false}
        />
        <DateTimeInput
          {...fields.prequalification_expires_at}
          description
          tooltip={false}
        />
        <DateTimeInput {...fields.verified_at} description tooltip={false} />
        <DateTimeInput {...fields.complete_at} description tooltip={false} />
        {isServiceProvider ? (
          <FormToolbarWithConfirmation
            confirmTitle={translate("ra.action.save")}
            confirmContent={
              <p>{translate("text.spga_save_confirmation_text")}</p>
            }
            onSuccess={
              createOrUpdate === "create" ? handleCreateSuccess : undefined
            }
          />
        ) : (
          <FormToolbar />
        )}
      </FormContainer>
    </Form>
  );
};
