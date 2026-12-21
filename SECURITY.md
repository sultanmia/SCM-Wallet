# Security Policy

## Scope and status

SCM Wallet is an early-stage Android application. The current implementation connects to an external wallet using Reown AppKit, reads BNB and SCM balances from a public BNB Smart Chain RPC endpoint, and prepares transaction requests for approval in the connected wallet.

The project has not been independently security-audited. Wallet connection or transaction-request functionality must not be interpreted as an audit, certification, or guarantee of safety.

## Reporting a vulnerability

Please do not publish exploit details, private keys, recovery phrases, personal data, or information that could put wallet holders at risk in a public issue.

Until a dedicated security contact is published, report a suspected vulnerability through a private GitHub security advisory for this repository, if that feature is available. If private reporting is unavailable, open an issue requesting a private contact channel without including exploit details.

Include a concise description of the affected component, Android and app versions where relevant, safe reproduction steps, and a suggested mitigation if known.

Do not test against wallets or accounts that you do not own or have explicit permission to test.

## User safety guidance

- Never share a seed phrase, private key, wallet password, or one-time authentication code.
- Verify the network is BNB Smart Chain and independently verify the SCM contract address before approving a token transfer.
- Review every transaction in the connected wallet. Check the recipient, asset, amount, contract interaction, and network fee.
- Treat a wallet prompt as a request for approval, not proof that a transaction succeeded.
- Use test amounts while the application remains unaudited and under development.

## Security work still required

Before a production release, the project should complete a documented threat model, dependency and build review, transaction-input and precision tests, RPC failure and response validation, deep-link validation, privacy review, and an independent security assessment.
