import {
  Admin,
  CustomRoutes,
  ResourceContextProvider,
  LayoutProps,
  localStorageStore,
} from "react-admin";

import { DataProvider } from "ra-core";

import { HashRouter, Route, Routes } from "react-router-dom";
import { apiURL, httpClient } from "./httpConfig";

import { authProvider } from "./auth";
import { handleAuthError, retryUnlessAuthError } from "./auth/handleAuthError";
import { elhubTheme } from "./theme";
import { LoginPage } from "./LoginPage";
import { AssumePartyPage } from "./AssumePartyPage";
import { NotificationSettingsPage } from "./party_membership_setting/NotificationSettingsPage";
import { PrivacyPolicyPage } from "./privacy-policy/PrivacyPolicyPage";
import { MutationCache, QueryCache, QueryClient } from "@tanstack/react-query";

import { createAllResources } from "./resources";

import { Dashboard } from "./dashboard/Dashboard";
import { ReactQueryDevtools } from "@tanstack/react-query-devtools";

import postgrestRestProvider, {
  IDataProviderConfig,
  defaultPrimaryKeys,
  defaultSchema,
} from "@raphiniert/ra-data-postgrest";

import { useI18nProvider } from "./intl/intl";
import { Header } from "./components/Header/Header";
import { LogoutFailedNotice } from "./components/LogoutFailedNotice";

const config: IDataProviderConfig = {
  apiUrl: apiURL,
  httpClient: httpClient,
  defaultListOp: "eq",
  primaryKeys: defaultPrimaryKeys,
  schema: defaultSchema,
};

const postgrestDataProvider = postgrestRestProvider(config);

// Some API resources that are not backed by a DB table have no IDs in their
// rows. For such cases to work properly, the getList must be overriden so that
// we add a dummy ID there and satisfy internal React Admin typing constraints.
// cf https://github.com/marmelab/react-admin/blob/27dccfb8519de551ef7e236355860aacef36ef56/packages/ra-core/src/types.ts#L12-L15
const dataProvider: DataProvider = {
  ...postgrestDataProvider,
  getList: (resource, params) =>
    postgrestDataProvider.getList(resource, params).then((response) => {
      const newData = response.data.map((record, i) =>
        record?.id ? record : { ...record, id: i },
      );
      return { ...response, data: newData };
    }),
  // Forms send null for cleared optional fields (needed on update to clear a value).
  // On create, omit them so database defaults apply.
  create: (resource, params) =>
    postgrestDataProvider.create(resource, {
      ...params,
      data: Object.fromEntries(
        Object.entries(params.data).filter(([, v]) => v !== null),
      ),
    }),
};

const Layout = ({ children }: LayoutProps) => (
  <>
    <Header />
    <LogoutFailedNotice />
    <div className="py-8 px-6 ">{children}</div>
    <ReactQueryDevtools initialIsOpen={false} />
  </>
);

// shared QueryClient instance used by both the Admin component and the auth
// provider (allows auth provider to invalidate permissions cache after
// checkAuth populates local storage). Errors from queries and mutations that
// do not go through React-Admin are checked by the auth provider as well.
const onError = (error: unknown) =>
  handleAuthError(error, auth, () => queryClient.clear());

const queryClient: QueryClient = new QueryClient({
  defaultOptions: { queries: { retry: retryUnlessAuthError } },
  queryCache: new QueryCache({ onError }),
  mutationCache: new MutationCache({ onError }),
});

const auth = authProvider(queryClient);

export const App = () => {
  return (
    <HashRouter>
      <Routes>
        {/* no auth */}
        <Route path="/privacy-policy" element={<PrivacyPolicyPage />} />
        {/* auth */}
        <Route
          path="/*"
          element={
            <Admin
              authProvider={auth}
              i18nProvider={useI18nProvider()}
              dashboard={Dashboard}
              dataProvider={dataProvider}
              disableTelemetry
              layout={Layout}
              loginPage={LoginPage}
              queryClient={queryClient}
              requireAuth={true}
              store={localStorageStore(undefined, "Flex")}
              theme={elhubTheme}
            >
              {(permissions) =>
                permissions.allow ? (
                  <>{createAllResources(permissions)}</>
                ) : null
              }
              <CustomRoutes>
                <Route
                  path="/login/assumeParty"
                  element={
                    <ResourceContextProvider value="party_membership">
                      <AssumePartyPage />
                    </ResourceContextProvider>
                  }
                />
                <Route
                  path="/notification-settings"
                  element={<NotificationSettingsPage />}
                />
              </CustomRoutes>
            </Admin>
          }
        />
      </Routes>
    </HashRouter>
  );
};
