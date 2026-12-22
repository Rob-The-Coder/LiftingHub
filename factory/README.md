# Factory

A software factory for LiftingHub. Scripts handle the deterministic stages; agents do the judgment;
every job ends as a pull request.

- Run a feature: open a DeepSeek harness session and run `/factory next`
  (first backlog item), `/factory <feature>` (ad hoc), or `/factory run`
  (drain the backlog, `concurrency` jobs at a time).
- Write a backlog item: `/factory backlog <feedback>` — a backlog-writer
  checks the app, the reference captures/source and the emulator, updates
  `DESIGN.md` when a rule is wrong, writes the entry at the head of the
  unchecked queue, and commits/pushes those docs; then run `/factory next`.
- Talk to it: `/factory <anything>` — status questions, feedback on a job that
  escalated, answers to intake's questions, rejections.
- Watch it: `cd factory && python3 -m http.server 8000`, then open
  http://localhost:8000/dashboard.html.
- Tune it: `factory/config.json` (concurrency, rounds, reviewer routing,
  protected paths).
- Change the loop: edit `.dsh/skills/factory/SKILL.md` (the diagram is the
  loop). Change an agent: edit `.dsh/agents/<name>.md`.

## How a job runs

1. **Claim.** `/factory next` claims the first `- [ ]` line of
   `factory/backlog.md` (`- [x] <item> → <job-id>` once created).
2. **intake** reads the quoted feature and decides ACCEPT / NEEDS-INFO /
   REJECT, rates risk and surfaces (`ui`, `security`).
3. **route** maps risk + surfaces to the reviewers and models via
   `config.json` — a low-risk, non-UI job runs a single code reviewer.
4. A **worktree** is created at `.worktrees/<job-id>` on `factory/<job-id>`.
5. **spec-writer** turns intake's scope into `spec.md` with testable criteria.
6. **builder** implements it, pushes, and opens a draft PR.
7. **gate** runs `factory/checks.sh` (compile, lint, unit tests) before any
   reviewer; a failing build goes straight back to the builder.
8. **reviewers** read the diff in parallel; a UI job also routes a **reference**
   reviewer that checks measured parity against the local reference captures and
   source (`review-reference.md`). CHANGES sends it back through the gate, at
   most `max_rounds` rounds.
9. **approver** merges what it would merge itself (`gh pr merge`) and
   escalates the rest: the PR is marked ready for you, and merging it is your
   approval.

`jobs/` is gitignored runtime state: one folder per job, holding its
`job.json` (written only by `factory/bin/job`), the quoted feature, intake's
decision, spec, build notes, per-round check logs, reviews, screenshots and
decision. Finished jobs stay there; delete a job's folder to retry a rejected
item.

Cost per job is optional: set `transcripts_dir` and `prices_usd_per_mtok` in
`config.json` and the dashboard shows the API-equivalent price when the
harness writes Claude-Code-style subagent transcripts; otherwise it shows a
dash.

## Writing a backlog entry

Use `/factory backlog <feedback>` between jobs for feedback, fixes or features
you want queued rather than built immediately. The orchestrator writes the text
verbatim to ignored `factory/jobs/backlog/<request-id>/request.md` and spawns
the `backlog-writer` agent in the main checkout. It checks the current app code,
the reference captures/source and the emulator when available, writes a
detailed backlog entry into the unchecked queue, corrects `DESIGN.md` only when
one of its rules is wrong, and commits/pushes those two docs to `origin/main`.
It never changes app code. Its result is in `report.md` beside the request.

A backlog-writer runs only when no factory job is in flight, since it uses the
shared emulator and the main checkout. After it reports DONE, the new item is
on `origin/main` and `/factory next` can run it.
