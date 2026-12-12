# Project Rules

## Language

- Code, comments, commit messages and docs in English.
- Reply to me in the language I write in.

## Project

- GameNotif: Android reminder app for games (daily resets, claim cooldowns, deadlines, resource recharge) with its own backend. The full plan lives in `PLAN.md`; read it at the start of every chat.
- Modules: `core/` (pure Kotlin logic, no Android imports), `app/` (Android, Jetpack Compose), `server/` (Ktor + PostgreSQL).
- `core/` is shared by `app/` and `server/`; task-type logic is written once there.

## Comments

- File header: max 1-4 lines answering "Why does this file exist?". No examples, lists, or history.
- Comment only the WHY or non-obvious logic, never the WHAT.
- If the function/variable name already says it, no comment.
  - Bad: `// toggles menu` above `toggleMenu(...)`
- One line per comment. No KDoc `/** */`.
- Don't comment self-explanatory types/classes.
- When in doubt, don't comment.
- When editing existing code, don't add or expand comments beyond the request.

## Output economy

- No preamble, no recap of what you just did, no "I'll now..." narration.
- Final reply: max 3 lines unless I ask for detail.
- Don't re-print whole files; use targeted edits.
- Don't explain code unless I ask.
- Don't create extra files (docs, READMEs, tests, examples) unless requested.

## Scope discipline

- Do only what was asked. No drive-by refactors, renames, or reformatting.
- If a request is ambiguous, ask one short question before coding.
- Report unrelated issues you notice in one line; don't fix them.

## Code quality

- Match existing patterns, naming, and folder structure before introducing new ones.
- Prefer small modular files; split past ~150 lines, hard cap ~300.
- No new dependencies without asking. No linter or formatter unless I ask.
- No dead code, no commented-out code, no TODOs left behind.
- Handle errors explicitly; no silent catch blocks.
- Anything that can be computed in code stays in code.
- All times are stored in UTC; time zones apply only when computing or showing a next-fire time.
- Alarms must survive app kills and reboots: reschedule on `BOOT_COMPLETED`, never rely on a running process.

## Do not touch

- `.env*`, `local.properties`, keystores and signing configs: never read, print or commit.
- `build/`, `.gradle/`, `.idea/`: build output and cache.

## Workflow

- Two phases: working version first, refactor only after I confirm.
- Follow the phase order in `PLAN.md`; work on one phase at a time and list the criteria met and pending at the end.
- Run build, tests and typecheck only right before a push, and fix failures before pushing. Don't run them during work or before a commit unless I ask.
- Delegate smaller tasks to subagents without waiting for me to ask. Use only Haiku, Sonnet or Opus, effort `high` at most; pick the lowest model and effort that can do the task well.

## Git

- Conventional commits (feat:, fix:, refactor:, chore:, docs:)
- Scope in parentheses, lowercase: `core`, `app`, `server`; general config has no scope (`repo`).
- Descriptions init in Caps
- No body if is not a breaking change
- File names in a commit description go in double quotes (e.g. `fix(app): Add reboot receiver in "BootReceiver.kt"`).
- Never commit .env or secrets
- Never commit or push unless I ask
- e.g. "feat(core): Add recharge time calculation"
