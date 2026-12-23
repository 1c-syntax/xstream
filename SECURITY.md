# Security Policy

## Supported Versions

The 1.6.x version is actively maintained. This project is a hardfork of
[x-stream/xstream](https://github.com/x-stream/xstream); the Maven coordinates
of the fork are `io.github.1c-syntax:xstream`.

| Version | Supported          |
| ------- | ------------------ |
| 1.6.x   | :white_check_mark: |
| 1.5.x   | :x:                |
| 1.4.x   | :x:                |
| < 1.4.0 | :x:                |

## Security Fixes in 1.6.0

- **CachingMapper permission-revocation bypass** (no CVE; latent upstream bug
  activated by the fork's CVE-2026-154293 fix) — `CachingMapper.checkPermissions()`
  cached a successful check as a "success marker", so subsequent checks of the
  same type skipped the security framework entirely: a dynamically revoked type
  permission was not honored (reachable via `RecordConverter` on JDK 14+). The
  success marker is no longer cached, and `realClass()` is hardened against
  stale cache values. Affects 1.5.0; fixed in 1.6.0 — upgrade recommended.

## Security Fixes in 1.5.0

The 1.5.0 hardfork fixes two vulnerabilities published on 17 December 2026 without an upstream fix:

- **CVE-2026-154293** (CVSS 9.2, GHSA-4rrh-6742-m8j8) — allow-list bypass in `RecordConverter`: the `class` attribute of a record component was passed to `Class.forName()` without a permission check, and with static-initializer side effects, allowing a forbidden gadget class from the classpath to be loaded and instantiated. The class name is now validated by the security framework before use, and loading no longer initializes the class before the check.
- **CVE-2026-154294** (CVSS 8.7, GHSA-rj3x-377h-whx5) — bypass of `collectionUpdateLimit`: the DoS budget was accumulated in whole seconds only, so a series of collection updates faster than one second (e.g. shared-reference structures) could consume unbounded CPU without an exception. The budget is now accumulated in milliseconds; the semantics of `setCollectionUpdateLimit(int seconds)` and the exception message are unchanged.

## Recommendations for Untrusted Input

- Start from a strict allow-list: `NoTypePermission.NONE` plus explicit `allowTypes(...)` / `allowTypeHierarchy(...)` calls for the types you actually expect.
- Use `XStream.NO_REFERENCES` when parsing untrusted input that does not need object references.
- Consider `denyTypes(...)` for hash-based collections (`HashSet`, `HashMap`, ...) if your use case does not need them.
- Run deserialization of untrusted input under an external time limit (watchdog thread or process timeout).

## Reporting a Vulnerability

If you have identified a security issue, please open a [new private security advisory](https://github.com/1c-syntax/xstream/security/advisories/new)
in this repository. Provide there all details to reproduce the problem with the latest XStream version.

Note, that XStream cares about security issues with XStream itself or in combination with the Java runtime, but not with
3rd party libraries. It is in the responsibility of each developer who brings those libraries together to setup the
XStream Security Framework properly.
