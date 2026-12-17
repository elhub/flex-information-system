import { ReactNode, createContext, useContext } from "react";
import { FormItem, FormItemLabel, FlexDiv, Alert } from "../../ui";
import { FormItemDescription } from "../../ui/types";
import { usePermissions, useResourceContext, useTranslate } from "ra-core";
import { Permissions, PermissionTarget } from "../../../auth/permissions";
import { useCreateOrUpdate } from "../../../auth/useCreateOrUpdate";
import { FieldTooltip } from "../fields/FieldTooltip";
import { useTooltipText } from "../fields/useTooltipText";

// Inputs inside a list filter form are never required.
export const FilterInputContext = createContext(false);

export type BaseInputProps = {
  source: string;
  required?: boolean;
  tooltip?: boolean;
  // a tooltip text, for fields that have no generated tooltip (e.g. fields of a part of another field)
  tooltipText?: string;
  disabled?: boolean;
  readOnly?: boolean;
  resource?: string;
  overrideLabel?: string;
  // field whose permissions apply, for inputs of a part of a field (e.g. `details.group.name` of `details`)
  permissionSource?: string;
  description?: boolean;
  descriptionOverride?: string;
  warning?: string;
  infoElement?: React.ReactNode;
  className?: string;
};

type BaseInputPropsWithChildren = BaseInputProps & {
  id: string;
  error?: string;
  children: ReactNode;
};

export const BaseInput = ({
  source,
  required,
  tooltip = true,
  tooltipText,
  disabled,
  readOnly,
  id,
  error,
  description,
  descriptionOverride,
  warning,
  infoElement,
  className,
  children,
  resource: resourceProp,
  overrideLabel,
  permissionSource,
}: BaseInputPropsWithChildren) => {
  const isFilterInput = useContext(FilterInputContext);
  const resource = useResourceContext({ resource: resourceProp });
  const formattedSource = source.split("@")[0];

  const { permissions } = usePermissions<Permissions>();
  const createOrUpdate = useCreateOrUpdate();
  const translate = useTranslate();

  const labelText =
    overrideLabel ?? translate(`field.${resource}.${formattedSource}`);
  const defaultDescription = useTooltipText({
    resource,
    field: formattedSource,
  });
  const descriptionText = descriptionOverride ?? defaultDescription;

  // Check permissions for this field
  const isPermissionDisabled =
    createOrUpdate != null &&
    permissions?.allow(
      `${resource}.${permissionSource ?? formattedSource}` as PermissionTarget,
      createOrUpdate,
    ) === false;

  const isDisabled = disabled || readOnly || isPermissionDisabled;

  if (isPermissionDisabled) {
    return null;
  }

  return (
    <FormItem
      id={id}
      error={error}
      inputProps={{
        required: isFilterInput ? false : required,
        disabled: isDisabled,
      }}
      size="large"
      className={className}
    >
      <FlexDiv style={{ gap: "var(--eds-size-2)", alignItems: "center" }}>
        <FormItemLabel htmlFor={id} size="large">
          {labelText}
        </FormItemLabel>
        {tooltipText ? (
          <FieldTooltip text={tooltipText} />
        ) : (
          tooltip && <FieldTooltip resource={resource} field={source} />
        )}
      </FlexDiv>
      {description || descriptionOverride ? (
        <FormItemDescription>{descriptionText}</FormItemDescription>
      ) : null}
      {warning ? <Alert variant="warning">{warning}</Alert> : null}
      {infoElement ? <Alert variant="info">{infoElement}</Alert> : null}
      {children}
    </FormItem>
  );
};
