# OPEN CODE PRX

An independently implemented Android OpenCode client and app-private runtime.

## Clean-room and security policy
- Reference repositories are used to understand behavior only. Their source files, binaries and scripts are not copied into this project.
- No root requirement, hidden SMS/call operations, or unrestricted WebView-to-shell bridge.
- Runtime downloads require HTTPS, SHA-256 verification and zip-slip-safe extraction.
- The app resolves the latest stable runtime release at setup/update time and refuses stale-archive fallback.
- Stock Termux bootstrap archives are not treated as compatible with this app package. The runtime must be built for `ai.prx.code`.

## Implemented in the repository
- Kotlin/Jetpack Compose Android project (`ai.prx.code`).
- Device ABI mapping for `aarch64`, `arm`, `i686`, and `x86_64`.
- Latest stable release metadata lookup for this repository.
- Architecture-specific bootstrap asset selection, SHA-256 verification, and safe staging extraction.
- Automatic first-start runtime check/download flow.
- Android CI workflow and scheduled/manual custom-prefix bootstrap build workflow.

## Not yet complete / release gates
- Bootstrap activation (Termux second-stage initialization, symlink processing and executable launch) is not enabled yet.
- `pkg update` / package repository health checks must pass before package commands are unlocked.
- OpenCode CLI/server installation, local authenticated API, and the full desktop-style chat/editor UI remain to be implemented.
- Build workflows must be manually dispatched once from GitHub Actions and their logs reviewed. GitHub API commits created by an integration may not trigger Actions automatically.
- The upstream Termux custom-prefix build must succeed for each ABI and be tested on real Android devices before publishing a runtime as production-ready.

## Build
GitHub Actions workflow **Android CI** builds a debug APK. **Refresh custom-prefix Termux bootstrap** tracks upstream Termux packages source and publishes architecture-specific stable assets only after its build matrix succeeds.
