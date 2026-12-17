import { useInput } from "ra-core";
import { FormItem, Radio, RadioGroup } from "../../ui";
import { BaseInput, BaseInputProps } from "./BaseInput";

export type RadioInputOption = {
  value: string | number | boolean;
  label: string;
};

type RadioInputProps = BaseInputProps & {
  options: RadioInputOption[];
};

export const RadioInput = ({
  source,
  options,
  required,
  tooltip,
  tooltipText,
  readOnly,
  disabled,
  description,
  descriptionOverride,
  overrideLabel,
  permissionSource,
  ...rest
}: RadioInputProps) => {
  const { id, field, fieldState } = useInput({ source, ...rest });

  const selected = options.findIndex((option) => option.value === field.value);
  const isDisabled = disabled || readOnly;
  const error = fieldState.error?.message;

  return (
    <BaseInput
      source={source}
      required={required}
      tooltip={tooltip}
      tooltipText={tooltipText}
      disabled={disabled}
      readOnly={readOnly}
      id={id}
      error={error}
      description={description}
      descriptionOverride={descriptionOverride}
      overrideLabel={overrideLabel}
      permissionSource={permissionSource}
    >
      <FormItem id={id} size="large" inputProps={{ required: false }}>
        <RadioGroup
          name={field.name}
          value={selected >= 0 ? String(selected) : ""}
          onChange={(index) => field.onChange(options[Number(index)].value)}
          required={required}
        >
          <div className="flex flex-row gap-4 mt-2">
            {options.map((option, index) => (
              <Radio
                key={index}
                value={String(index)}
                disabled={isDisabled}
                error={error}
              >
                {option.label}
              </Radio>
            ))}
          </div>
        </RadioGroup>
      </FormItem>
    </BaseInput>
  );
};
