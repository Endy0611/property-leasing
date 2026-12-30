// PreToolUse (Bash, PowerShell): stops commands that destroy data or history, or print secrets.
// This catches mistakes. It is not a security boundary.
import { decide, readInput } from "./lib.mjs";

const input = await readInput();
const command = input.tool_input?.command ?? "";

const deny = [
  [/\bgit\b[^;&|\n]*\bpush\b[^;&|\n]*(\s--force(?!-with-lease)\b|\s-[a-z]*f\b|\s\+\w)/i, "Force push rewrites shared history."],
  [/\bflyway\w*[^;&|\n]*\bclean\b|\bflywayClean\b/i, "Flyway clean drops the whole schema."],
  [/\bdocker(-compose|\s+compose)\b[^;&|\n]*\bdown\b[^;&|\n]*(\s-v\b|\s--volumes\b)/i, "This deletes the database and file storage volumes."],
  [/\bdocker\s+volume\s+(rm|prune)\b|\bdocker\s+system\s+prune\b[^;&|\n]*--volumes/i, "This deletes Docker volumes, which hold the database."],
  [/\bdrop\s+(database|schema)\b/i, "This drops a database or schema."],
  [/\b(cat|less|more|head|tail|type|gc|get-content|grep|rg|select-string)\b[^;&|\n]*[\s/\\"'](\.env)(?!\.(example|sample|template))(\.[\w.-]+)?(?=["'\s;|&)]|$)/i, "This prints a file that holds secrets."],
];

const ask = [
  [/\bgit\b[^;&|\n]*\b(reset\s+[^;&|\n]*--hard|clean\s+[^;&|\n]*-[a-z]*f|checkout\s+(--\s+)?\.(\s|$)|restore\s+[^;&|\n]*\.(\s|$)|branch\s+[^;&|\n]*-D\b)/, "This throws away work that git may not be able to bring back."],
  [/\bgit\b[^;&|\n]*\bpush\b[^;&|\n]*--force-with-lease/i, "This rewrites the remote branch."],
  [/\b(truncate\s+(table\s+)?\w|delete\s+from\s+\w)/i, "This deletes rows. Check which database it runs on."],
  [/\brm\s+(-\w*r\w*|--recursive)\b|\bremove-item\b[^;&|\n]*-recurse|\b(rd|rmdir)\s+\/s/i, "This deletes a whole folder."],
  [/(\brm\b|\bmv\b|\bsed\s+-\w*i|\bremove-item\b|\bmove-item\b|\brename-item\b|\bset-content\b|\btee\b|>)[^;&|\n]*\bV\d[\w.]*__[\w.-]+\.sql/i, "This changes a Flyway migration. Applied migrations must never change."],
  [/(\brm\b|\bmv\b|\bsed\s+-\w*i|\bremove-item\b|\bset-content\b|\btee\b|>)[^;&|\n]*\.claude[/\\](settings|hooks)/i, "This changes a guardrail file."],
];

for (const [pattern, reason] of deny) {
  if (pattern.test(command)) decide("deny", `${reason} If it is really needed, ask the user to run it.`);
}
for (const [pattern, reason] of ask) {
  if (pattern.test(command)) decide("ask", reason);
}
