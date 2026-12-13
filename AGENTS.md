# Instructions for Coding Agents

This project uses the [Kotlin Toolchain](https://kotlin-toolchain.org/) (a dedicated build tool for Kotlin) through
the `./kotlin` wrapper.
Run `./kotlin --help` to see the available commands, or `./kotlin <command> --help` for command-specific options.

## Layout

- `artifacts-mmo-client/` — the KMP library. Generated sources (Fabrikt, from `openapi/artifacts-mmo-openapi.json`)
  are contributed by the `fabrikt-openapi-generator` plugin and compiled together with the hand-written sources in `src/`.
  Do not edit generated sources; change the plugin configuration instead.
- `plugins/fabrikt-openapi-generator` — local Kotlin Toolchain plugin that drives spec updates and code generation.

## OpenAPI workflow

- `./kotlin do updateSpec` re-downloads the OpenAPI spec from the live API into the checked-in
  `openapi/artifacts-mmo-openapi.json` (on demand only, never part of the build).
- Code regeneration happens automatically during `./kotlin build` when the spec changes.
- The plugin's settings live in `plugins/fabrikt-openapi-generator`
  and can be overridden per-module under `plugins:` in `module.yaml`.
