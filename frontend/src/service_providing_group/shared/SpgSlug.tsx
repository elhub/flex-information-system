import { useSpgSlug, type SpgSlugSource } from "./useSpgSlug";

type Props = {
  spg: SpgSlugSource | null | undefined;
  fallback?: string;
};

export const SpgSlug = ({ spg, fallback = "-" }: Props) => {
  const name = useSpgSlug(spg);
  return <>{name ?? fallback}</>;
};
