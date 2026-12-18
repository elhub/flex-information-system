import { useRef, useState } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { useTranslate } from "ra-core";
import { addYears, formatISO, parseISO } from "date-fns";
import { tz } from "@date-fns/tz";
import { useConfirmAction } from "../../../components/ConfirmAction";
import { COMMENT_MAX_LENGTH } from "../../../components/comments/constants";
import {
  BodyText,
  Button,
  DateTimePicker,
  FormItem,
  FormItemLabel,
  Heading,
  Tag,
  Textarea,
  TextField,
} from "../../../components/ui";
import {
  createServiceProvidingGroupProductApplicationComment,
  ServiceProvidingGroupProductApplication,
  ServiceProvidingGroupProductApplicationUpdateRequest,
  updateServiceProvidingGroupProductApplication,
} from "../../../generated-client";
import { throwOnError } from "../../../util";
import { Role } from "../../../auth/permissions";
import {
  AssessmentDraft,
  FCR_DISTURBANCE,
  FCR_NORMAL,
  assessmentDetailsFromDraft,
  initialAssessmentDraft,
  isValidAssessmentDraft,
} from "../details/productApplicationDetails";
import { spgpaQueryKey } from "./useSpgpaShowViewModel";

type ActionConfig = {
  label: string;
  payload: ServiceProvidingGroupProductApplicationUpdateRequest;
  confirmTitle: string;
  confirmContent: string;
  variant: "primary" | "secondary";
  className?: string;
  // whether the SO/FISO must input `complete_at` to confirm this action (cf SPGPA-VAL011)
  requiresCompleteAt?: boolean;
  requiresPrequalificationExpiresAt?: boolean;
  // whether the SO/FISO must add a comment (visible to all involved parties)
  requiresComment?: boolean;
  // whether the SO/FISO confirms the maximum active power approved per product type
  requiresAssessment?: boolean;
  commentPlaceholder?: string;
};

const getRejectAction = (
  translate: ReturnType<typeof useTranslate>,
): ActionConfig => ({
  label: "Reject",
  payload: { status: "rejected" },
  confirmTitle: translate("text.spgpa_reject_title"),
  confirmContent: translate("text.spgpa_reject_description"),
  variant: "secondary",
  requiresComment: true,
  commentPlaceholder: translate("text.spgpa_reject_placeholder"),
});

const getResendAction = (
  translate: ReturnType<typeof useTranslate>,
): ActionConfig => ({
  label: translate("text.spgpa_resend_label"),
  payload: { status: "requested" },
  confirmTitle: translate("text.spgpa_resend_title"),
  confirmContent: translate("text.spgpa_resend_description"),
  variant: "primary",
});

const getSystemOperatorActions = (
  spgpa: ServiceProvidingGroupProductApplication,
  translate: ReturnType<typeof useTranslate>,
): ActionConfig[] => {
  const rejectAction = getRejectAction(translate);
  switch (spgpa.status) {
    case "requested":
      return [
        {
          label: "Start prequalification",
          payload: { status: "prequalification" },
          confirmTitle: "Start prequalification",
          confirmContent:
            "This will start prequalification on the service providing group. The service provider will be notified.",
          variant: "primary",
          requiresCompleteAt: true,
        },
        rejectAction,
      ];
    case "prequalification":
      return [
        {
          label: "Mark prequalified",
          payload: {
            status: "prequalified",
            prequalified_at: new Date().toISOString(),
          },
          confirmTitle: "Mark as prequalified",
          confirmContent: "This will mark the application as prequalified.",
          variant: "primary",
          requiresPrequalificationExpiresAt: true,
          requiresAssessment: true,
          commentPlaceholder: translate("text.spgpa_prequalify_placeholder"),
        },
        rejectAction,
      ];
    default:
      return [];
  }
};

export const getActionsForStatus = (
  spgpa: ServiceProvidingGroupProductApplication,
  translate: ReturnType<typeof useTranslate>,
  role: Role | undefined,
): ActionConfig[] => {
  switch (role) {
    case "flex_service_provider":
      return spgpa.status === "rejected" ? [getResendAction(translate)] : [];
    case "flex_system_operator":
    case "flex_flexibility_information_system_operator":
      return getSystemOperatorActions(spgpa, translate);
    default:
      return [];
  }
};

const CompleteAtInput = ({
  value,
  onChange,
}: {
  value: string | null;
  onChange: (value: string | null) => void;
}) => (
  <FormItem id="spgpa-complete-at" size="large">
    <BodyText>
      In order to confirm this action, you must provide the time from which the
      application can be considered complete.
    </BodyText>
    <FormItemLabel htmlFor="spgpa-complete-at">Complete at</FormItemLabel>
    <DateTimePicker
      id="spgpa-complete-at"
      selected={value ? parseISO(value, { in: tz("Europe/Oslo") }) : undefined}
      onChange={(date) =>
        onChange(
          date
            ? formatISO(date, {
                representation: "complete",
                in: tz("Europe/Oslo"),
              })
            : null,
        )
      }
      size="large"
      navigateButtons={false}
      fixedPopperPosition
    />
  </FormItem>
);

const PrequalificationExpiresAtInput = ({
  value,
  onChange,
}: {
  value: string | null;
  onChange: (value: string | null) => void;
}) => (
  <FormItem id="spgpa-prequalification-expires-at" size="large">
    <BodyText>
      In order to confirm this action, you must provide the time at which the
      prequalification will expire.
    </BodyText>
    <FormItemLabel htmlFor="spgpa-prequalification-expires-at">
      Prequalification expires at
    </FormItemLabel>
    <DateTimePicker
      id="spgpa-prequalification-expires-at"
      selected={value ? parseISO(value, { in: tz("Europe/Oslo") }) : undefined}
      onChange={(date) =>
        onChange(
          date
            ? formatISO(date, {
                representation: "complete",
                in: tz("Europe/Oslo"),
              })
            : null,
        )
      }
      size="large"
      navigateButtons={false}
      fixedPopperPosition
    />
  </FormItem>
);

const PowerRow = ({
  id,
  label,
  applied,
  value,
  onChange,
}: {
  id: string;
  label: string;
  applied: string;
  value: string;
  onChange: (value: string) => void;
}) => {
  const translate = useTranslate();
  const changed = value.trim() !== "" && Number(value) !== Number(applied);

  return (
    <>
      <FormItemLabel htmlFor={id}>{label}</FormItemLabel>
      <BodyText>{applied} kW</BodyText>
      <div className="flex items-center gap-2">
        <div className="w-32">
          <TextField
            id={id}
            type="number"
            inputMode="decimal"
            step="0.1"
            min="0"
            value={value}
            onChange={(event) => onChange(event.target.value)}
          />
        </div>
        <span>kW</span>
        {changed && (
          <Tag size="small">{translate("text.spgpa_assessment_changed")}</Tag>
        )}
      </div>
    </>
  );
};

const AssessmentInputs = ({
  applied,
  draft,
  onChange,
}: {
  applied: AssessmentDraft;
  draft: AssessmentDraft;
  onChange: (draft: AssessmentDraft) => void;
}) => {
  const translate = useTranslate();
  const grid = "grid grid-cols-[1fr_auto_auto] items-center gap-x-6 gap-y-2";
  const header = (
    <>
      <span />
      <BodyText size="small" className="font-semibold">
        {translate("text.spgpa_assessment_applied_for")}
      </BodyText>
      <BodyText size="small" className="font-semibold">
        {translate("text.spgpa_assessment_approved")}
      </BodyText>
    </>
  );

  return (
    <div className="flex flex-col gap-4">
      <BodyText>{translate("text.spgpa_assessment_description")}</BodyText>
      {draft.normal !== undefined && (
        <div className="flex flex-col gap-2">
          <Heading level={5} size="small">
            {translate(`text.spgpa_details.section.${FCR_NORMAL}`)}
          </Heading>
          <BodyText size="small">
            {translate(
              "text.spgpa_details.maximum_active_power_up_and_down_description",
            )}
          </BodyText>
          <div className={grid}>
            {header}
            <PowerRow
              id="spgpa-assessment-normal"
              label={translate("text.spgpa_details.maximum_active_power")}
              applied={applied.normal ?? ""}
              value={draft.normal}
              onChange={(normal) => onChange({ ...draft, normal })}
            />
          </div>
        </div>
      )}
      {draft.disturbance !== undefined && (
        <div className="flex flex-col gap-2">
          <Heading level={5} size="small">
            {translate(`text.spgpa_details.section.${FCR_DISTURBANCE}`)}
          </Heading>
          <BodyText size="small">
            {translate("text.spgpa_details.zero_if_not_offered")}
          </BodyText>
          <div className={grid}>
            {header}
            {(["up", "down"] as const).map((direction) => (
              <PowerRow
                key={direction}
                id={`spgpa-assessment-disturbance-${direction}`}
                label={translate(`text.spgpa_assessment_${direction}`)}
                applied={applied.disturbance?.[direction] ?? ""}
                value={draft.disturbance![direction]}
                onChange={(value) =>
                  onChange({
                    ...draft,
                    disturbance: { ...draft.disturbance!, [direction]: value },
                  })
                }
              />
            ))}
          </div>
        </div>
      )}
    </div>
  );
};

const ActionButton = ({
  config,
  spgpaId,
  spgId,
  defaultCompleteAt,
  defaultPrequalificationExpiresAt,
  applicationDetails,
  assessmentDetails,
}: {
  config: ActionConfig;
  spgpaId: number;
  spgId: number;
  defaultCompleteAt: string;
  defaultPrequalificationExpiresAt: string;
  applicationDetails: ServiceProvidingGroupProductApplication["application_details"];
  assessmentDetails: ServiceProvidingGroupProductApplication["assessment_details"];
}) => {
  const queryClient = useQueryClient();
  const [completeAt, setCompleteAt] = useState<string | null>(
    config.requiresCompleteAt ? defaultCompleteAt : null,
  );

  const [prequalificationExpiresAt, setPrequalificationExpiresAt] = useState<
    string | null
  >(
    config.requiresPrequalificationExpiresAt
      ? defaultPrequalificationExpiresAt
      : null,
  );

  const [assessment, setAssessment] = useState<AssessmentDraft>(() =>
    config.requiresAssessment
      ? initialAssessmentDraft(applicationDetails, assessmentDetails)
      : {},
  );

  const [comment, setComment] = useState("");
  // content of a comment already saved by an attempt whose status update failed
  const postedComment = useRef<string | null>(null);

  const assessmentDetailsPayload = config.requiresAssessment
    ? assessmentDetailsFromDraft(assessment)
    : null;

  const payload: ServiceProvidingGroupProductApplicationUpdateRequest = {
    ...config.payload,
    ...(config.requiresCompleteAt
      ? { complete_at: completeAt ?? undefined }
      : {}),
    ...(config.requiresPrequalificationExpiresAt
      ? { prequalification_expires_at: prequalificationExpiresAt ?? undefined }
      : {}),
    ...(assessmentDetailsPayload
      ? { assessment_details: assessmentDetailsPayload }
      : {}),
  };

  const { buttonProps, dialog } = useConfirmAction({
    title: config.confirmTitle,
    modalClassName: config.requiresAssessment ? "max-w-2xl" : undefined,
    content: (
      <div className="flex flex-col gap-4">
        <p>{config.confirmContent}</p>
        {config.requiresCompleteAt && (
          <CompleteAtInput value={completeAt} onChange={setCompleteAt} />
        )}
        {config.requiresPrequalificationExpiresAt && (
          <PrequalificationExpiresAtInput
            value={prequalificationExpiresAt}
            onChange={setPrequalificationExpiresAt}
          />
        )}
        {config.requiresAssessment && assessmentDetailsPayload && (
          <AssessmentInputs
            applied={initialAssessmentDraft(applicationDetails, null)}
            draft={assessment}
            onChange={setAssessment}
          />
        )}
        {(config.requiresComment ||
          config.requiresPrequalificationExpiresAt) && (
          <Textarea
            value={comment}
            onChange={(event) => setComment(event.target.value)}
            placeholder={config.commentPlaceholder}
            aria-label={config.commentPlaceholder}
            rows={4}
            maxLength={COMMENT_MAX_LENGTH}
          />
        )}
      </div>
    ),
    confirmText: config.label,
    confirmDisabled:
      (!!config.requiresCompleteAt && !completeAt) ||
      (!!config.requiresPrequalificationExpiresAt &&
        !prequalificationExpiresAt) ||
      (!!config.requiresComment && !comment.trim()) ||
      (!!config.requiresAssessment && !isValidAssessmentDraft(assessment)),
    onConfirmMutation: {
      // The comment is written first: if it fails, the status is unchanged,
      // so the action bar (and the draft) stays and the action can be retried.
      // If the status update fails afterwards, the comment is not posted again
      // on retry.
      mutationFn: async () => {
        const content = comment.trim();

        if (
          (config.requiresComment ||
            config.requiresPrequalificationExpiresAt) &&
          content &&
          postedComment.current !== content
        ) {
          await createServiceProvidingGroupProductApplicationComment({
            body: {
              service_providing_group_product_application_id: spgpaId,
              content,
              visibility: "any_involved_party",
            },
          }).then(throwOnError);
          postedComment.current = content;
        }

        await updateServiceProvidingGroupProductApplication({
          path: { id: spgpaId },
          body: payload,
        }).then(throwOnError);
      },
      onSuccess: () => {
        postedComment.current = null;
        setComment("");
      },
      onSettled: () => {
        if (
          config.requiresComment ||
          config.requiresPrequalificationExpiresAt
        ) {
          void queryClient.invalidateQueries({
            queryKey: ["spgpa_comments", spgpaId],
          });
        }
        void queryClient.invalidateQueries({
          queryKey: spgpaQueryKey(spgpaId),
        });
        void queryClient.invalidateQueries({
          queryKey: ["service_providing_group", spgId],
        });
      },
    },
  });

  return (
    <>
      <Button
        variant={config.variant}
        className={config.className}
        {...buttonProps}
      >
        {config.label}
      </Button>
      {dialog}
    </>
  );
};

type Props = {
  spgpa: ServiceProvidingGroupProductApplication;
  role: Role | undefined;
};

export const SpgpaActionBar = ({ spgpa, role }: Props) => {
  const translate = useTranslate();
  const actions = getActionsForStatus(spgpa, translate, role);

  if (actions.length === 0) {
    return null;
  }

  //default is set to 5 years into the future
  const defaultPrequalificationExpiresAt = formatISO(
    addYears(new Date(), 5, { in: tz("Europe/Oslo") }),
    { representation: "complete", in: tz("Europe/Oslo") },
  );

  return (
    <div className="flex flex-wrap items-center gap-2">
      {actions.map((config) => (
        <ActionButton
          key={config.label}
          config={config}
          spgpaId={spgpa.id}
          spgId={spgpa.service_providing_group_id}
          defaultCompleteAt={spgpa.created_at}
          defaultPrequalificationExpiresAt={defaultPrequalificationExpiresAt}
          applicationDetails={spgpa.application_details}
          assessmentDetails={spgpa.assessment_details}
        />
      ))}
    </div>
  );
};
