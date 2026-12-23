# SCM Token Holder Reconciliation

**Snapshot date:** 17 December 2026  
**Network:** BNB Smart Chain  
**Token contract:** 0x1bcb0cd9b738265894b3763b9459182b60c88eab  
**Status:** Historical holder export reconciled arithmetically; current balances and beneficial ownership not independently verified.

## 1. Source record

The project owner supplied the following BscScan holder CSV on 17 December 2026. All four rows showed `PendingBalanceUpdate=No`.

| Holder address | SCM balance | Share of 500,000,000 SCM |
| --- | ---: | ---: |
| 0xa4fcc8591d55ecb60a007a43f395b6a17b5f9499 | 499,970,000 | 99.994% |
| 0x237d3e555110333db1b6ff2fe37623db3728ae98 | 10,000 | 0.002% |
| 0x345a5a8057710fa8140d5c93d13f4ec5ee6176de | 10,000 | 0.002% |
| 0xc1565d566c592cb52b638d3e56adbde1651de31b | 10,000 | 0.002% |
| **Total** | **500,000,000** | **100.000%** |

Arithmetic checks:
- Three smaller wallets: 30,000 SCM (0.006%).
- Largest wallet: 499,970,000 SCM (99.994%).
- Sum of the four balances: 500,000,000 SCM.
- The reported CSV therefore reconciles exactly to the stated total supply.

## 2. Ownership and discrepancy notes

The project owner stated that all four addresses are personally controlled and that the transfers between them were internal wallet transfers. This is an owner statement, not independently established beneficial-ownership evidence. A holder export identifies addresses and balances; it does not establish that one person controls those addresses.

A separate earlier statement recorded a Binance Wallet balance of 470,000,000 SCM. The 17 December holder CSV instead shows 499,970,000 SCM at the largest address. The difference is 29,970,000 SCM. The available record does not contain transaction hashes or dates sufficient to explain this discrepancy. Therefore:
- Do not treat 470,000,000 SCM as the reconciled balance.
- Do not silently replace the CSV snapshot with the earlier figure.
- Treat the 17 December CSV as the latest supplied holder snapshot, not as a live balance.
- Obtain a fresh holder export and transaction evidence before using these figures in a grant, exchange, or public disclosure.

## 3. Circulating supply treatment

The 500,000,000 SCM total is the stated on-chain supply in the supplied record. It is not the same as circulating supply. The earlier proposal to circulate 100,000,000 SCM initially and release the remaining 400,000,000 SCM gradually over two years is a planning proposal only. No vesting contract, lock, or binding on-chain release mechanism has been evidenced in the records reviewed for this reconciliation.

Until a current wallet-by-wallet schedule and supporting evidence are available, publish total supply only and label circulating supply and allocation details as unverified or proposed.

## 4. Evidence required to close reconciliation

1. A fresh BscScan holder CSV for the exact contract address, downloaded on the date of final review.
2. Current balance evidence for each project-controlled wallet, with full addresses.
3. Transaction hashes and dates for transfers between the four listed addresses and any later movements that explain the 29,970,000 SCM discrepancy.
4. A signed project-owner declaration mapping each address to its role (personal/project treasury, exchange deposit, liquidity, community, or other). Do not publish private keys, seed phrases, passwords, or other secrets.
5. If an address is an exchange deposit address, obtain the exchange deposit/withdrawal record or other suitable evidence; do not infer ownership from a wallet label alone.

## 5. Disclosure wording pending fresh evidence

“SCM has a stated total supply of 500,000,000 tokens. A holder export supplied on 17 December 2026 reconciled to that total across four addresses, with 499,970,000 SCM in the largest address and 30,000 SCM across three smaller addresses. The project owner has stated that the addresses are under their control; this ownership has not been independently verified. These are historical snapshot figures and are not a representation of current balances or circulating supply.”

## 6. Review conclusion

**Arithmetic reconciliation:** Pass for the supplied 17 December 2026 CSV.  
**Current on-chain balance verification:** Pending fresh explorer data.  
**Beneficial ownership verification:** Pending documentary evidence.  
**470,000,000 vs 499,970,000 SCM discrepancy:** Unresolved.  
**Circulating-supply and vesting claims:** Not approved for public presentation as confirmed facts.
