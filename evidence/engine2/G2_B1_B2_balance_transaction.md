\# G2 – B1 \& B2: Balance Calculation and Transaction Logic



\*\*Project Title:\*\* Community Donation Ledger with Allocation Tracking



\*\*Assigned Responsibility:\*\* Engine 2 – Logic \& Rule



\## 1. Introduction



Balance calculation and transaction processing are important parts of the Community Donation Ledger. They help maintain correct donation balances and prevent invalid fund allocations.



\## 2. B1 – Balance Calculation



The system calculates the remaining donation balance using the following formula:



\*\*Remaining Balance = Total Donation Amount − Active Allocated Amount\*\*



\### Balance Calculation Steps



1\. Receive the donation ID.

2\. Retrieve the donation amount.

3\. Calculate the total active allocations linked to that donation.

4\. Subtract the allocated amount from the donation amount.

5\. Display the remaining balance.



\### Example



| Description | Amount |

|---|---:|

| Total Donation | ₹10,000 |

| Allocated Amount | ₹4,000 |

| Remaining Balance | ₹6,000 |



The remaining balance is ₹6,000.



\### Balance Validation Rules



\- Donation amount must be greater than zero.

\- Allocation amount must be greater than zero.

\- Allocation must not exceed the available balance.

\- Cancelled allocations should not be included in active allocated funds.

\- The balance should be recalculated using transaction records.



\## 3. B2 – Transaction Processing



Transaction processing ensures that donation and allocation records are handled correctly.



\### Allocation Transaction Steps



1\. Receive allocation details from the user.

2\. Validate the required input fields.

3\. Check whether the donation exists.

4\. Check whether

