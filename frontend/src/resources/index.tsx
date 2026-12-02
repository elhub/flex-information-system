/**
 * Main resources index - exports all resource factories
 * This enables better code organization
 */

import { JSX } from "react";
import { createEntityResources } from "./entityResources";
import { createPartyResources } from "./partyResources";
import { createControllableUnitResources } from "./controllableUnitResources";
import { createServiceProvidingGroupResources } from "./serviceProvidingGroupResources";
import { createServiceProviderResources } from "./serviceProviderResources";
import { createProductResources } from "./productResources";
import { createSystemResources } from "./systemResources";
import { Permissions } from "../auth/permissions";
import { createAccountingPointResources } from "./accountingPointResources";

/**
 * Creates all resources based on user permissions
 */
export const createAllResources = (permissions: Permissions) => {
  const resources: JSX.Element[] = [];

  const apResources = createAccountingPointResources(permissions);
  resources.push(...apResources);

  // Entity resources
  resources.push(...createEntityResources(permissions));

  // Party resources
  resources.push(...createPartyResources(permissions));

  // Controllable Unit resources
  const cuResources = createControllableUnitResources(permissions);
  resources.push(...cuResources);

  // Service Providing Group resources
  const spgResources = createServiceProvidingGroupResources(permissions);
  resources.push(...spgResources);

  // Service Provider resources
  const spResources = createServiceProviderResources(permissions);
  resources.push(...spResources);

  // Product resources
  const productResources = createProductResources(permissions);
  resources.push(...productResources);

  // System resources
  const systemResources = createSystemResources(permissions);
  resources.push(...systemResources);

  return resources;
};
