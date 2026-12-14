import { useInput, useTranslate } from "ra-core";
import { Select, SelectContent, SelectItem } from "../../ui";
import { BaseInput, BaseInputProps } from "./BaseInput";

type BooleanInputProps = BaseInputProps & {
  placeholder?: string;
};

// A yes/no choice with no default value, so that a required answer must be given explicitly.
export const BooleanInput = ({
  source,
  required,
  tooltip,
  readOnly,
  disabled,
  placeholder = "Select...",
  description,
  descriptionOverride,
  overrideLabel,
  permissionSource,
  ...rest
}: BooleanInputProps) => {
  const { id, field, fieldState } = useInput({ source, ...rest });
  const translate = useTranslate();

  const value =
    field.value === true ? "true" : field.value === false ? "false" : "";

  return (
    <BaseInput
      source={source}
      required={required}
      tooltip={tooltip}
      disabled={disabled}
      readOnly={readOnly}
      id={id}
      error={fieldState.error?.message}
      description={description}
      descriptionOverride={descriptionOverride}
      overrideLabel={overrideLabel}
      permissionSource={permissionSource}
    >
      <Select
        className="min-w-48"
        value={value}
        onValueChange={(v: string) => field.onChange(v === "true")}
        disabled={disabled || readOnly}
        placeholder={placeholder}
      >
        <SelectContent>
          <SelectItem value="true">{translate("text.yes")}</SelectItem>
          <SelectItem value="false">{translate("text.no")}</SelectItem>
        </SelectContent>
      </Select>
    </BaseInput>
  );
};
