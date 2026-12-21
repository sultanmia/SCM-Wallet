# SCM Wallet

SCM Wallet is an Android wallet interface for the SultanCoin (SCM) project on BNB Smart Chain. The current application is built with Kotlin and Jetpack Compose and connects to an external wallet through Reown AppKit / WalletConnect.

> **Status: early development.** This repository contains an initial Android implementation. It has not been independently security-audited or declared production-ready. Use test amounts only until the security and release checklist is complete.

## Current implementation

- External wallet connection through Reown AppKit.
- BNB Smart Chain network selection (chain ID 56).
- BNB and SCM balance reads through a public BNB Smart Chain JSON-RPC endpoint.
- SCM and BNB transfer request preparation. The connected wallet is asked to sign and submit the transaction.
- Receive address display and QR-code generation.
- Copy-address actions and links to BscScan for token and address information.
- A basic activity page that links to the connected address on BscScan.

The activity page currently opens the explorer; it does not provide an in-app indexed transaction history.

## Network and token configuration

| Setting | Current value |
| --- | --- |
| Network | BNB Smart Chain |
| Chain ID | 56 (eip155:56) |
| Native asset | BNB |
| Token | SultanCoin (SCM) |
| SCM contract | 0x1bcb0cd9b738265894b3763b9459182b60c88eab |
| Explorer | https://bscscan.com |
| RPC endpoint | Public BNB Smart Chain data-seed endpoint |

Always verify the token contract address independently before sending SCM. Network configuration and contract details should be checked again before every production release.

## Technology

- Kotlin
- Android Gradle Plugin
- Jetpack Compose and Material
- Reown Android Core and AppKit
- OkHttp for JSON-RPC requests
- ZXing for QR-code generation

The Android application uses Java 17 bytecode settings. The current Gradle configuration targets Android API 36 and has a minimum SDK of 24.

## Build

The repository currently does not include a Gradle Wrapper. A compatible Gradle installation and Android SDK are required.

1. Clone this repository.
2. Open the project in Android Studio with a compatible Android Gradle Plugin / Gradle setup, or install the Gradle version used by the CI workflow.
3. Ensure Android SDK platforms and build tools required by compileSdk 37 are installed.
4. Build the debug APK with: gradle :app:assembleDebug

The debug APK is produced at app/build/outputs/apk/debug/app-debug.apk.

GitHub Actions is configured to run a debug build on pushes and pull requests targeting main, and on manual workflow dispatch.

## Wallet and transaction safety

- SCM Wallet uses an external connected wallet for transaction signing. The app source does not implement local private-key or recovery-phrase storage.
- Never enter or share a recovery phrase or private key in this app, an issue, or a support message.
- Check the connected wallet, BNB Smart Chain network, recipient address, token contract, amount, and estimated network fee before approving any transaction.
- A transaction request being sent to the connected wallet does not mean the transaction has been confirmed on-chain.
- Public RPC providers may observe request metadata such as IP address and queried wallet addresses.
- The current implementation is an early version and has not been independently audited. Do not use it to store or transfer funds you cannot afford to lose.

See SECURITY.md for reporting security concerns and the current security scope.

## Development status and planned work

See docs/ROADMAP.md. Planned work is not a statement that a feature is already implemented.

## License

This project is distributed under the MIT License. See LICENSE.
