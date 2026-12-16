import { BalanceResponsiblePartiesCard } from "./BalanceResponsiblePartiesCard";
import { useSpgBalanceResponsibleParties } from "./useSpgBalanceResponsibleParties";

type Props = {
  spgId: number;
};

// The BRP is secondary information, so while loading, on failure, and when
// there is none, nothing is shown instead of an error page or a misleading
// empty state (restricted roles may not be able to see the BRP).
export const SpgBalanceResponsiblePartiesCard = ({ spgId }: Props) => {
  const { data: parties } = useSpgBalanceResponsibleParties(spgId);

  if (!parties || parties.length === 0) return null;

  return <BalanceResponsiblePartiesCard parties={parties} />;
};
