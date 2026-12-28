# Copilot instructions for `class-diagram-maven-plugin`

## Build, test, and lint commands

Use the shared `mise` tasks first; CI uses the same toolchain and task intent.

```bash
# one-time local setup
mise trust
mise install
mise run setup

# full Java verification (same lifecycle as Java CI)
mise run check
# equivalent:
mvn -B -ntp clean verify

# unit tests
mise run test
# equivalent:
mvn test

# run one unit test class
mvn -Dtest=GenerateMojoTest test

# run one unit test method
mvn -Dtest=GenerateMojoTest#rejectsMissingPackages test

# run a single Maven Invoker integration-test scenario from src/it
mvn -Dinvoker.test=named-diagram verify

# all linters
mise run lint

# focused lint tasks
mise run lint:java
mise run lint:node
mise run lint:python

# mutation testing (must stay at 100 percent)
mise run mutation

# auto-fixes used in this repo
mise run lint-fix
```

Husky hooks are active after `mise run setup`:

- `.husky/pre-commit` runs `mise run lint:staged`
- `.husky/commit-msg` runs `npx commitlint --edit "$1"`

## High-level architecture

Execution pipeline (entrypoint: `GenerateMojo`):

1. `GenerateMojo` reads Maven parameters and normalizes them into immutable `DiagramSpec` objects via `spec/DiagramSpecs` (`simple`, `perPackage`, or explicit named diagrams).
2. `metadata/Classpath` resolves compile/runtime classpath from the current `MavenProject`, then `GenerateMojo` builds a `URLClassLoader` for project classes.
3. `metadata/ClassGraphClasses` scans accepted packages (and optional rejections/pattern exclusions) with ClassGraph, then loads classes through that loader.
4. `diagram/PlantUmlDiagram` builds base UML text with `plantuml-builder`; member blocks are then injected by `diagram/DiagramMembers` + `diagram/DiagramWithMembers` using reflection-based member renderers in `members/*`.
5. `files/GeneratedDiagram` creates parent directories and writes UTF-8 `.puml` output.

Package responsibilities:

- `configuration`: Maven-facing options + member-selection resolution (`DescriptionLevel`, overrides, visibility).
- `spec`: converts raw config into immutable per-diagram execution specs.
- `metadata`: classpath and class discovery helpers.
- `diagram`: textual diagram transformations and member block insertion.
- `members`: field/constructor/method line rendering and filtering.
- `files`: output path and file writing.

## Key conventions in this codebase

- **Maven boundary is mutable, core domain is immutable**: `GenerateMojo` and `DiagramConfiguration` are mutable for Maven injection; downstream objects copy state (`List.copyOf`) and expose immutable values (records/scalars).
- **Composition over helpers**: the codebase favors small classes implementing `org.cactoos.Scalar<T>` (or related Cactoos abstractions) instead of static utility methods.
- **Elegant Objects rules are first-class constraints**: keep classes abstract/final, avoid static utility code, and limit mutable state. Use `ArchitectureTest` and targeted `@SuppressEoRule` annotations for explicit boundaries.
- **Member-option precedence is intentional and tested**: global `descriptionLevel` → global `include*` overrides → per-diagram `descriptionLevel` override → per-diagram `include*` overrides.
- **Architecture tests enforce structural rules** (`ArchitectureTest` + eorules): keep classes abstract/final and avoid static/private methods plus getters/setters, unless a targeted annotation explicitly suppresses the rule.
- **Qulice and JTCop are required quality gates**: design changes must remain compatible with `mvn qulice:check` and `mvn jtcop:check` (also included in `mise run lint:java`).
- **Quality bar is strict**: keep code coverage at 100 percent and mutation score at 100 percent (run `mise run test` and `mise run mutation` before finalizing non-trivial changes).
- **Tests follow Yegor's single-statement style**: prefer one assertion per test method and avoid Arrange/Act/Assert templates.
- **Collections follow Cactoos style**: when creating lists, use `new ListOf<>(...)` instead of `List.of(...)`.
- **Java source headers are mandatory**: Maven checks and formats license headers (`license:check` / `license:format`).
- **Integration tests live in `src/it`** and run through `maven-invoker-plugin` during `verify` (with `verify.groovy` post-build assertions).
