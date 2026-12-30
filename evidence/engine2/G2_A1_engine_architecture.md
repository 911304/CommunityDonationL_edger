\# G2 – A1: System Architecture



\*\*Project Title:\*\* Community Donation Ledger with Allocation Tracking



\*\*Theme:\*\* Theme 3 – Ledger and Money Systems



\*\*Assigned Responsibility:\*\* Engine 2 – Logic \& Rule



\## 1. System Overview



The Community Donation Ledger is a web-based application designed to manage donors, beneficiaries, donations and fund allocations. It maintains donation transaction records and calculates the remaining balance.



\## 2. Three Engine Architecture



\### Engine 1 – Data \& Integrity

\- Stores donor, beneficiary, donation and allocation records.

\- Maintains database tables and relationships.

\- Ensures data integrity using keys and constraints.



\### Engine 2 – Logic \& Rule

\- Validates donation and allocation details.

\- Checks that amounts are greater than zero.

\- Checks available donation balance before allocation.

\- Prevents allocation beyond available funds.

\- Calculates the remaining balance.

\- Applies allocation status rules.

\- Ensures transaction consistency.



\### Engine 3 – Interface \& Access

\- Provides the user interface.

\- Accepts user input.

\- Sends requests to backend logic.

\- Displays results and error messages.

\- Controls user access.



\## 3. Communication Between Engines



1\. Engine 3 receives information from the user.

2\. Engine 2 validates the information and applies business rules.

3\. Engine 1 stores or retrieves the required data.

4\. The result is returned through Engine 3 to the user.



\## 4. Engine 2 Responsibility



My assigned work is Engine 2 – Logic \& Rule. I am responsible for business validation, donation balance checking, allocation rules and transaction processing.



\## 5. Conclusion



The three engines work together to maintain accurate donation records and reliable fund allocation. Engine 2 ensures that transactions follow the required business rules.

