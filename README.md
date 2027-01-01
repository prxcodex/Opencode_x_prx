# OPEN CODE PRX

Independent Android OpenCode client and runtime project.

## Clean-room and security policy
- Reference repositories are used only to understand behavior. Their source files, binaries and scripts are not copied into this project.
- No root requirement, hidden SMS/call operations, or unrestricted WebView-to-shell bridge.
- Runtime is app-private and isolated. Downloaded archives require HTTPS, SHA-256 verification and safe extraction.
- Runtime release selection must resolve the latest stable compatible release at install/update time; never silently fall back to a stale pinned archive.
- Official Termux bootstrap packages are not assumed compatible with this app package name. Custom-prefix compatibility is a release gate.

## Status
Initial clean-room scaffold. Runtime installer, ABI selection, OpenCode engine integration and device acceptance tests are being implemented incrementally.

## Build
GitHub Actions workflow **Android CI** builds a debug APK on push and manual dispatch.
