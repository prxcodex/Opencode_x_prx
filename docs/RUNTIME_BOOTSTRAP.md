# Runtime bootstrap policy

## Why the app does not install the stock Termux archive
Termux packages are compiled for the Termux app's private prefix and package identity. A stock archive/repository is not interchangeable with a fork using a different Android application ID. OPEN CODE PRX uses `ai.prx.code`; therefore a compatible runtime must be built with the matching Termux package/prefix settings and published as a project release.

## Update policy
1. Detect Android ABI and API level from `Build.SUPPORTED_ABIS` and `SDK_INT`.
2. Query this repository's GitHub **latest stable release** endpoint at setup/update time.
3. Require the matching `bootstrap-<termux-arch>.zip` plus `SHA256SUMS.txt`.
4. Verify the archive hash before extraction.
5. Extract to app-private storage with canonical-path traversal protection.
6. Run runtime health checks before switching the active runtime.
7. Never silently downgrade to a cached older archive. If no compatible latest asset exists, stop and show a useful error.

## Release provenance
The bootstrap builder must track the current stable Termux packages source revision and set `TERMUX_APP_PACKAGE=ai.prx.code` before compiling. The official upstream build script documents the package-name override and architecture options. See:
- https://github.com/termux/termux-packages/blob/master/scripts/build-bootstraps.sh
- https://github.com/termux/termux-packages/wiki/For-maintainers

## Important remaining release gate
The upstream custom-prefix bootstrap build and its generated repository must pass on a clean CI runner and on real Android hardware. Do not enable package commands or claim the environment is ready until those tests pass.
