# Gate 3 - Access and Contract Tests

**Project:** Community Donation Ledger with Allocation Tracking

Run on 31/12/2026 over HTTP on Tomcat 9 with JDK 21 and MariaDB 10.11 (the project targets MySQL 8), using the sample accounts. The browser screens were not clicked through.

E3 = login and role access. CT = contract tests from servlet to logic to database. E3-14 failed before the PasswordUtil fix and passes after it.

| ID | Test | Expected | Got | Result |
|---|---|---|---|---|
| E3-1 | Login as ADMIN | 200 | 200 | PASS |
| E3-2 | Login as DM | 200 | 200 | PASS |
| E3-3 | Login as AM | 200 | 200 | PASS |
| E3-4 | Login as V | 200 | 200 | PASS |
| E3-5 | Wrong password | 401 | 401 | PASS |
| E3-6 | Empty fields | 400 | 400 | PASS |
| E3-7 | API without session | 401 | 401 | PASS |
| E3-8 | Viewer adds donor | 403 | 403 | PASS |
| E3-9 | Viewer creates allocation | 403 | 403 | PASS |
| E3-10 | Donation manager creates allocation | 403 | 403 | PASS |
| E3-11 | Allocation manager records donation | 403 | 403 | PASS |
| E3-12 | Non-admin reads audit log | 403 | 403 | PASS |
| E3-13 | Access after logout | 401 | 401 | PASS |
| E3-14 | Stored hash value used as password | 401 | 401 | PASS |
| CT-1 | Add donor | 201 | 201 | PASS |
| CT-2 | Record donation for that donor | 201 | 201 | PASS |
| CT-3 | Add beneficiary | 201 | 201 | PASS |
| CT-4 | Allocate 400 of 1000 | 201 | 201 | PASS |
| CT-5 | Allocate 601 when 600 remains | 400 | 400 | PASS |
| CT-6 | Cancel allocation | 200 | 200 | PASS |
| CT-7 | Reactivate cancelled allocation | 400 | 400 | PASS |
| CT-8 | Admin reads audit log | 200 | 200 | PASS |

Script: `web_test.py` (needs the app on localhost:8081; it adds test rows, so use a copy of the database).
