# SCM Wallet

SCM Wallet is an early-stage Android wallet interface for SultanCoin (SCM) on BNB Smart Chain. It is built with Kotlin and Jetpack Compose and connects to an external wallet through Reown AppKit / WalletConnect.

> **Development status:** The project has passed automated debug-build and unit-test checks, but it has not been independently security-audited or tested across physical devices. It is not represented as production-ready. Use only small test amounts while validation remains incomplete.

## Current application features

- External wallet connection through Reown AppKit.
- BNB Smart Chain support (eip155:56 / chain ID 56).
- BNB and SCM balance reads from a public BNB Smart Chain JSON-RPC endpoint.
- SCM and BNB transfer request preparation; the connected wallet signs and submits transactions.
- Receive address display and QR-code generation.
- Copy-address actions and BscScan links.
- In-app recent SCM Transfer-event history, including incoming and outgoing transfers.
- Balance refresh when the app resumes and Activity history refresh when the Activity page is active.

The in-app history scans only the latest 5,000 BNB Smart Chain blocks and displays up to 30 matching SCM transfer events. It does not include native BNB transfers and is not a complete historical index. A public RPC endpoint may limit or reject large log queries.

## Network and token configuration

| Setting | Value |
| --- | --- |
| Network | BNB Smart Chain |
| Chain ID | 56 (eip155:56) |
| Native asset | BNB |
| Token | SultanCoin (SCM) |
| SCM contract | 0x1bcb0cd9b738265894b3763b9459182b60c88eab |
| Explorer | https://bscscan.com |
| RPC endpoint | Public BNB Smart Chain data-seed endpoint |

Verify the network and SCM contract address independently before approving any transaction.

## Technology

- Kotlin and Jetpack Compose
- Android Gradle Plugin and Java 17 bytecode
- Reown Android Core and AppKit
- OkHttp for JSON-RPC requests
- ZXing for QR-code generation

The Android project targets API 36, compiles against API 37, and supports Android API 24 and newer.

## CI build

GitHub Actions runs unit tests and creates a debug APK on pushes and pull requests targeting `main`, and on manual workflow dispatch. CI artifacts are debug builds, not Play Store release packages. A reproducible release-signing configuration and a Gradle Wrapper remain release-readiness tasks.

Build locally with a compatible Android SDK and Gradle installation:

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
```

## Wallet and transaction safety

- Transaction signing is delegated to the connected external wallet. This application does not implement local private-key or recovery-phrase storage.
- Never enter or share a recovery phrase, private key, wallet password, or one-time authentication code.
- Check the connected account, BNB Smart Chain network, recipient, asset, token contract, amount, and network fee in the external wallet before approving.
- A request being sent to the connected wallet does not mean the transaction has been mined or confirmed.
- Public RPC providers may observe request metadata, including IP address and queried wallet addresses.
- WalletConnect integration, deep-link handling, transaction flows, and device installation/upgrade behavior still require physical-device testing.
- This project has not been independently audited. Do not use it for funds you cannot afford to lose.

See [SECURITY.md](SECURITY.md) for reporting guidance and security scope, and [docs/ROADMAP.md](docs/ROADMAP.md) for remaining work.

## License

MIT. See [LICENSE](LICENSE).
