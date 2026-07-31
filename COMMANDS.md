# Development Commands

## SPOTLESS
`./gradlew spotlessApply`

Formats and fixes the code style across the project based on Spotless configuration.

Use when:
- Code formatting issues exist
- Before creating a pull request
- After large code changes or refactoring


## Lint
`./gradlew -Pci --console=plain lint`

Runs Android Lint checks to detect code quality issues, potential bugs, and Android best practice violations.

Use when:
- Before pushing code
- Before creating a pull request
- To verify CI lint issues locally


## GRAPH_DEPENDENCY
`./gradlew graphUpdate`

Generates or updates the dependency graph of the project.

Use when:
- Adding or removing dependencies
- Updating library versions
- Reviewing module dependency relationships


## GENERATE_BASELINE_PROFILE
`./gradlew :app:generateReleaseBaselineProfile`

Generates Baseline Profile files to improve app startup time and runtime performance by optimizing critical code paths.

Use when:
- Changing startup flows
- Adding new critical user journeys
- Updating performance-sensitive features


# Dependency Guard

Dependency Guard helps detect unexpected dependency changes by comparing the current dependency graph against a stored baseline.

## DEPENDENCY_GUARD_CHECK
`./gradlew :app:dependencyGuard`

Checks if project dependencies have changed compared to the saved baseline.

Use when:
- Verifying dependency changes before committing
- Reviewing added/removed/updated libraries
- Running dependency checks locally before CI


## DEPENDENCY_GUARD_UPDATE_BASELINE
`./gradlew dependencyGuardBaseline`

Updates the stored dependency baseline using the current dependency graph.

Use when:
- Adding a new dependency intentionally
- Updating library versions intentionally
- Removing dependencies intentionally
- After reviewing and approving dependency changes

⚠️ Do not run this command just to fix a dependencyGuard failure.
Always review the dependency changes first.