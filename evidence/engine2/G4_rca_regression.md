# Gate 4 - Root Cause Analysis and Regression

**Project:** Community Donation Ledger with Allocation Tracking
**Responsibility:** Engine 2 - Logic & Rule

## Defect 1: failed audit write left a committed allocation
- **Symptom:** RB1 failed; allocation rows went from 21 to 22.
- **Investigation:** the console showed a foreign-key error on audit_log, yet the commit ran.
- **Root cause:** `AuditLogDAO.log` catches all exceptions, and the service also ignored them.
- **Fix:** `AllocationService` now calls `AuditLogDAO.insert`, which throws, so the transaction rolls back.

## Defect 2: cancelled allocation could be reactivated
- **Symptom:** DF1 failed; the donation balance became -1000.00.
- **Investigation:** allocate 1000, cancel, allocate 1000 again, reactivate the first.
- **Root cause:** `updateStatus` accepted any status change without a balance check.
- **Fix:** a CANCELLED allocation can no longer change to another status.

## Defect 3: stored password value accepted as the password
- **Symptom:** E3-14 returned 200; typing `sample_hash_1` logged in as admin.
- **Investigation:** login test using the value saved in `password_hash`.
- **Root cause:** `PasswordUtil.checkPassword` returned true when the input equalled the stored value.
- **Fix:** removed that direct comparison.
- **Still open:** the default sample passwords are still accepted for the sample accounts.

## Regression (same tests, before and after)
| Test | Before | After |
|---|---|---|
| UT1-UT4, CT1 | PASS | PASS |
| RB1 | FAIL | PASS |
| DF1 | FAIL | PASS |
| E3-14 | FAIL | PASS |
