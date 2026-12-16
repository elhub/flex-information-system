import { Link as RouterLink } from "react-router-dom";
import { useTranslate } from "ra-core";
import { LabelValue } from "../../components/LabelValue";
import {
  Button,
  Card,
  CardContent,
  CardFooter,
  CardHeader,
  CardHeaderContent,
  CardTitle,
} from "../../components/ui";
import type { Party } from "../../generated-client";

type Props = {
  parties: Party[];
};

// Same look as ResourceCard, but lists any number of parties in one card.
export const BalanceResponsiblePartiesCard = ({ parties }: Props) => {
  const translate = useTranslate();
  // The name tells the buttons apart when there is more than one.
  const nameInLink = parties.length > 1;

  return (
    <Card className="flex flex-col">
      <CardHeader>
        <CardHeaderContent>
          <CardTitle>
            {translate("text.spg_info_tab.balance_responsible_party")}
          </CardTitle>
        </CardHeaderContent>
      </CardHeader>
      <CardContent className="flex flex-1 flex-col content-start gap-4">
        {parties.map((party) => (
          <LabelValue
            key={party.id}
            size="small"
            label={translate("text.resource_card.resource_name")}
            value={party.name}
          />
        ))}
      </CardContent>
      <CardFooter>
        {parties.map((party) => (
          <Button
            key={party.id}
            variant="tertiary"
            size="small"
            as={RouterLink}
            to={`/party/${party.id}/show`}
          >
            {nameInLink
              ? translate(
                  "text.resource_card.see_named_balance_responsible_party",
                  { name: party.name },
                )
              : translate("text.resource_card.see_balance_responsible_party")}
          </Button>
        ))}
      </CardFooter>
    </Card>
  );
};
