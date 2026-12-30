# Gate 3 - Engine 2 Implementation and Tests

**Project:** Community Donation Ledger with Allocation Tracking
**Responsibility:** Engine 2 - Logic & Rule

Environment: JDK 21, MariaDB 10.11 (the project targets MySQL 8), service layer only. Run on 31/12/2026 after the fixes in G4.

| ID | Test | Result |
|---|---|---|
| UT1 | Valid allocation, derived balance 1000 - 400 = 600 | PASS |
| UT2 | 601 against balance 600 | PASS, rejected |
| UT3 | Zero and negative amounts | PASS, rejected |
| UT4 | Unknown donation | PASS, rejected |
| RB1 | Audit insert forced to fail | PASS, no allocation row left (21 before, 21 after) |
| CT1 | Two simultaneous postings of the full balance, 20 runs | PASS, exactly one accepted each run |

**KPI:** mean allocation time 2.7 ms over 100 sequential runs on a local test database.

Run `com.givetrack.util.Engine2Test` on a test copy of the database (it inserts rows and needs admin, app_user, donor and beneficiary with id 1).
