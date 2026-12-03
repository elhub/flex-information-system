// the base URL of the Flexibility Information System, as configured at runtime or at build time
export const serverURL: string =
  window.env.VITE_FLEX_URL ?? import.meta.env.VITE_FLEX_URL;
