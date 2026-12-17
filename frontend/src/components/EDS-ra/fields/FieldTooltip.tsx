import { Tooltip } from "../../ui";
import { IconInformationCircleOutlined } from "@elhub/ds-icons";
import { TooltipKey } from "../../../tooltip/tooltips";
import { useTooltipText } from "./useTooltipText";

type TooltipProps =
  | {
      text: string;
    }
  | {
      tooltipKey: TooltipKey;
    }
  | {
      resource: string | undefined;
      field: string | undefined;
    };

export const FieldTooltip = (props: TooltipProps) => {
  const lookedUp = useTooltipText(
    "text" in props ? { resource: undefined, field: undefined } : props,
  );
  const title = "text" in props ? props.text : lookedUp;

  if (!title) {
    return null;
  }

  return (
    <Tooltip content={title}>
      <span>
        <IconInformationCircleOutlined />
      </span>
    </Tooltip>
  );
};
