# Runtime acceptance checklist

Device-level tests are required before enabling package management:
- ABI maps to the expected Termux architecture.
- Latest stable release lookup rejects prereleases and missing architecture assets.
- SHA-256 mismatch blocks activation.
- Zip-slip entries are rejected.
- Runtime prefix resolves under the app's actual private data directory.
- `pkg update` reaches a compatible repository and validates signed repository metadata.
- OpenCode CLI starts and local server health check succeeds.
