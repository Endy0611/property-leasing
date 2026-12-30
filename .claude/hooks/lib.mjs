// Shared by the hooks. Claude Code sends the event as JSON on standard input.
import { writeSync } from "node:fs";

export async function readInput() {
  let text = "";
  for await (const chunk of process.stdin) text += chunk;
  return JSON.parse(text.replace(/^\uFEFF/, ""));
}

// decision: "deny" stops the call, "ask" shows the user a prompt.
export function decide(decision, reason) {
  // writeSync: the text must be out before exit, also on Windows.
  writeSync(1, JSON.stringify({
    hookSpecificOutput: {
      hookEventName: "PreToolUse",
      permissionDecision: decision,
      permissionDecisionReason: reason,
    },
  }));
  process.exit(0);
}
