import { useRef, useState } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { useTranslate } from "ra-core";
import { addYears, formatISO, parseISO } from "date-fns";
import { tz } from "@date-fns/tz";
import { useConfirmAction } from "../../../components/ConfirmAction";
import {
  BodyText,
  Button,
  DateTimePicker,
  FormItem,
  FormItemLabel,
  Textarea,
} from "../../../components/ui";
import {
  createServiceProvidingGroupProductApplicationComment,
  ServiceProvidingGroupProductApplication,
  ServiceProvidingGroupProductApplicationUpdateRequest,
  updateServiceProvidingGroupProductApplication,
} from "../../../generated-client";
import { throwOnError } from "../../../util";
import { Role } from "../../../auth/permissions";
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
  requiresPrequalifiedTo?: boolean;
  // whether the SO/FISO must add a comment (visible to all involved parties)
  requiresComment?: boolean;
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
          requiresPrequalifiedTo: true,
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

const PrequalifiedToInput = ({
  value,
  onChange,
}: {
  value: string | null;
  onChange: (value: string | null) => void;
}) => (
  <FormItem id="spgpa-prequalified-to" size="large">
    <BodyText>
      In order to confirm this action, you must provide the time at which the
      prequalification will expire.
    </BodyText>
    <FormItemLabel htmlFor="spgpa-prequalified-to">
      Prequalified to
    </FormItemLabel>
    <DateTimePicker
      id="spgpa-prequalified-to"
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

const ActionButton = ({
  config,
  spgpaId,
  spgId,
  defaultCompleteAt,
  defaultPrequalifiedTo,
}: {
  config: ActionConfig;
  spgpaId: number;
  spgId: number;
  defaultCompleteAt: string;
  defaultPrequalifiedTo: string;
}) => {
  const queryClient = useQueryClient();
  const [completeAt, setCompleteAt] = useState<string | null>(
    config.requiresCompleteAt ? defaultCompleteAt : null,
  );

  const [prequalifiedTo, setPrequalifiedTo] = useState<string | null>(
    config.requiresPrequalifiedTo ? defaultPrequalifiedTo : null,
  );

  const [comment, setComment] = useState("");
  // content of a comment already saved by an attempt whose status update failed
  const postedComment = useRef<string | null>(null);

  let payload: ServiceProvidingGroupProductApplicationUpdateRequest =
    config.requiresCompleteAt
      ? { ...config.payload, complete_at: completeAt ?? undefined }
      : config.payload;

  payload = config.requiresPrequalifiedTo
    ? { ...payload, prequalified_to: prequalifiedTo ?? undefined }
    : payload;

  const { buttonProps, dialog } = useConfirmAction({
    title: config.confirmTitle,
    content: (
      <div className="flex flex-col gap-4">
        <p>{config.confirmContent}</p>
        {config.requiresCompleteAt && (
          <CompleteAtInput value={completeAt} onChange={setCompleteAt} />
        )}
        {config.requiresPrequalifiedTo && (
          <PrequalifiedToInput
            value={prequalifiedTo}
            onChange={setPrequalifiedTo}
          />
        )}
        {(config.requiresComment || config.requiresPrequalifiedTo) && (
          <Textarea
            value={comment}
            onChange={(event) => setComment(event.target.value)}
            placeholder={config.commentPlaceholder}
            aria-label={config.commentPlaceholder}
            rows={4}
            maxLength={2048}
          />
        )}
      </div>
    ),
    confirmText: config.label,
    confirmDisabled:
      (!!config.requiresCompleteAt && !completeAt) ||
      (!!config.requiresPrequalifiedTo && !prequalifiedTo) ||
      (!!config.requiresComment && !comment.trim()),
    onConfirmMutation: {
      // The comment is written first: if it fails, the status is unchanged,
      // so the action bar (and the draft) stays and the action can be retried.
      // If the status update fails afterwards, the comment is not posted again
      // on retry.
      mutationFn: async () => {
        const content = comment.trim();

        if (
          (config.requiresComment || config.requiresPrequalifiedTo) &&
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
        if (config.requiresComment || config.requiresPrequalifiedTo) {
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
  const defaultPrequalifiedTo = formatISO(
    addYears(parseISO(spgpa.created_at, { in: tz("Europe/Oslo") }), 5),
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
          defaultPrequalifiedTo={defaultPrequalifiedTo}
        />
      ))}
    </div>
  );
};
