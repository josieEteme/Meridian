\# Meridian Trade Validator 



A command-line tool that validates and cleans trade data from CSV,

producing a clean trades file and a log of every data quality finding.



\## Why this exists



Trade data from upstream systems can arrive with duplicate IDs, missing

fields, mixed date formats, and invalid prices. Checking this by hand is

slow, inconsistent, and hard to audit. This tool runs the same checks the

same way on every file, reports exactly what it found, and writes a clean

output file for downstream use.



\# What it checks



| Dimension | Checks |

|---|---|

| \*\*Completeness\*\* | Missing trade ID, instrument ID, instrument type, trade date, buyer, seller, quantity, price, trade status |

| \*\*Validity\*\* | Trade ID format (`TRD-` + 10 hex characters), date format and real calendar dates, numeric quantity and price, price range ($10.00 to $500.00), quantity range (100 to 50,000), negative prices, allowed trade statuses |

| \*\*Uniqueness\*\* | Duplicate trade IDs |

| \*\*Consistency\*\* | Buyer equals seller (self trades), instrument ID not in the reference table, instrument type that does not match the instrument ID |

| \*\*File structure\*\* | Missing file, empty file, header only, missing required columns, rows with the wrong number of fields |



Dates in `YYYY.MM.DD` format are normalized to ISO (`YYYY-MM-DD`).





\## Requirements



\- Java 21

\- Maven 3.x



\## Build, run, and test



Run all commands from the project root



```powershell

mvn clean package

```



\*\*Run:\*\*



```powershell

.\\meridian --validate

```



`meridian.cmd` is a small launcher for the underlying command. If the launcher doesn't work on your system, use this instead:



```powershell

java -jar target\\meridian-1.0.0.jar --validate

```



\*\*Run the tests only:\*\*



```powershell

mvn test

```



\## Input



A CSV file with this header (all nine columns required):



`trade\_id,instrument\_id,instrument\_type,trade\_date,buyer,seller,quantity,price,trade\_status`



Reads from csv file: `meridian\_trades\_small.csv`





| File | Contents |

|---|---|

| `output/clean\_trades.csv` | Wrong values are rejected (negative or out-of-range prices, bad formats, unknown references). Incomplete or non-unique records (blank instrument ID, blank buyer/seller, duplicate trade IDs) are flagged and kept, because the source documentation describes them as genuine trades |

| `errors.log` | Count of each finding, with timestamps |





\## Sample results



On a 1,000-row sample file:


 ```

LOADED: 1000 rows, 9 cols from meridian\_trades\_small.csv

LOADED CLEAN TRADES: 974 rows, 9 cols after validation checks

WRITING CLEAN DATA TO: output\\clean\_trades.csv

ERROR: price\_outOf\_range: 26

ERROR: non\_iso\_dates: 96

ERROR: negative\_price: 23

ERROR: duplicate\_trade\_id: 48

ERROR: missing\_buyer: 11

ERROR: missing\_instrument\_id: 88

ERROR: missing\_seller: 22

```



These rates match the defect rates documented for the source dataset

(for example, about 8% missing instrument IDs and about 10% non-ISO dates).







\## Design decisions and assumptions



\- \*\*Reject wrong values; flag incomplete or non-unique records.\*\*

&#x20; Negative or out-of-range prices, bad formats, and unknown references

&#x20; cause a row to be rejected. Blank instrument IDs, blank buyer or seller,

&#x20; and duplicate trade IDs are counted and logged, but the row is kept,

&#x20; because the source documentation describes them as genuine trades.

\- \*\*Negative prices are errors\*\* and are also counted as out of range.

&#x20; `negative\_price` is a subset of `price\_outOf\_range`, so don't add them.

\- \*\*Price range:\*\* $10.00 to $500.00 inclusive \[confirm your MAX\_PRICE].

\- \*\*Ambiguous dates:\*\* `DD/MM/YYYY` and `MM-DD-YYYY` are not converted,

&#x20; because day and month order cannot be determined reliably. They are

&#x20; validated for plausibility only.

\- \*\*Buyer and seller\*\* are not validated against a broker list, because

&#x20; none was provided.

\- \*\*Instrument reference data\*\* is hardcoded from the master table.







\## Testing



Unit tests (JUnit 5) use small mock CSV files in `src/test/resources`,

one per finding category, plus a fully clean file that must produce zero

errors. Tests also cover boundary values (such as quantity 99, 100,

50,000, 50,001). Run them with `mvn test`.





\## Limitations and next-steps



\- CSV input only; JSON ingestion and CSV/JSON reconciliation are next steps

\- A `--strict` mode that also rejects incomplete records

\- Validation of buyer and seller once a broker list is supplied

\- Tested on a 1,000-row sample; full 100,000-row run is a next step





\## Requirement: Trade Data Validation (from the Meridian Product Owner)



\*\*User story\*\*



\*\*As the\*\* Meridian product owner,

\*\*I need\*\* a command-line tool that validates incoming trade files against

our documented data quality rules and produces a clean output file,

\*\*so that\*\* defective trade records are identified and reported before they

reach settlement, reconciliation, reporting, or audit.



\*\*Acceptance criteria\*\*



1\. \*\*Run command:\*\* The tool runs from a single command, `meridian --validate`.

2\. \*\*Detection:\*\* The tool detects and counts each documented defect type:

&#x20;  missing fields, duplicate trade IDs, non-ISO and invalid dates, negative

&#x20;  and out-of-range prices, out-of-range quantities, invalid formats,

&#x20;  self trades, and unknown or mismatched instrument references.

3\. \*\*Normalization:\*\* Dates in `YYYY.MM.DD` format are converted to ISO

&#x20;  (`YYYY-MM-DD`). Ambiguous day/month formats are not guessed.

4\. \*\*Reject vs. flag policy:\*\* Rows with wrong values (invalid format, out of

&#x20;  range, negative price, unknown reference) are rejected. Rows that are only

&#x20;  incomplete or non-unique (blank fields, duplicate trade IDs) are flagged

&#x20;  and kept.

5\. \*\*Output:\*\* The tool writes `output/clean\_trades.csv` and an

&#x20;  `errors.log` containing the count of each finding with a timestamp.

6\. \*\*Consistency:\*\* The same input file always produces the same output

&#x20;  and the same counts.

7\. \*\*Failure handling:\*\* A missing, empty, header-only, or malformed file

&#x20;  (missing columns, wrong field counts) stops the run with a clear message.

8\. \*\*Accuracy evidence:\*\* Each check is verified by automated unit tests,

&#x20;  including boundary values and a fully clean file that produces zero errors.

9\. \*\*Documentation:\*\* The README states the run command, assumptions, and

&#x20;  known limitations.



\*\*(future work):\*\* JSON input, buyer/seller validation against

a broker list, management summary reporting.





