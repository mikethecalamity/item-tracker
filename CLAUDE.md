# Subscription Tracker

A personal Android app (Kotlin, Jetpack Compose) that tracks how long household items last. You (the main session) plan, build, and
give final sign-off. The rules you need are in the project's files, next to what they're about. The agents are fresh eyes on a
finished change.

## Where the rules are

| File                                                | What's in it                                                           |
| --------------------------------------------------- | ---------------------------------------------------------------------- |
| `SPEC.md`                                           | The main rules, and which `docs/spec/` file covers the topic you're on |
| `app/src/main/java/com/itemtracker/app/CLAUDE.md`    | Calculations, saved data, sync, permissions                            |
| `app/src/main/java/com/itemtracker/app/ui/CLAUDE.md` | Read before building or changing a screen                              |
| `docs/spec/releases.md`                             | Read before changing the version, signing or the updater               |
| `TODO.md`                                           | Open work                                                              |

## Commands

- Tests: `./gradlew test`. Build: `./gradlew assembleDebug`.
- Both need the Android SDK (platform 36) and `ANDROID_HOME`. Every push to `main` runs the tests too.
- **A push to `main` with a new number in `version.txt` publishes a release** to people's phones. Change it only to release.

## The reviewers

None of them edits files, except docs-keeper, which edits only docs.

| Agent                | Model  | Use for                                                      |
| -------------------- | ------ | ------------------------------------------------------------ |
| code-reviewer        | haiku  | Every change                                                 |
| security-reviewer    | sonnet | Changes to input, saved data, network, permissions, updater  |
| performance-reviewer | sonnet | Screens, saving, sync, pictures, anything slow               |
| test-runner          | haiku  | Running tests and reporting failures                         |
| docs-keeper          | sonnet | Every change, last: fixes the docs it made wrong             |

Run the ones a change needs side by side, never more than 6 agents at once.

## How work goes

**Feature or cleanup:** read the topic's spec → build it with its tests → checks → reviewers → fix what they found → docs-keeper → commit it
all together.

**Bug:** reproduce it and find the root cause, look for the same mistake elsewhere, fix it, and add a test that would have caught it.

## Rules

- Never let two agents edit the same file.
- Give each agent the specific files and goal in its prompt; they don't see this conversation.
- Verify reports before acting on them. Haiku agents can be wrong.
- Work isn't done until the tests pass and code-reviewer has no "Must fix" items. Fix the "Should fix" items and nitpicks too; for one
  that's wrong or would make things worse, tell Mike why it was left.
- Keep the spec current: every change to what the app does, and every decision Mike makes, goes in its topic's file under `docs/spec/`
  with the same commit.
- Code style: `else` and `catch` start a new line, lines stay within 120 characters, and every function that isn't private has KDoc
  with its `@param`s.

@.claude/pstack-models.md
