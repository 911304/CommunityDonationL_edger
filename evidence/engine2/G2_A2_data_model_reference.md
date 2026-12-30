# G2 – A2: Data Model Reference

**Project Title:** Community Donation Ledger with Allocation Tracking

**Assigned Responsibility:** Engine 2 – Logic & Rule

## 1. Database Overview

The project uses a MySQL relational database named `givetrack_db` to store and manage donation-related information.

## 2. Main Database Tables

The database contains the following main tables:

- **admin:** Stores administrator information.
- **app_user:** Stores application login details and user roles.
- **donor:** Stores donor information.
- **beneficiary:** Stores beneficiary information.
- **donation:** Stores donation details received from donors.
- **allocation:** Stores fund allocation details linked to donations and beneficiaries.
- **audit_log:** Maintains records of tracked user actions and changes.

## 3. Table Relationships

1. One donor can make multiple donations.
2. One donation can have multiple allocations.
3. One beneficiary can receive multiple allocations.
4. Each allocation is connected to one donation and one beneficiary.
5. Administrators manage donation and allocation records.

## 4. Data Integrity

The database uses:

- Primary keys to identify records uniquely.
- Foreign keys to maintain relationships between tables.
- Unique email constraints.
- Positive-amount constraints.
- Role and allocation-status values to maintain valid records.

## 5. Allocation Status

The allocation module supports four statuses:

- PENDING
- ALLOCATED
- FULFILLED
- CANCELLED

## 6. Engine 2 Responsibility

Engine 2 uses the database relationships and stored records to validate allocation requests, check available donation balances, prevent over-allocation and maintain transaction consistency.

## 7. Conclusion

The relational data model connects donors, donations, beneficiaries and allocations. These relationships help Engine 2 apply business rules and maintain accurate fund allocation records.

## 8. ER Diagram (keys and relationships)

```mermaid
erDiagram
  DONOR ||--o{ DONATION : makes
  ADMIN ||--o{ DONATION : records
  DONATION ||--o{ ALLOCATION : funds
  BENEFICIARY ||--o{ ALLOCATION : receives
  ADMIN ||--o{ ALLOCATION : records
  APP_USER ||--o{ AUDIT_LOG : generates
  DONOR { int donor_id PK }
  ADMIN { int admin_id PK }
  APP_USER { int user_id PK }
  BENEFICIARY { int beneficiary_id PK }
  DONATION { int donation_id PK
    int donor_id FK
    int admin_id FK
    decimal amount "CHECK > 0" }
  ALLOCATION { int allocation_id PK
    int donation_id FK
    int beneficiary_id FK
    int admin_id FK
    decimal amount "CHECK > 0"
    enum status }
  AUDIT_LOG { int audit_id PK
    int user_id FK }
```
