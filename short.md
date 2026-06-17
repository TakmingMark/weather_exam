# AI Tools Used

This project was built with the help of AI tooling, as permitted by the assignment. This file
describes which tools were used and how they helped.

## Tool

- **Claude Code** (Anthropic's CLI coding agent, running Claude Opus) — used throughout
  development as a pair-programming assistant in the terminal.

## How it helped

- **Architecture & design discussion** — talking through Clean Architecture layering, the
  module dependency graph, where Hilt bindings get aggregated, and why the network layer depends
  on the domain interface rather than the data implementation.
- **Project structuring & modularisation** — setting up the `build-logic/` convention plugins,
  the Gradle version catalog, and the multi-module layout (`:core:*`, `:feature:*`).
- **Code scaffolding** — generating ViewModels, use cases, repository interfaces and
  implementations, DTOs/mappers, the OkHttp API-key interceptor, and Jetpack Compose screens,
  which were then reviewed and adjusted by hand.
- **Tests** — drafting JUnit 5 / MockK / Turbine unit tests for the ViewModels, the
  daily-forecast aggregator, the use cases, the mappers and the interceptor.
- **Documentation** — drafting this file and the `README.md`.

## What stayed under human control

All architectural decisions, the feature scope, the tech-stack choices, and the final review of
every change were made and verified by me. The AI accelerated implementation and was used as a
reviewer/sounding board, not as a replacement for understanding the code.
