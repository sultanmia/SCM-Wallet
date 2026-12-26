# SultanCoin / SCM Wallet — BNB Chain Grant Proposal Draft

**Status:** Internal draft; not submitted.  
**Prepared:** 26 December 2026  
**Requested support:** USD 2,000 (planning target; subject to programme eligibility and review)

## 1. Project summary

SultanCoin (SCM) is a BEP-20 token project on BNB Smart Chain. The project is developing SCM Wallet, an Android interface that connects to an external wallet and helps users read BNB/SCM balances, prepare transfers for approval in their wallet, display a receive address/QR code, and inspect a limited set of recent SCM Transfer events.

The proposed grant work is focused on improving the wallet as an open-source BNB Chain user tool: transaction-state reliability, RPC resilience, security review, reproducible builds, documentation, and device validation. The project does not claim that the wallet or token contract is audited or production-ready.

## 2. Problem and proposed contribution

Users interacting with BNB Chain need clear transaction details and honest transaction status. A wallet interface should not report a transfer as complete merely because a request was sent to an external wallet. It should distinguish user rejection, pending transactions, successful receipts, reverted transactions, and cases where the result cannot yet be established.

SCM Wallet has source-level support for WalletConnect request/response correlation, transaction receipt polling, and a minimum confirmation threshold. The next work is to validate those flows on physical devices, handle dropped transactions and chain reorganizations, strengthen RPC provider checks and retry behavior, and document limitations transparently.

## 3. Current status and evidence

- Network: BNB Smart Chain, chain ID 56.
- Token: SultanCoin (SCM), stated total supply 500,000,000 SCM.
- Token contract recorded by the project: 0x1bcb0cd9b738265894b3763b9459182b60c88eab.
- Wallet repository: https://github.com/sultanmia/SCM-Wallet
- Current wallet source includes external-wallet connection, BNB/SCM balance reads, transfer request preparation, receive QR display, and limited recent SCM Transfer-event history.
- Internal threat model and privacy-notice draft are present in the repository.
- GitHub Actions includes Android unit-test/build automation and a separate AI-assisted source scan. A successful automated scan is not an independent audit.
- Physical-device validation, independent security assessment, reproducible Gradle Wrapper setup, and release signing remain outstanding.

The contract address, source verification status, supply, holder distribution, and all on-chain claims must be independently checked before external publication. Contract verification, if present, is not a security audit.

## 4. Proposed work plan and milestones

| Milestone | Work | Deliverable / acceptance evidence | Target |
| --- | --- | --- | --- |
| M1 — Technical baseline | Review wallet source, dependencies, Android permissions/deep links, RPC trust assumptions, and transaction lifecycle | Review checklist, dependency inventory, updated threat model | Weeks 1–2 |
| M2 — Reliability | Add tests for dropped transactions, timeout/retry behavior, stale data, and chain-reorganization handling; improve RPC health checks | Automated tests and documented failure-state behavior | Weeks 2–4 |
| M3 — Device validation | Validate connect/reconnect, chain switching, approval/rejection, and controlled small-value SCM/BNB transfers on supported Android devices | Device test matrix and redacted transaction evidence | Weeks 4–5 |
| M4 — Independent review | Commission a qualified third-party review of wallet and token-contract scope, subject to reviewer availability and budget | Written findings or assessment report; remediation tracker | Weeks 5–8 |
| M5 — Public documentation | Finalize privacy notice after runtime data-flow review; publish limitations, support process, build instructions, and security reporting guidance | Public documentation and reproducible build instructions | Weeks 6–8 |

Dates are indicative and depend on programme approval, reviewer availability, and device access.

## 5. Requested budget

| Workstream | Amount (USD) | Use |
| --- | ---: | --- |
| Security and technical review | 600 | Independent review preparation, limited external assessment, and remediation |
| Wallet engineering and validation | 500 | Transaction lifecycle, RPC resilience, automated tests, and device validation |
| Documentation and compliance preparation | 300 | Technical documentation, privacy/data-flow review, and risk disclosures |
| Community and ecosystem development | 400 | Educational material, user feedback, and BNB Chain ecosystem outreach |
| Infrastructure and contingency | 200 | Test infrastructure, monitoring, hosting, and unforeseen eligible costs |
| **Total requested** | **2,000** | |

This is a proposed allocation, not money received or spent. Any budget will be adapted to the grant programme's eligible-cost rules and supported by milestones and receipts where required. No personal deposit or application fee is assumed.

## 6. Expected outputs and measurement

The project will report measurable evidence rather than promise adoption or market outcomes:

- Automated test coverage for transaction request correlation, receipt parsing, rejected/reverted transactions, dropped transactions, and reorganization edge cases.
- A documented Android device and OS validation matrix.
- RPC endpoint health, chain-ID consistency, and failure-mode test results.
- A reviewed threat model, dependency inventory, and remediation tracker.
- A published privacy notice grounded in actual runtime behavior.
- Reproducible build instructions and a documented release-signing plan.

No user-count, transaction-volume, TVL, partnership, or adoption figure is asserted in this draft because verified baseline data has not been supplied.

## 7. Risks and mitigations

- **Smart-contract risk:** Source verification is not an audit. Obtain independent review and publish findings accurately.
- **Wallet and SDK risk:** External wallet, WalletConnect, Android, and RPC providers are separate trust boundaries. Validate integrations and disclose dependencies.
- **RPC availability and integrity:** Use bounded timeouts, endpoint health checks, and cross-provider comparisons; show unavailable states rather than stale or unverified data.
- **Supply and ownership disclosures:** Reconcile fresh holder data and explain historical discrepancies before using allocation or circulating-supply claims.
- **Liquidity and market risk:** No liquidity or listing is promised by this proposal. Do not launch a pool until contract review, ownership/allocation reconciliation, and a separately approved liquidity plan are complete.

## 8. Sustainability and public benefit

The intended public contribution is an openly documented BNB Chain wallet interface and a set of reusable reliability and security practices. Source code, tests, build instructions, and non-sensitive technical findings will be maintained in the public repository where practical. Future utility or governance features will only be described as live after implementation and evidence.

## 9. Disclosures

This proposal is a request for consideration, not an offer of investment, a promise of token value, a listing request, or evidence of programme endorsement. SCM is not represented here as audited, exchange-listed, or supported by BNB Chain. The project will not ask users for seed phrases or private keys. Legal and tax requirements will be assessed for relevant jurisdictions.

## 10. Items to complete before submission

1. Confirm the current application status and avoid duplicate submissions.
2. Attach the current whitepaper (Version 1.2) and verify all supply, allocation, audit, and liquidity statements against evidence.
3. Obtain a fresh holder export and explain the historical 29,970,000 SCM balance discrepancy recorded in the project reconciliation note.
4. Confirm the exact contract address and retrieve/review the deployed source and compiler metadata.
5. Add current screenshots or a short demonstration of the wallet, with personal data and wallet identifiers redacted where appropriate.
6. Confirm the programme's current eligibility, open application window, required legal entity/founder details, and permitted use of funds.
7. Obtain founder approval for the final version before submission.
