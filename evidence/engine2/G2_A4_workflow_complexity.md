# G2 - A4: Workflow Design and Complexity

**Project:** Community Donation Ledger with Allocation Tracking
**Responsibility:** Engine 2 - Logic & Rule

## Allocation algorithm
1. Reject an empty purpose or an amount that is not positive.
2. Start a transaction and lock the donation row (`SELECT ... FOR UPDATE`).
3. Check that the donation, beneficiary and admin exist.
4. Sum the non-cancelled allocations of that donation.
5. Reject if the amount exceeds donation minus that sum.
6. Insert the allocation and the audit row, then commit. Any failure rolls back.

## Complexity
Let k be the number of allocations on one donation. Primary-key lookups are O(log n). With the index on `allocation.donation_id` (created for the foreign key), summing is O(log n + k). Time is O(log n + k); extra application memory is O(1). Requests on the same donation wait for the lock, so they run one at a time.
