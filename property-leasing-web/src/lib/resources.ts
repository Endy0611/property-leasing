/**
 * One definition per resource. The same names as the API paths, DB tables and docs.
 * The generic screens (list, create, edit, delete) are built from this.
 */
export type FieldType = "text" | "email" | "textarea" | "number" | "date" | "month" | "select" | "lookup" | "password";
export type ResourceKey = "property-types" | "owners" | "agents" | "tenants" | "properties" | "leases" | "payments" | "users" | "roles";

export interface Option {
  value: string;
  label: string;
}

export interface FieldDef {
  name: string;
  label: string;
  type: FieldType;
  required?: boolean;
  maxLength?: number;
  min?: number;
  step?: number;
  options?: Option[];
  /** For type "lookup": the resource whose records fill the dropdown. */
  lookup?: ResourceKey;
  hint?: string;
  /** How the form value is sent: "boolean" for true/false selects, "idList" for a lookup that sends [id]. */
  cast?: "boolean" | "idList";
}

export interface ColumnDef {
  key: string;
  label: string;
  format?: "text" | "date" | "month" | "money" | "badge" | "number" | "list" | "yesno";
}

export interface ResourceDef {
  key: ResourceKey;
  /** Permission prefix, e.g. LEASE gives LEASE:READ. */
  permission: string;
  singular: string;
  plural: string;
  searchHint: string;
  fields: FieldDef[];
  columns: ColumnDef[];
  sorts: Option[];
  /** Text shown for a record in dropdowns. */
  label: (r: Record<string, unknown>) => string;
  /** Record fields shown on the detail page after the form (read-only, computed by the API). */
  extra?: ColumnDef[];
}

const s = (r: Record<string, unknown>, k: string) => String(r[k] ?? "");

export const PROPERTY_STATUSES: Option[] = [
  { value: "AVAILABLE", label: "Available" },
  { value: "MAINTENANCE", label: "Maintenance" },
];
export const LEASE_STATUSES = ["DRAFT", "ACTIVE", "EXPIRED", "TERMINATED", "CANCELLED"];
export const PAYMENT_METHODS: Option[] = [
  { value: "CASH", label: "Cash" },
  { value: "BANK_TRANSFER", label: "Bank transfer" },
  { value: "CARD", label: "Card" },
  { value: "MOBILE_PAYMENT", label: "Mobile payment" },
];

export const RESOURCES: Record<ResourceKey, ResourceDef> = {
  "property-types": {
    key: "property-types",
    permission: "PROPERTY_TYPE",
    singular: "Property type",
    plural: "Property types",
    searchHint: "Search by name or description",
    fields: [
      { name: "name", label: "Name", type: "text", required: true, maxLength: 80 },
      { name: "description", label: "Description", type: "textarea", maxLength: 255 },
    ],
    columns: [
      { key: "name", label: "Name" },
      { key: "description", label: "Description" },
    ],
    sorts: [{ value: "name", label: "Name" }],
    label: (r) => s(r, "name"),
  },
  owners: {
    key: "owners",
    permission: "OWNER",
    singular: "Owner",
    plural: "Owners",
    searchHint: "Search by name, email or phone",
    fields: [
      { name: "fullName", label: "Full name", type: "text", required: true, maxLength: 120 },
      { name: "email", label: "Email", type: "email", maxLength: 150 },
      { name: "phone", label: "Phone", type: "text", maxLength: 30 },
      { name: "address", label: "Address", type: "text", maxLength: 255 },
    ],
    columns: [
      { key: "fullName", label: "Name" },
      { key: "email", label: "Email" },
      { key: "phone", label: "Phone" },
    ],
    sorts: [{ value: "fullName", label: "Name" }],
    label: (r) => s(r, "fullName"),
  },
  agents: {
    key: "agents",
    permission: "AGENT",
    singular: "Agent",
    plural: "Agents",
    searchHint: "Search by name, email or licence",
    fields: [
      { name: "fullName", label: "Full name", type: "text", required: true, maxLength: 120 },
      { name: "email", label: "Email", type: "email", maxLength: 150 },
      { name: "phone", label: "Phone", type: "text", maxLength: 30 },
      { name: "licenseNo", label: "Licence number", type: "text", required: true, maxLength: 40 },
    ],
    columns: [
      { key: "fullName", label: "Name" },
      { key: "licenseNo", label: "Licence" },
      { key: "email", label: "Email" },
      { key: "phone", label: "Phone" },
    ],
    sorts: [{ value: "fullName", label: "Name" }],
    label: (r) => `${s(r, "fullName")} (${s(r, "licenseNo")})`,
  },
  tenants: {
    key: "tenants",
    permission: "TENANT",
    singular: "Tenant",
    plural: "Tenants",
    searchHint: "Search by name, email, phone or national ID",
    fields: [
      { name: "fullName", label: "Full name", type: "text", required: true, maxLength: 120 },
      { name: "email", label: "Email", type: "email", maxLength: 150 },
      { name: "phone", label: "Phone", type: "text", maxLength: 30 },
      { name: "nationalId", label: "National ID / passport", type: "text", maxLength: 40 },
    ],
    columns: [
      { key: "fullName", label: "Name" },
      { key: "email", label: "Email" },
      { key: "phone", label: "Phone" },
      { key: "nationalId", label: "National ID" },
    ],
    sorts: [{ value: "fullName", label: "Name" }],
    label: (r) => s(r, "fullName"),
  },
  properties: {
    key: "properties",
    permission: "PROPERTY",
    singular: "Property",
    plural: "Properties",
    searchHint: "Search by code, title, address or city",
    fields: [
      { name: "code", label: "Code", type: "text", required: true, maxLength: 30, hint: "For example PRP-0001" },
      { name: "title", label: "Title", type: "text", required: true, maxLength: 150 },
      { name: "address", label: "Address", type: "text", required: true, maxLength: 255 },
      { name: "city", label: "City", type: "text", required: true, maxLength: 80 },
      { name: "bedrooms", label: "Bedrooms", type: "number", required: true, min: 0, step: 1 },
      { name: "bathrooms", label: "Bathrooms", type: "number", required: true, min: 0, step: 1 },
      { name: "areaSqm", label: "Area (m²)", type: "number", min: 0.01, step: 0.01 },
      { name: "status", label: "Status", type: "select", required: true, options: PROPERTY_STATUSES, hint: "LEASED is computed from active leases" },
      { name: "propertyTypeId", label: "Property type", type: "lookup", lookup: "property-types", required: true },
      { name: "ownerId", label: "Owner", type: "lookup", lookup: "owners", required: true },
    ],
    columns: [
      { key: "code", label: "Code" },
      { key: "title", label: "Title" },
      { key: "city", label: "City" },
      { key: "propertyTypeName", label: "Type" },
      { key: "ownerName", label: "Owner" },
      { key: "effectiveStatus", label: "Status", format: "badge" },
    ],
    sorts: [
      { value: "code", label: "Code" },
      { value: "title", label: "Title" },
      { value: "city", label: "City" },
    ],
    label: (r) => `${s(r, "code")} - ${s(r, "title")}`,
  },
  leases: {
    key: "leases",
    permission: "LEASE",
    singular: "Lease",
    plural: "Leases",
    searchHint: "Search by lease number, property, tenant or agent",
    fields: [
      { name: "leaseNo", label: "Lease number", type: "text", maxLength: 30, hint: "Leave empty to generate (L-000001)" },
      { name: "propertyId", label: "Property", type: "lookup", lookup: "properties", required: true },
      { name: "tenantId", label: "Tenant", type: "lookup", lookup: "tenants", required: true },
      { name: "agentId", label: "Agent", type: "lookup", lookup: "agents", hint: "Agents users always get their own agent" },
      { name: "startDate", label: "Start date", type: "date", required: true },
      { name: "endDate", label: "End date", type: "date", required: true },
      { name: "monthlyRent", label: "Monthly rent", type: "number", required: true, min: 0.01, step: 0.01 },
      { name: "deposit", label: "Deposit", type: "number", min: 0, step: 0.01 },
    ],
    columns: [
      { key: "leaseNo", label: "Lease" },
      { key: "propertyTitle", label: "Property" },
      { key: "tenantName", label: "Tenant" },
      { key: "startDate", label: "Start", format: "date" },
      { key: "endDate", label: "End", format: "date" },
      { key: "monthlyRent", label: "Rent", format: "money" },
      { key: "status", label: "Status", format: "badge" },
    ],
    sorts: [
      { value: "startDate", label: "Start date" },
      { value: "endDate", label: "End date" },
      { value: "leaseNo", label: "Lease number" },
    ],
    label: (r) => `${s(r, "leaseNo")} - ${s(r, "propertyTitle")} / ${s(r, "tenantName")}`,
    extra: [
      { key: "status", label: "Status", format: "badge" },
      { key: "agentName", label: "Agent" },
      { key: "paidTotal", label: "Paid so far", format: "money" },
    ],
  },
  payments: {
    key: "payments",
    permission: "PAYMENT",
    singular: "Payment",
    plural: "Payments",
    searchHint: "Search by payment number, lease or tenant",
    fields: [
      { name: "paymentNo", label: "Payment number", type: "text", maxLength: 30, hint: "Leave empty to generate (P-000001)" },
      { name: "leaseId", label: "Lease", type: "lookup", lookup: "leases", required: true, hint: "Only ACTIVE leases accept payments" },
      { name: "paymentDate", label: "Payment date", type: "date", required: true },
      { name: "periodMonth", label: "Period (month paid for)", type: "month", required: true },
      { name: "amount", label: "Amount", type: "number", required: true, min: 0.01, step: 0.01 },
      { name: "method", label: "Method", type: "select", required: true, options: PAYMENT_METHODS },
      { name: "note", label: "Note", type: "text", maxLength: 255 },
    ],
    columns: [
      { key: "paymentNo", label: "Payment" },
      { key: "leaseNo", label: "Lease" },
      { key: "tenantName", label: "Tenant" },
      { key: "paymentDate", label: "Date", format: "date" },
      { key: "periodMonth", label: "Period", format: "month" },
      { key: "amount", label: "Amount", format: "money" },
      { key: "method", label: "Method", format: "badge" },
    ],
    sorts: [
      { value: "paymentDate", label: "Payment date" },
      { value: "periodMonth", label: "Period" },
      { value: "amount", label: "Amount" },
    ],
    label: (r) => `${s(r, "paymentNo")} - ${s(r, "leaseNo")}`,
  },
  users: {
    key: "users",
    permission: "USER",
    singular: "User",
    plural: "Users",
    searchHint: "Search by name or email",
    fields: [
      { name: "email", label: "Email", type: "email", required: true, maxLength: 150 },
      { name: "fullName", label: "Full name", type: "text", required: true, maxLength: 120 },
      { name: "password", label: "Password", type: "password", maxLength: 72, hint: "Required for a new user (8-72 characters, letters and digits). Leave empty to keep the current password." },
      { name: "roleIds", label: "Role", type: "lookup", lookup: "roles", required: true, cast: "idList" },
      { name: "agentId", label: "Linked agent", type: "lookup", lookup: "agents", hint: "Required for the AGENT role, not allowed for other roles." },
      { name: "enabled", label: "Account", type: "select", required: true, cast: "boolean", options: [{ value: "true", label: "Enabled" }, { value: "false", label: "Disabled" }] },
    ],
    columns: [
      { key: "email", label: "Email" },
      { key: "fullName", label: "Name" },
      { key: "roles", label: "Role", format: "list" },
      { key: "agentName", label: "Agent" },
      { key: "enabled", label: "Enabled", format: "yesno" },
    ],
    sorts: [{ value: "email", label: "Email" }, { value: "fullName", label: "Name" }],
    label: (r) => s(r, "email"),
  },
  roles: {
    key: "roles",
    permission: "ROLE",
    singular: "Role",
    plural: "Roles",
    searchHint: "",
    fields: [],
    columns: [{ key: "name", label: "Name" }],
    sorts: [],
    label: (r) => s(r, "name"),
  },
};

export function getResource(key: string): ResourceDef | undefined {
  return Object.hasOwn(RESOURCES, key) ? RESOURCES[key as ResourceKey] : undefined;
}

/** Sidebar order. */
export const NAV: ResourceKey[] = ["properties", "leases", "payments", "tenants", "owners", "agents", "property-types"];
