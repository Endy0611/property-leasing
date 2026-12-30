// SessionStart: tells Claude where the work stopped, so a new session needs no long story.
import { execFileSync } from "node:child_process";
import { existsSync, readFileSync } from "node:fs";
import path from "node:path";

const root = process.env.CLAUDE_PROJECT_DIR ?? process.cwd();
const at = (...parts) => path.join(root, ...parts);
const lines = [];

for (const app of ["property-leasing-api", "property-leasing-web"]) {
  if (!existsSync(at(app))) {
    lines.push(`${app}: folder not created yet.`);
    continue;
  }
  try {
    const status = execFileSync("git", ["-C", at(app), "status", "--short", "--branch"], {
      encoding: "utf8",
      stdio: ["ignore", "pipe", "ignore"],
      timeout: 5000,
    }).trimEnd().split("\n");
    lines.push(`${app}: ${status[0].replace("## ", "branch ")}, ${status.length - 1} changed files.`);
  } catch {
    lines.push(`${app}: git status is not available.`);
  }
}

if (!existsSync(at("PROPERTY_LEASING_MASTER_PROMPT.md"))) lines.push("Master prompt not found in the root folder.");

if (existsSync(at(".agents/board.md"))) {
  const columns = {};
  let column = "";
  for (const line of readFileSync(at(".agents/board.md"), "utf8").split(/\r?\n/)) {
    const heading = line.match(/^## (\w+)/);
    if (heading) column = heading[1];
    const card = line.match(/^### (C-\d+ .+)/);
    if (card && column) (columns[column] ??= []).push(card[1]);
  }
  for (const name of ["Doing", "Review"]) if (columns[name]?.length) lines.push(`${name}: ${columns[name].join("; ")}`);
  if (columns.Ready?.length) lines.push(`Ready: ${columns.Ready.length} cards, next is ${columns.Ready[0]}`);
}

console.log(lines.join("\n"));
