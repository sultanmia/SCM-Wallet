# SCM Wallet — Development Roadmap

This roadmap distinguishes existing repository functionality from work that remains planned. It is a planning document, not a promise that future milestones are complete.

## Current baseline

The current Android source includes Reown AppKit wallet connection, BNB Smart Chain configuration (chain ID 56), BNB and SCM balance reads, BNB and SCM transfer request preparation for signing by the connected wallet, receive address and QR display, and explorer links for token and address activity.

The Activity screen currently links to BscScan; an in-app transaction list is not implemented in the reviewed source.

## Milestone 1 — Stabilize the current build

- [ ] Confirm reproducible debug and release builds on a clean Android Studio environment.
- [ ] Add and validate the Gradle Wrapper.
- [ ] Verify CI uses compatible Android SDK platforms and build tooling.
- [ ] Test installation and upgrade behavior across supported Android versions.
- [ ] Confirm wallet connect, disconnect, deep-link return, and network-switch behavior on physical devices.

## Milestone 2 — Transaction correctness

- [ ] Add unit tests for address validation, amount parsing, 18-decimal token precision, and ABI transfer encoding.
- [ ] Reject amounts with unsupported precision rather than silently truncating them.
- [ ] Add explicit balance and fee checks where reliably available.
- [ ] Improve pending, submitted, confirmed, rejected, and failed transaction states.
- [ ] Verify the transaction hash and final status against the chain before reporting success.
- [ ] Test malformed RPC responses, timeouts, unavailable endpoints, and rate limits.

## Milestone 3 — Security and privacy

- [ ] Complete a threat model for wallet connection, deep links, RPC traffic, and transaction approval.
- [ ] Review dependency versions and build configuration.
- [ ] Validate all incoming deep links and wallet callback paths.
- [ ] Review logging and ensure no secrets or sensitive wallet material are logged.
- [ ] Document RPC provider data exposure and privacy implications.
- [ ] Arrange an independent security review before handling meaningful user funds.

## Milestone 4 — Product readiness

- [ ] Add a clear app version, support channel, privacy notice, and user-facing risk disclosure.
- [ ] Improve accessibility, loading states, empty states, and error messages.
- [ ] Add a genuine in-app transaction history only after choosing and validating a reliable indexing source.
- [ ] Prepare signed release builds and a repeatable release process.
- [ ] Publish installation and recovery guidance.

## Release gate

Do not describe the wallet as audited or production-ready until the relevant independent review, test evidence, and release checks are complete. Any change to the SCM contract address or supported chain must be reviewed and reflected consistently in code, documentation, and release notes.
