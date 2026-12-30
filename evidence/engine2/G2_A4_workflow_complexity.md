\# G2 – A4: Workflow Complexity



\*\*Project Title:\*\* Community Donation Ledger with Allocation Tracking



\*\*Assigned Responsibility:\*\* Engine 2 – Logic \& Rule



\## 1. Introduction



Workflow complexity describes the steps and rules involved in processing donation and fund allocation transactions in the Community Donation Ledger.



\## 2. Donation Workflow



1\. Receive donor and donation details.

2\. Check that all required fields are entered.

3\. Validate that the donation amount is greater than zero.

4\. Verify the donor record.

5\. Save the donation details in the database.

6\. Display a success or error message.



\## 3. Allocation Workflow



1\. Receive donation ID, beneficiary ID, allocation amount and purpose.

2\. Check that all required details are provided.

3\. Verify that the donation exists.

4\. Verify that the beneficiary exists.

5\. Check that the allocation amount is greater than zero.

6\. Calculate the available donation balance.

7\. Check whether the requested amount is within the available balance.

8\. Save the allocation if all validations pass.

9\. Update the allocation status.

10\. Display the result to the user.



\## 4. Business Rules



\- Allocation amount must be greater than zero.

\- Allocation must not exceed the available donation balance.

\- A valid donor and beneficiary must exist.

\- Required fields cannot be empty.

\- Allocation status must be valid.

\- Cancelled allocations should not be counted as active allocated funds.



\## 5. Balance

