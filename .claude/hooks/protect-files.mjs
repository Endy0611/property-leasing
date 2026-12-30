// PreToolUse (Edit, Write, NotebookEdit): protects secrets, applied migrations and guardrail files.
import { execFileSync } from "node:child_process";
import { existsSync } from "node:fs";
import path from "node:path";
import { decide, readInput } from "./lib.mjs";

const input = await readInput();
const tool = input.tool_input ?? {};
const raw = tool.file_path ?? tool.notebook_path;
if (!raw) process.exit(0);

const file = path.resolve(input.cwd ?? process.cwd(), raw);
const slashed = file.replaceAll("\\", "/");
const name = path.basename(file);
const text = [tool.content, tool.new_string, tool.new_source].filter(Boolean).join("\n");

// 1. Files that hold secrets.
const isEnvFile = /^\.env($|\.)/i.test(name) && !/\.(example|sample|template)$/i.test(name);
if (isEnvFile || /\.(pem|key|p12|pfx|jks|keystore)$/i.test(name)) {
  decide("deny", `${name} can hold secrets. Put a blank placeholder in .env.example and ask the user to fill in the real file.`);
}

// 2. Secrets written into any file.
if (/-----BEGIN (RSA |EC |OPENSSH )?PRIVATE KEY-----/.test(text) || /\beyJ[\w-]{15,}\.eyJ[\w-]{15,}\.[\w-]{15,}/.test(text)) {
  decide("deny", "This text contains a private key or a signed token. Read it from the environment instead.");
}
if (!/\.mdx?$/i.test(name) && /NEXT_PUBLIC_\w*(SECRET|TOKEN|PASSWORD|PRIVATE|JWT)/i.test(name + text)) {
  decide("deny", "A NEXT_PUBLIC_ variable is sent to every browser. Keep this value on the server.");
}
if (/application-prod\.ya?ml$/i.test(name) && /(password|secret)[ \t]*:[ \t]*(?!\$\{)\S+/i.test(text)) {
  decide("deny", "application-prod.yml must read passwords and secrets from environment variables, like ${DB_PASSWORD}.");
}

// 3. Flyway migrations. One that is on the main branch must never change.
if (/^V\d[\w.]*__.+\.sql$/i.test(name) && existsSync(file)) {
  const dir = path.dirname(file);
  const git = (...args) => {
    try {
      return execFileSync("git", ["-C", dir, ...args], { encoding: "utf8", stdio: ["ignore", "pipe", "ignore"] }).trim();
    } catch {
      return null;
    }
  };
  if (git("rev-parse", "--is-inside-work-tree") !== "true") {
    decide("ask", `${name} already exists and git cannot show whether it was applied. Edit it only if it never ran on a shared database.`);
  }
  for (const ref of ["origin/HEAD", "origin/main", "origin/master", "main", "master"]) {
    if (git("cat-file", "-e", `${ref}:./${name}`) !== null) {
      decide("deny", `${name} is on ${ref}. Changing an applied migration breaks the Flyway checksum. Add a new migration with the next version.`);
    }
  }
  if (git("cat-file", "-e", `HEAD:./${name}`) !== null) {
    decide("ask", `${name} is committed on this branch. Edit it only if it never ran on a shared database.`);
  }
}

// 4. Guardrail files need the user's yes each time.
if (/\/\.claude\/(settings[^/]*\.json|hooks\/)/i.test(slashed) || /\/\.github\/workflows\//i.test(slashed) || /^(\.mcp\.json|CODEOWNERS|Jenkinsfile)$/i.test(name)) {
  decide("ask", `${name} is a guardrail file. Approve only if you asked for this change.`);
}
