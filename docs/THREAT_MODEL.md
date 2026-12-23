# SCM Wallet — Initial Threat Model

**Status:** Internal engineering document; not an independent security assessment.  
**Last reviewed:** 2026-12-23  
**Scope:** Android application source currently in the repository.

## 1. System summary

SCM Wallet is a non-custodial interface to an external wallet. Reown AppKit connects the app to a wallet. The app reads BNB and SCM balances and SCM Transfer logs from BNB Smart Chain through a public JSON-RPC endpoint. For sends, the app prepares an `eth_sendTransaction` request and asks the connected wallet to approve it.

The app source does not implement seed-phrase import, private-key generation, or local private-key custody. This does not mean that the external wallet, WalletConnect session, device, or third-party SDK is risk-free.

## 2. Assets to protect

- External wallet keys and recovery phrase (must remain outside this app).
- User approval decisions and transaction intent.
- Recipient address, token contract, amount, and chain selection.
- Wallet connection/deep-link session integrity.
- Accuracy and freshness of displayed balances and activity.
- App release integrity and signing identity.

## 3. Trust boundaries and dependencies

- **Android device boundary:** The OS, installed apps, accessibility services, clipboard, backups, and device compromise are outside this repository's control.
- **Wallet boundary:** Reown AppKit and the separately installed wallet handle connection and transaction approval.
- **RPC boundary:** The app currently uses a public BNB Smart Chain RPC endpoint. RPC responses are untrusted input and may be unavailable, stale, rate-limited, or incorrect.
- **Explorer boundary:** BscScan links are opened externally; explorer display is not a substitute for validating a transaction in the wallet or on-chain.
- **Build boundary:** GitHub Actions and dependency repositories supply build tools and libraries.

## 4. Threats, current controls, and residual risk

| Threat | Existing control | Remaining risk / required action |
|---|---|---|
| App obtains or exposes recovery phrase/private key | App is designed around an external wallet; no in-app seed/private-key field is present in current source | Review every future dependency and UI change; test on device; never request secrets from users |
| Wrong network or recipient | Chain ID 56 check; recipient address format validation; token contract constant | Format validation does not prove recipient ownership or token legitimacy; user must verify transaction details in wallet |
| Wrong token amount / precision loss | Positive amount checks and exact 18-decimal conversion; unit tests | Add boundary and malformed-input tests; validate all UI parsing paths |
| Malicious or malformed RPC response | HTTP status, JSON-RPC version, result-shape and log-field checks | A single RPC provider remains a single point of failure; add independent provider comparison and bounded failover |
| RPC outage / rate limiting | Network timeouts and visible refresh errors | No provider fallback or retry/backoff policy yet |
| Misleading transaction success display | App currently reports that a request was sent and tells user to confirm in wallet | Transaction hash and lifecycle tracking are not implemented; never treat request submission as mined success |
| Forged deep-link callback | App checks its custom scheme and a callback marker before forwarding to AppKit | Custom schemes can be claimed by another app; validate AppKit callback requirements and test competing-handler behavior on Android |
| Stale balance/history shown after failure | Failed balance refresh clears displayed balances; failed history refresh clears the list | Add freshness timestamps and explicit retry UX; test lifecycle and network transitions on device |
| Incomplete history | UI discloses SCM-only and recent-block scope | Do not claim complete wallet history; choose and validate an indexer before expanding scope |
| Dependency or build compromise | Dependencies are declared in Gradle; CI runs tests/build | Dependency pinning/SBOM, vulnerability review, reproducible wrapper, and release provenance remain outstanding |
| Release package replaced by an incompatible signature | Signing identity setup is deferred and no release signing is claimed | Establish protected signing credentials and verify upgrade path before distribution |

## 5. Required validation before production claims

1. Test connect, reconnect, disconnect, chain switching, and WalletConnect return paths on supported physical Android versions.
2. Test BNB and SCM transfers with controlled amounts; verify recipient, chain, gas, transaction hash, and mined receipt independently.
3. Implement and test submitted, pending, confirmed, rejected, reverted, and failed transaction states.
4. Test RPC timeout, rate limit, malformed JSON, inconsistent providers, and temporary chain reorganization behavior.
5. Review Android exported components, deep links, backup policy, logs, clipboard behavior, and permissions.
6. Review dependency vulnerabilities and build provenance; add a reproducible Gradle Wrapper.
7. Publish a reviewed privacy notice and a real support/security contact.
8. Obtain an independent security assessment and resolve findings.

## 6. Explicit non-claims

This document is not a penetration test, formal verification, audit, certification, or guarantee of safety. SCM Wallet must not be described as audited or production-ready on the basis of this document or a successful CI build.
