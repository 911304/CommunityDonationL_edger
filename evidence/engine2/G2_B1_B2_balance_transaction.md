# G2 - B1 and B2: Derived Balance and Transaction Boundary

**Project:** Community Donation Ledger with Allocation Tracking
**Responsibility:** Engine 2 - Logic & Rule

## B1 - Balance is derived, never stored
Remaining = donation amount - sum of non-cancelled allocations.

```sql
SELECT d.amount - COALESCE(SUM(CASE WHEN a.status <> 'CANCELLED'
       THEN a.amount ELSE 0 END), 0) AS remaining
FROM donation d
LEFT JOIN allocation a ON d.donation_id = a.donation_id
WHERE d.donation_id = ?
GROUP BY d.donation_id, d.amount;
```

## B2 - What must succeed or fail together
Lock donation, check balance, insert allocation, insert audit row.
- The lock and check stay with the insert so two requests cannot spend the same money.
- The audit row stays with the insert so no money movement is left without a record.

A status change and its audit row also form one transaction.
