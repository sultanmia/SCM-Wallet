# SCM Wallet — Development Roadmap

This document separates implemented source features, engineering documentation, and work that still requires code changes or hands-on validation. A successful CI run is not equivalent to physical-device validation, an independent audit, or production readiness.

## Current implementation

- [x] Reown AppKit external-wallet connection integration.
- [x] BNB Smart Chain configuration (chain ID 56).
- [x] BNB and SCM balance reads.
- [x] SCM and BNB transfer request preparation for external-wallet approval.
- [x] Receive address and QR-code display.
- [x] Recent SCM Transfer-event history from the latest 5,000 blocks (up to 30 events).
- [x] Balance refresh on app resume and Activity refresh when the Activity page is active.
- [x] Unit tests for hex quantities, recipient validation, transfer encoding, zero values, and 18-decimal precision.
- [x] CI unit-test and debug-APK workflow.
- [x] Failed balance/history refresh clears stale values rather than presenting old data as current.

## Engineering documentation

- [x] Initial threat model documented in [THREAT_MODEL.md](THREAT_MODEL.md). This is an internal review aid, not an independent assessment.
- [x] Privacy notice draft prepared in [PRIVACY_NOTICE_DRAFT.md](PRIVACY_NOTICE_DRAFT.md). It must be checked against runtime behavior and third-party SDK policies before publication.
- [x] Security policy explains that the app is unaudited and gives user-safety guidance.

## Remaining engineering work

### Transaction lifecycle
- [ ] Capture the transaction hash returned by the connected-wallet flow, after confirming the exact AppKit callback contract.
- [ ] Display submitted, pending, confirmed, rejected, reverted, and failed states without implying that request submission means transaction success.
- [ ] Track receipts and handle timeouts, dropped transactions, and chain reorganizations.
- [ ] Add tests for callback errors, malformed hashes, receipt status, and lifecycle transitions.

### RPC resilience and data quality
- [x] Add sequential fallback across configured public BNB Chain RPC endpoints, with a per-endpoint Chain ID 56 check and bounded request timeouts. This improves availability but is not a guarantee of independent provider operation.
- [ ] Add measured retry/backoff and validate endpoint diversity, reliability, and rate limits.
- [ ] Compare chain ID / latest block and critical reads across providers; do not silently treat a provider response as authoritative.
- [ ] Handle provider rate limits, log-range limits, malformed responses, and temporary outages.
- [ ] Add balance/history freshness indicators and clear retry behavior.
- [ ] Validate against independent RPC sources and a block explorer during controlled testing.

### History limitations
- [ ] Activity currently covers SCM Transfer events only, up to 30 results in the latest 5,000 blocks. BNB native transfers are not included.
- [ ] Select and validate a reliable indexing provider before promising complete history or adding BNB transaction indexing.
- [ ] Add pagination and resilient handling for provider log-range limits.

### Android and release validation
- [ ] Validate connect, reconnect, disconnect, chain switching, and WalletConnect deep-link return on physical devices.
- [ ] Review custom-scheme deep-link handling and exported activity behavior on supported Android versions.
- [ ] Add and validate the Gradle Wrapper for reproducible builds.
- [ ] Review dependency versions, vulnerabilities, permissions, logging, backup behavior, and build provenance.
- [ ] Establish a stable signing identity using protected GitHub Actions Secrets. Signing setup remains deferred.
- [ ] Verify upgrade compatibility before any in-place update. Do not uninstall an existing app as a troubleshooting step because local data may be lost.
- [ ] Publish a finalized privacy notice with a verified support/privacy contact.

### Independent assurance
- [ ] Complete physical-device transaction-flow tests with controlled amounts.
- [ ] Obtain an independent security assessment and resolve findings.
- [ ] Do not describe SCM Wallet as audited or production-ready until these gates and release checks are complete.

## Current known limitations

- Multiple public BNB Chain RPC endpoints are configured with Chain ID validation and bounded per-request timeouts; provider independence and live reliability still require validation.
- Transaction hash tracking and mined-receipt lifecycle are not implemented.
- Activity history is SCM-only, limited to the latest 5,000 blocks and up to 30 displayed events.
- The app has not completed independent security assessment or full physical-device validation.
- Release signing identity and reproducible Gradle Wrapper setup remain deferred.
