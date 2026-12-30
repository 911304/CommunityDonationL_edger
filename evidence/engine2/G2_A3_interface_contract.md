\# G2 – A3: Interface Contract



\*\*Project Title:\*\* Community Donation Ledger with Allocation Tracking



\*\*Assigned Responsibility:\*\* Engine 2 – Logic \& Rule



\## 1. Introduction



An interface contract defines how the frontend, backend logic and database communicate with each other in the Community Donation Ledger system.



\## 2. Main Operations



Engine 2 handles the following operations:



\- User login validation.

\- Donor and beneficiary data validation.

\- Donation recording validation.

\- Fund allocation validation.

\- Available balance checking.

\- Allocation status management.



\## 3. Input and Output



| Operation | Input | Expected Output |

|---|---|---|

| Login | Username and password | Login success or error |

| Add Donation | Donor details and amount | Donation saved or validation error |

| Add Allocation | Donation ID, beneficiary ID, amount and purpose | Allocation saved or error |

| Check Balance | Donation ID | Available donation balance |

| Update Status | Allocation ID and status | Updated status

