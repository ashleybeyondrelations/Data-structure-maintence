# Reduced Customer and Bill-to schema validation

Both examples were created through the standard Table/Field forms, Update schema, Build interface and generated record editor. Only synthetic sample data was entered. No additional video was recorded.

The primary comparison is the original Java ERP read-only database `beycube_reference_20261102`. The current app copies are compared separately below.

| New table | Original ERP table | Included / omitted columns | Result |
| --- | --- | --- | --- |
| `AZ1795` · `validationCustomer` | `aparCustomer` | 6 / 172 | Exact selected-column and primary-key match |
| `AZ1796` · `validationCustomerBillto` | `aparCustomerBillto` | 7 / 314 | Exact selected-column and primary-key match |

For every included column, SQL name, type/width, nullability, default, EXTRA, character set and collation match. Both native tables use InnoDB and utf8mb3_general_ci, matching their originals. The source tables have no foreign keys. Each generated browser/editor saved and displayed one synthetic record; independent SQL reads confirmed every saved value.

## validationCustomer

| Field | SQL column | SQL type | Nullable | Default |
| --- | --- | --- | --- | --- |
| C000 | `customerId` | `varchar(8)` | NO | NULL / none |
| A001 | `customerDesc` | `varchar(90)` | YES | NULL / none |
| A002 | `nickname` | `varchar(90)` | YES | NULL / none |
| A003 | `addressLine1` | `varchar(90)` | YES | NULL / none |
| A007 | `city` | `varchar(50)` | YES | NULL / none |
| A011 | `postalCode` | `varchar(12)` | YES | NULL / none |

Java key metadata: 1 segment(s), 8 total characters.

## validationCustomerBillto

| Field | SQL column | SQL type | Nullable | Default |
| --- | --- | --- | --- | --- |
| C000 | `customerId` | `varchar(8)` | NO | NULL / none |
| C001 | `customerBilltoId` | `varchar(6)` | NO | NULL / none |
| A001 | `customerBilltoDesc` | `varchar(90)` | YES | NULL / none |
| A002 | `nickname` | `varchar(20)` | YES | NULL / none |
| A003 | `addressLine1` | `varchar(30)` | YES | NULL / none |
| A007 | `city` | `varchar(30)` | YES | NULL / none |
| A011 | `postalCode` | `varchar(12)` | YES | NULL / none |

Java key metadata: 2 segment(s), 14 total characters.

## Difference from the current app copies

The migrated `arCustomer` and `arCustomerBillto` copies use a technical `__legacy_hash` primary key, nullable business-key columns and utf8mb4_bin text storage. These new tables reproduce the original ERP business-key primary keys and utf8mb3 text profile. Those differences from the migrated app copies are explicit; they are not claimed as matches. Neither source table was altered.

Every omitted source column and every selected-column difference from the current app is enumerated in [the machine-readable comparison](../validation/customer-billto-schema-comparison.json). Omitted columns and their dependent business behavior were outside this reduced test. [UI execution log](../validation/customer-billto-authoring-ui.log) and [independent verification](../validation/customer-billto-verification.log) provide the checks.

The examples remain under **Design and administration → Validation customer / Validation customer billto**, with generated containers `AZ1795MASTER` and `AZ1796MASTER`.
