# openapi-generator

A local Kotlin Toolchain plugin that generates the multiplatform API client sources from the Artifacts MMO
OpenAPI spec using [Fabrikt](https://github.com/fabrikt-io/fabrikt).

## What it does

- **`updateSpec` command** (`./kotlin do updateSpec`): downloads the live spec from
  `https://api.artifactsmmo.com/openapi.json` into the checked-in `openapi/openapi.json` of the consumer
  module. On demand only — never part of the build.
- **`preProcessSpec` task**: writes a pre-processed copy of the spec into its task output dir
  (`artifacts-mmo-openapi-preprocessed.json`), cleaning up the operationIds (see below).
- **`generateSources` task**: runs on every build when the pre-processed spec changes (execution avoidance:
  the pre-processed spec file is the declared input, and the task is skipped while it is unchanged). It
  runs Fabrikt, and the output is registered under `generated.sources`, so the generated code is compiled
  with the module's `src/` on every platform. It consumes `preProcessSpec`'s output, so it always runs
  after it.

## Spec pre-processing

FastAPI generates operationIds as `<function_name>_<encoded_path>_<http_method>`, so `preProcessSpec`
strips the exact suffix derived from each operation's own path and method, keeping the handler function
name as the client method name (e.g. `actionMove` instead of `actionMoveMyNameActionMovePost`). New
endpoints are covered automatically, and operations whose id doesn't follow the scheme are left
untouched.

Bare `type: number` fields are mapped via Fabrikt's `--custom-type-mapping` to a multiplatform type
(`com.ionspin.kotlin.bignum.decimal.BigDecimal`) instead of Fabrikt's default `java.math.BigDecimal`,
which is not usable in common code.

## Fabrikt configuration

Ktor client, Kotlinx Serialization, `GROUP_BY_TAG` client classes, `kotlin.time.Instant` for date-times,
no bean validation. See `tasks/GenerateSources.kt` for the full argument list.

The Fabrikt CLI is not downloaded or run as an external process: its Maven coordinates are declared in
`plugin.yaml` via the toolchain's `Classpath` feature, resolved by the build, and invoked in-process in
an isolated class loader.

## Settings

All settings are declared in `Settings.kt` and can be overridden in the consumer's `module.yaml`:

```yaml
plugins:
  openapi-generator:
    enabled: true
    # specUrl, basePackage, fabriktVersion, numberFormatKey, numberType, numberSerializer
```

## Hand-written counterpart

`numberSerializer` points at `org.hildan.artifactsmmo.serialization.BigDecimalSerializer` in the
consumer's hand-written sources: the serializer shipped with bignum expects quoted JSON strings, while
the API emits bare JSON numbers.
