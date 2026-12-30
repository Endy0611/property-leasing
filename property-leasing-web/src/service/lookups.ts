import "server-only";
import { RESOURCES, type Option, type ResourceDef } from "@/lib/resources";
import { lookupOptions } from "@/service/resource";

/** Dropdown options for every lookup field of a resource, keyed by field name. */
export async function loadLookups(def: ResourceDef): Promise<Record<string, Option[]>> {
  const entries = await Promise.all(
    def.fields.filter((f) => f.type === "lookup" && f.lookup).map(async (f) => [f.name, await lookupOptions(RESOURCES[f.lookup!])] as const),
  );
  return Object.fromEntries(entries);
}
