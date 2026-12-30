\# G2 – A5: Integration Map



\*\*Project Title:\*\* Community Donation Ledger with Allocation Tracking



\*\*Assigned Responsibility:\*\* Engine 2 – Logic \& Rule



\## 1. Introduction



The integration map explains how the three engines work together in the Community Donation Ledger application.



\## 2. Engine Integration



\### Engine 1 – Data \& Integrity

\- Manages the MySQL database.

\- Stores donor, beneficiary, donation and allocation records.

\- Maintains primary keys, foreign keys and database constraints.

\- Provides stored information when requested.



\### Engine 2 – Logic \& Rule

\- Receives requests from the application interface.

\- Validates user input.

\- Applies donation and allocation business rules.

\- Checks available donation balance.

\- Prevents over-allocation.

\- Processes valid transactions.

\- Returns success or error results.



\### Engine 3 – Interface \& Access

\- Provides application pages and forms.

\- Accepts user input.

\- Sends requests to backend logic.

\- Displays transaction results and error messages.

\- Manages user access.



\## 3. Integration Flow



1\. The user enters donation or allocation details through the interface.

2\. Engine 3 sends the request to Engine 2.

3\. Engine 2 validates the details and checks business rules.

4\. Engine 2 communicates with Engine 1 to retrieve or store data.

5\. Engine 1 performs the required database operation.

6\. The result is returned to Engine 2.

7\. Engine 2 sends the response to Engine 3.

8\. Engine 3 displays the result to the user.



\## 4. Integration Example – Fund Allocation



When a user creates a fund allocation:



\- The interface collects the donation ID, beneficiary ID and amount.

\- Engine 2 checks whether the donation and beneficiary exist.

\- Engine 2 checks the available donation balance.

\- If the amount is valid, the allocation is saved in the database.

\- The result is displayed to the user.



\## 5. Integration Benefits



\- Maintains proper communication between engines.

\- Reduces invalid transactions.

\- Keeps donation and allocation records consistent.

\- Helps calculate accurate remaining balances.

\- Makes the system easier to maintain.



\## 6. Conclusion



The three engines work together to provide a reliable donation management system. Engine 2 acts as the business-rule layer between the interface and database, ensuring that transactions follow the required rules.

