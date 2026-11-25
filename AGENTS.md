# DSpace 8 to 10.1 migration

## Objective

Migrate the intentional local functionality and configuration from `gub-dspace-8_x` to `gub-dspace-10.1`, using upstream DSpace 10.1 as the architectural and behavioural baseline. Preserve local requirements, not necessarily their original implementation.

## Branches and migration documents

- Source: `gub-dspace-8_x` (reference only; do not modify).
- Target: `gub-dspace-10.1` (implementation branch).
- Migration plan and progress log: [`dspace-10-migration.md`](./dspace-10-migration.md).
- Discover the actual upstream remotes, refs, release tags and source baseline from repository evidence. Do not assume remote names or that the source branch diverged from a particular DSpace 8 release.
- Verify the target baseline and existing target changes before modifying code. Never reset or overwrite existing work to establish a baseline.

## Phase 1: analysis and planning

If the migration plan does not exist, create it before starting implementation. If it already exists, read it and reconcile it with the current repository state.

1. Inspect Git status, remotes, branches, tags, commit history and ancestry. Determine whether this repository contains the DSpace backend, frontend, or both.
2. Identify the upstream DSpace 8 baseline and the upstream DSpace 10.1 release commit. Record exact refs and commit hashes, supporting evidence and any uncertainty.
3. Inventory intentional local changes using commit history and cumulative tree differences against an appropriate upstream baseline. Account for upstream merges, cherry-picks, backports, reverted changes and changes already present upstream. Do not assume that every commit or file difference is a local customization.
4. Inspect the DSpace 10.1 implementation of each affected subsystem. Determine how the local requirement can be met using current APIs, configuration, extension points and architectural conventions.
5. Write a concrete, dependency-ordered migration plan with stable task IDs, affected files/components, rationale, proposed implementation, risks, acceptance criteria and validation commands. Identify cross-repository or deployment dependencies explicitly.
6. Do not implement production changes during planning. Only create or update the migration plan and other explicitly authorized planning documents. Report blockers and unresolved decisions.

## Phase 2: implementation

Begin only when the user authorizes implementation. Read the plan at the start of each session. Continue from the first eligible incomplete task, taking dependencies and existing work into account.

- Verify that the checked-out branch is `gub-dspace-10.1` before editing implementation files.
- Preserve upstream DSpace 10.1 behaviour unless an identified local requirement justifies a change.
- Prefer supported configuration and extension points to core modifications. Keep local patches small and idiomatic for the target version.
- Do not blindly cherry-pick, merge or copy DSpace 8 files. Cherry-pick isolated commits only when compatibility and scope have been established.
- Preserve relevant security, authorization, validation, accessibility, localization and data-integrity behaviour. Do not disable checks merely to make tests pass.
- Avoid unrelated refactoring, dependency upgrades, formatting churn and generated-file changes.
- Inspect adjacent code, tests and version-specific build configuration before implementing a task. Do not assume old APIs or build commands remain valid.
- Work through coherent groups of related tasks without stopping after every minor change. Proceed autonomously through routine implementation and validation within granted permissions.
- Stop for genuinely blocking issues, material changes in intended functionality, destructive actions, required credentials, or decisions with substantial security/data-loss consequences. Record non-blocking uncertainties and continue with independent work.
- Do not bypass sandbox restrictions, install dependencies without required authorization, access production systems, or expose secrets. Use existing repository tooling and documented build procedures.

## Validation

For each task or coherent group of tasks:

- Inspect the diff for correctness, unintended changes and upstream compatibility.
- Run relevant tests, build, lint or type checks using commands appropriate to this repository and DSpace 10.1.
- Add or adapt focused regression tests for local functionality where practical.
- Check integration contracts between backend and frontend, configuration, deployment and database migrations where applicable. Never test destructive database operations against production or unknown databases.
- Distinguish verified success, failed checks and checks not run. Record exact commands and meaningful results; never claim unexecuted tests passed.
- If validation is blocked, record the reason and remaining verification requirements. Do not mark the task fully complete.

## Plan maintenance and progress

Treat `dspace-10-migration.md` as the durable migration record. Update it alongside implementation changes, not just at the end of a session.

- Use task states: `TODO`, `IN PROGRESS`, `IMPLEMENTED - VALIDATION PENDING`, `DONE`, `BLOCKED`, `NOT NEEDED`.
- Only use `DONE` when the task's acceptance criteria and required validation are satisfied. Explain `NOT NEEDED` with evidence.
- Record implementation decisions, changed files, tests, unresolved issues and dependencies. Preserve task IDs and completed-task history.
- Revise the plan when new evidence invalidates an assumption; explain substantial deviations.
- At the end of a work session, summarize completed work, validation results, outstanding blockers and the next eligible tasks.

## Git and workspace safety

- Preserve existing user changes, including uncommitted work. Do not discard, stash, overwrite or incorporate unrelated changes without authorization.
- Do not modify the source branch or upstream refs. Do not force-push, rebase shared history, reset destructively, or delete branches.
- Do not create commits or push changes unless explicitly authorized by the user. When authorized, use focused commits with descriptive messages and include corresponding plan updates.
- Never commit credentials, local secrets, sensitive data or machine-specific configuration.
