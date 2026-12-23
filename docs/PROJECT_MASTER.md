# SultanCoin (SCM) — Project Master Brief

**Document status:** Working project brief  
**Prepared:** 23 December 2026  
**Purpose:** Single source of truth for project planning, grant applications, ecosystem outreach, and future exchange-readiness work.

> **Accuracy note:** This brief distinguishes confirmed project parameters from plans and items that still require evidence. It is not an investment offer, guarantee of funding, listing announcement, or security certification. Update this document whenever a contract, supply plan, allocation, application status, or public link changes.

## 1. Project overview

SultanCoin (SCM) is a BEP-20 token project deployed on BNB Smart Chain. The stated project direction is to develop a practical token ecosystem with wallet access, transparent on-chain activity, and future Web3/DeFi integrations. The project is currently in a development and ecosystem-readiness stage.

**Project positioning:** community-oriented digital asset and utility ecosystem on BNB Smart Chain. Any future utility, governance, rewards, or DeFi feature must be implemented and documented before it is described as live.

## 2. Core token information

| Item | Current project record |
| --- | --- |
| Token name | SultanCoin |
| Symbol | SCM |
| Blockchain | BNB Smart Chain |
| Token standard | BEP-20 |
| Decimals | 18 |
| Total supply | 500,000,000 SCM |
| Main contract address | 0x1bcb0cd9b738265894b3763b9459182b60c88eab |
| Explorer | https://bscscan.com/token/0x1bcb0cd9b738265894b3763b9459182b60c88eab |
| Wallet application | SCM Wallet (Android; early-stage) |

Always independently verify the contract address on BscScan and in the deployed contract before publishing or approving transactions. Do not substitute other addresses mentioned in historical planning conversations without confirming which contract is authoritative.

## 3. Supply, allocation, and circulation

The confirmed stated total supply is **500 million SCM**.

A previous planning proposal discussed an initial circulating amount of **100 million SCM**, with the remaining **400 million SCM released gradually over two years after trading begins**. This is a proposal, not evidence of an implemented vesting contract, lock, or enforceable release schedule. No release timetable should be represented as binding until the mechanism, wallet addresses, quantities, dates, and on-chain controls are documented and independently checked.

The project owner has stated that SCM held across several personal wallets remains under their ownership and that earlier transfers between those wallets were internal transfers. On-chain transfers alone cannot establish beneficial ownership. For grant, exchange, or public disclosures, prepare a verifiable holder/allocation schedule and clearly label self-controlled wallets, team allocation, liquidity reserve, treasury, community allocation, and circulating supply. Do not claim third-party verification unless obtained.

**Before external submission:** reconcile current balances against the token contract and BscScan holder data, identify all project-controlled addresses, and publish an allocation table with evidence. Avoid presenting an unverified circulating-supply figure.

## 4. Project components and progress

### SCM Wallet

An Android wallet application has been developed in the repository [sultanmia/SCM-Wallet](https://github.com/sultanmia/SCM-Wallet). Current source documentation describes:

- External-wallet connection using Reown AppKit / WalletConnect.
- BNB Smart Chain configuration (chain ID 56).
- BNB and SCM balance reads.
- SCM and BNB transfer-request preparation for approval in the connected external wallet.
- Receive address and QR-code display.
- Recent SCM Transfer-event history with current indexing limitations.
- Automated unit tests and GitHub Actions debug-APK builds.

The latest verified CI artifact (23 December 2026) is a **debug APK**, not a signed production release. It passed the recorded automated build and test workflow. The app has not completed physical-device validation across supported devices, independent security assessment, or release-signing setup. Do not describe it as production-ready or audited.

Known limitations include SCM-only recent transfer history, a bounded recent-block scan, reliance on a public RPC endpoint, and incomplete transaction lifecycle tracking. See [SCM Wallet roadmap](ROADMAP.md) and [security policy](../SECURITY.md).

### Whitepaper

Whitepaper Version 1.2 has been prepared and the BNB Smart Chain compatibility section was reviewed and accepted by the project owner. Before distributing it externally, ensure its supply, allocation, roadmap, audit, liquidity, and listing statements match current verifiable evidence. Plans must be labelled as plans.

## 5. Funding objective and application status

The project's stated initial funding target is **USD 2,000**. The intended funding scope has included both development and ecosystem/community work. The project owner has indicated a preference for grants or other official funding routes that do not require an upfront personal deposit.

A BNB Chain application/follow-up was previously submitted according to the project owner's report, but no confirmation number or formal acceptance was available in the project record at the time this brief was prepared. A Binance Alpha application was also reported as submitted; submission is not approval, selection, or a listing commitment.

**Funding use-of-funds draft (planning allocation only):**

| Workstream | Proposed amount | Intended use |
| --- | ---: | --- |
| Security and technical review | $600 | Independent review preparation, remediation, and assessment costs |
| Wallet engineering and validation | $500 | Transaction lifecycle, RPC resilience, device testing, release readiness |
| Documentation and compliance preparation | $300 | Whitepaper and technical/project documentation review |
| Community and ecosystem development | $400 | Educational content, community support, ecosystem outreach |
| Infrastructure and contingency | $200 | Hosting, monitoring, tooling, and unforeseen project costs |
| **Total** | **$2,000** | |

This is a proposed budget, not funding received or expenditure incurred. Revise it to match each grant programme's eligible-cost rules and provide quotes or milestones where required. Do not pay application, listing, or grant-release fees to unverified intermediaries.

## 6. Liquidity, launch, and exchange readiness

Liquidity provision and exchange listing remain future objectives, not confirmed outcomes. The project has discussed PancakeSwap liquidity and exchange/ecosystem outreach, including Binance Alpha. No public statement should imply that SCM is listed, approved, selected, or supported by an exchange unless an official announcement or verifiable pool/listing exists.

Before liquidity launch:
1. Confirm the authoritative token contract and project-controlled wallets.
2. Approve a written liquidity amount, source of funds, ownership, lock terms, and withdrawal policy.
3. Use a reputable locking mechanism where appropriate and independently verify the lock transaction and lock details.
4. Publish pool address, transaction hashes, and risks only after the pool is live.
5. Do not promise price, returns, guaranteed liquidity, or exchange listing.

## 7. Public project channels

The following links were supplied by the project owner and should be checked for availability, ownership, and current content before use in formal applications:

- X: https://x.com/MdSultanmiah3
- Telegram contact: https://t.me/Mafuzmiah
- Telegram community/channel: https://t.me/sultanbangla
- LinkedIn: https://www.linkedin.com/in/sultan-miah-ms-207039455

Keep the contact handle and community channel clearly distinguished. Publish a consistent project description, contract address, risk statement, and support contact across official channels.

## 8. Security, legal, and disclosure principles

- SCM Wallet has not been independently audited.
- Token contract verification on a block explorer is not equivalent to a security audit.
- Do not collect users' seed phrases or private keys.
- Clearly disclose token, smart-contract, wallet, RPC, liquidity, market, and regulatory risks.
- Do not claim regulatory approval, exchange endorsement, guaranteed returns, audited status, or completed liquidity locks without documentary evidence.
- Obtain qualified legal and tax advice for the jurisdictions where the project operates or solicits users.
- Establish a public support/security contact and a process for handling vulnerability reports.

## 9. Prioritized execution plan

| Priority | Work item | Completion evidence |
| --- | --- | --- |
| P0 | Reconcile supply, holder balances, and project-controlled addresses | Dated holder/allocation spreadsheet with explorer evidence |
| P0 | Review token contract and commission independent security assessment | Written review/audit report and remediation record |
| P0 | Complete SCM Wallet threat model and technical review | Threat model, dependency/build review, test evidence |
| P1 | Finish wallet transaction lifecycle and RPC resilience | Tests and documented device validation |
| P1 | Add reproducible Gradle Wrapper and stable release-signing process | Wrapper validation and signed release build |
| P1 | Confirm status of BNB Chain and Binance Alpha submissions | Official correspondence or application records |
| P1 | Prepare grant-specific applications and evidence pack | Tailored proposal, budget, milestones, links |
| P2 | Publish project website/docs, privacy notice, and support channel | Public, maintained documentation |
| P2 | Design liquidity plan and verify lock mechanism | Approved plan and on-chain evidence after execution |
| P2 | Expand community and ecosystem partnerships | Documented activity and verifiable partnerships |

## 10. Token holder reconciliation

A supplied BscScan holder CSV dated 17 December 2026 reconciled arithmetically to 500,000,000 SCM across four addresses: 499,970,000 SCM in the largest address and 10,000 SCM in each of three smaller addresses. The project owner stated that all four addresses are personally controlled, but beneficial ownership has not been independently verified. A separate earlier 470,000,000 SCM Binance Wallet balance statement conflicts with the CSV by 29,970,000 SCM and remains unexplained. These are historical figures, not current verified balances. See [Token Holder Reconciliation](TOKEN_HOLDER_RECONCILIATION.md) for the full record and evidence needed to close the discrepancy.

## 11. Immediate next actions

1. Obtain a fresh holder export and transaction hashes/dates to explain the 29,970,000 SCM discrepancy.
2. Prepare a contract security-review scope and shortlist qualified independent auditors or reviewers; do not imply an audit has started until formally engaged.
3. Review SCM Wallet source against its roadmap and produce a technical readiness checklist.
4. Prepare a reusable grant evidence pack using the project overview, whitepaper v1.2, wallet status, budget, milestones, and official channels.
5. Follow up on existing applications before creating duplicate submissions.

## 11. Change control

Record any material update with its date, source/evidence, and whether it is confirmed or proposed. The contract address, supply, allocations, application outcomes, audit status, liquidity status, and listing status are controlled facts and must not be changed based on assumptions.
