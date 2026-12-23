# SCM Wallet — Privacy Notice Draft

**Status:** Draft for review; not yet a published legal privacy notice.  
**Last updated:** 2026-12-23

## 1. Application scope

SCM Wallet is an Android interface for connecting to an external wallet on BNB Smart Chain. The current app reads public blockchain data, including BNB/SCM balances and recent SCM Transfer events, and prepares transaction requests for approval by the connected wallet.

## 2. Information processed by the app

Depending on the feature used, the app processes:
- The public wallet address returned by the connected wallet.
- The selected chain identifier.
- Public BNB and SCM balance data retrieved from a blockchain RPC service.
- Public SCM Transfer-event data retrieved for the connected address.
- Recipient address, asset, and amount entered to prepare a transaction request.

A public wallet address and its blockchain activity are publicly observable on-chain. Do not assume that using a different wallet address makes blockchain activity private.

## 3. Private keys and recovery phrases

The current application source does not provide an in-app field to collect a seed phrase or private key. Transaction requests are sent to the connected external wallet for approval. Users should never enter or share a recovery phrase, private key, wallet password, or one-time code with the app's operator or support contacts.

## 4. Network services and third parties

The app communicates with a public BNB Smart Chain JSON-RPC endpoint and uses Reown AppKit for external-wallet connectivity. The connected wallet, RPC provider, Android platform, and their respective service providers may process technical or connection data under their own terms and privacy policies. This draft does not establish what telemetry those providers collect.

## 5. Storage and sharing

The project has not completed a formal data-flow and storage audit. Therefore this draft does not make a blanket claim that no data is stored or transmitted by the app, SDKs, Android, or third-party services. The app source currently declares Android backup disabled. A release review must verify actual runtime storage, SDK behavior, logs, and network traffic before this notice is finalized.

The project does not intentionally sell wallet addresses or blockchain activity. Public blockchain data remains public and may be indexed by independent services.

## 6. User precautions

- Connect only a wallet you control.
- Verify BNB Smart Chain (Chain ID 56), the recipient, amount, token, and network fee in your wallet before approval.
- Do not share recovery phrases, private keys, passwords, or one-time codes.
- Use small test amounts while the app remains unaudited and under development.

## 7. Contact and publication

A verified privacy/support contact and an effective date must be added before publication. Do not treat this draft as legal advice or as a final statement of the data practices of third-party services.
