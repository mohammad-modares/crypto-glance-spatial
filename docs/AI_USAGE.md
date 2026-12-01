# AI Usage — Crypto Glance Spatial (PICO Space Program)

Required disclosure for the **Best Use of Agentic Workflow** and
**Best Use of Frontier Models** categories: which AI tools/models were used,
and how. Prompt logs / chat history are kept from day one and can be provided
on request.

## Tools used

| Tool / model | Role |
|---|---|
| **Rio (Muse Spark)** — coding agent | Scaffolding, Gradle setup, data layer (CoinGecko client, repository), Compose panels, unit tests, README/TESTING docs. All code in this repo in Phase 1 was written by Rio from the plan in `PLAN.md`, then built and verified with `./gradlew assembleDebug` + unit tests. |
| **PICO CLI 0.5.0** (planned) | Agent-driven setup, build and emulator launch on the developer's laptop. |
| **Firebase AI Logic / Gemini** (planned, milestone 3) | The in-app AI brief panel: a one-paragraph market brief generated from the live numbers. Reuses the `crypto-glance-hybrid` Firebase project from BuildHybridAI. The brief never invents numbers; a failed source is reported as unavailable. |

## What the human did

Mohammad Modares (solo entrant) wrote the plan's concept and decisions,
created the PICO Developer Console organisation (`blackatlas`), completed
identity certification, created the GitHub repo, and runs the emulator,
demo video and submission himself. He reviews every change before it ships.

## What the agent did not do

- No credentials, keys or seed phrases were ever handled by the agent.
- No paid tools, licences or credits were used (standing rule: no paid
  entry, no paid credits).
- Nothing was submitted to PICO/Devpost by the agent — build only.
- No data was invented: every number on screen comes from a named public
  source (CoinGecko) with an as-of time; failed sources show "Unavailable".

## Prompt-log note

Phase 1 was built in a single agent session on 1 Dec 2026 from
`~/workspace/hackathons/pico/PLAN.md` (concept A: Crypto Glance Spatial).
The session history is the prompt log for this phase.
