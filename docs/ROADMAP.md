# SCM Wallet — Development Roadmap

This document separates features present in the current source from work that remains incomplete. Automated CI success is not equivalent to physical-device validation, an independent audit, or production readiness.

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

## Remaining release work

### Signing, packaging, and installation
- [ ] Establish a stable signing identity using protected GitHub Actions Secrets; never commit a keystore or passwords.
- [ ] Confirm whether the installed copy on the user's device was signed with a compatible key before attempting an in-place update. If signatures differ, Android requires removal of the old app before installing the newly signed package; local app data may be cleared.
- [ ] Add and validate the Gradle Wrapper for reproducible builds.
- [ ] Test clean installation and upgrade behavior on physical Android devices.
- [ ] Produce a signed release build only after signing configuration and release checks are complete.

### Wallet and transaction validation
- [ ] Test connect, reconnect, disconnect, network switching, and WalletConnect deep-link return on physical devices.
- [ ] Verify SCM and BNB transfers with controlled test amounts and confirm mined transaction status.
- [ ] Add transaction-hash tracking and clear pending, submitted, confirmed, rejected, and failed states.
- [ ] Add robust handling for low balance, insufficient gas, RPC timeouts, rate limits, and chain reorganization.
- [ ] Validate balance and transaction behavior against more than one trusted RPC source.

### History and product limitations
- [ ] Current Activity history is SCM-only and limited to the latest 5,000 blocks; BNB native transfers are not included.
- [ ] Select and validate a reliable indexing provider before promising complete history or adding BNB transaction indexing.
- [ ] Add pagination and resilient handling for provider log-range limits.

### Security and privacy
- [ ] Complete a threat model covering wallet connection, deep links, RPC traffic, and transaction approval.
- [ ] Review dependencies, app permissions, logging, and build configuration.
- [ ] Complete physical-device deep-link and transaction-flow testing.
- [ ] Publish a privacy notice and a clear support/security contact.
- [ ] Arrange an independent security assessment before production use.

## Release gate

Do not describe SCM Wallet as audited or production-ready until the independent review, physical-device tests, signing setup, and release checks are complete. Any change to the SCM contract address or supported chain must be reviewed and reflected consistently in code and documentation.
