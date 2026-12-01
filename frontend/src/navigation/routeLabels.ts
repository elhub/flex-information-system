type RouteLabel = {
  pattern: RegExp;
  label: (match: RegExpMatchArray) => string;
};

// "controllable_unit_service_provider" -> "Controllable unit service provider"
const historyLabel = (resource: string) => {
  const words = resource.replace(/_/g, " ");
  return words.charAt(0).toUpperCase() + words.slice(1);
};

const ROUTE_LABELS: RouteLabel[] = [
  { pattern: /^\/$/, label: () => "Dashboard" },
  // Top-level show pages
  {
    pattern: /^\/service_providing_group\/(\d+)\/show$/,
    label: (m) => `Service providing group ${m[1]}`,
  },
  {
    pattern: /^\/controllable_unit\/(\d+)\/show$/,
    label: (m) => `Controllable unit ${m[1]}`,
  },
  {
    // accounting_point IDs are metering point IDs (18-digit strings), not numeric DB IDs
    pattern: /^\/accounting_point\/([^/]+)\/show$/,
    label: (m) => `Accounting point ${m[1]}`,
  },
  {
    pattern: /^\/party\/(\d+)\/show$/,
    label: (m) => `Party ${m[1]}`,
  },
  {
    pattern: /^\/entity\/(\d+)\/show$/,
    label: (m) => `Entity ${m[1]}`,
  },
  {
    pattern: /^\/product_type\/(\d+)\/show$/,
    label: (m) => `Product type ${m[1]}`,
  },
  // Child resources (flat URLs)
  {
    pattern: /^\/controllable_unit_suspension\/(\d+)\/show$/,
    label: (m) => `Suspension ${m[1]}`,
  },
  {
    pattern: /^\/controllable_unit_service_provider\/(\d+)\/show$/,
    label: (m) => `Service provider ${m[1]}`,
  },
  {
    pattern: /^\/technical_resource\/(\d+)\/show$/,
    label: (m) => `Technical resource ${m[1]}`,
  },
  {
    pattern: /^\/service_providing_group_membership\/(\d+)\/show$/,
    label: (m) => `Membership ${m[1]}`,
  },
  {
    pattern: /^\/service_providing_group_grid_prequalification\/(\d+)\/show$/,
    label: (m) => `Grid prequalification ${m[1]}`,
  },
  {
    pattern: /^\/service_providing_group_product_application\/(\d+)\/show$/,
    label: (m) => `Product application ${m[1]}`,
  },
  {
    pattern: /^\/service_providing_group_grid_suspension\/(\d+)\/show$/,
    label: (m) => `Grid suspension ${m[1]}`,
  },
  {
    pattern: /^\/service_providing_group_product_suspension\/(\d+)\/show$/,
    label: (m) => `Product suspension ${m[1]}`,
  },
  {
    pattern: /^\/entity_client\/(\d+)\/show$/,
    label: (m) => `Client ${m[1]}`,
  },
  // History pages (flat URLs)
  {
    pattern: /^\/([a-z_]+)_history$/,
    label: (m) => `${historyLabel(m[1])} history`,
  },
  {
    pattern: /^\/([a-z_]+)_history\/(\d+)\/show$/,
    label: (m) => `${historyLabel(m[1])} history ${m[2]}`,
  },
  // Top-level list pages (fallbacks)
  {
    pattern: /^\/service_providing_group$/,
    label: () => "Service providing groups",
  },
  {
    pattern: /^\/controllable_unit$/,
    label: () => "Controllable units",
  },
  {
    pattern: /^\/accounting_point$/,
    label: () => "Accounting points",
  },
  { pattern: /^\/party$/, label: () => "Parties" },
  { pattern: /^\/entity$/, label: () => "Entities" },
  { pattern: /^\/product_type$/, label: () => "Product types" },
];

export function getLabelForPath(pathname: string): string | undefined {
  for (const { pattern, label } of ROUTE_LABELS) {
    const match = pathname.match(pattern);
    if (match) return label(match);
  }
}
