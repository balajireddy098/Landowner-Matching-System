# Landowner Matching System

## 1. Project Overview

The Landowner Matching System helps land records officers identify records that may belong to the same person despite differences in spelling, initials and word order.

The system uses NLP-based name similarity, phonetic matching, father's name and village information to identify probable matches. Permanent record links are created only after officer approval.

## 2. Business Problem

Farmers face delays in obtaining bank loans because their names appear differently across land records.

Traditional exact-match searches fail to identify spelling variations, missing initials and changes in word order, resulting in repeated visits and manual verification.

## 3. Technology Stack

- Java — Backend business logic
- Spring Boot — REST APIs
- Spring Security — Officer authentication and CSRF protection
- MySQL — Record storage and audit history
- Python — NLP matching engine
- RapidFuzz — Spelling similarity
- Custom phonetic matching — Sound similarity
- FastAPI and Uvicorn — Python API integration
- HTML, CSS and JavaScript — User interface

## 4. System Architecture

Frontend → Spring Boot Backend → Python Matching API

Spring Boot Backend → MySQL Database

The frontend communicates with Spring Boot through REST APIs. Spring Boot retrieves land records from MySQL and sends record details to the Python matching engine.

## 5. Matching Algorithm

The final matching score is calculated using:

| Matching component | Weight |
|---|---:|
| Name spelling similarity | 45% |
| Phonetic similarity | 15% |
| Father's name similarity | 25% |
| Village similarity | 15% |

Matching threshold: 85 out of 100.

Records meeting the threshold are recommended for officer review. The score represents heuristic similarity, not a probability of identity.

## 6. Root Cause Analysis

Twenty synthetic failed searches were analysed.

| Root cause | Count | Percentage |
|---|---:|---:|
| Initials | 9 | 45% |
| Spelling variations | 7 | 35% |
| Word-order differences | 4 | 20% |

Initial-related differences were the most common cause in the sample.

## 7. Evaluation Results

The matching engine was evaluated using 200 synthetic labelled name pairs.

| Metric | Result |
|---|---:|
| True positives | 100 |
| True negatives | 90 |
| False positives | 10 |
| False negatives | 0 |
| Accuracy | 95% |
| Precision | 90.91% |
| Recall | 100% |
| F1 score | 95.24% |

The system achieved the required minimum recall target of 90% on the synthetic evaluation dataset.

## 8. Application Features

- Probable landowner match identification
- Individual similarity scores
- Officer authentication
- Manual approval and rejection
- Duplicate link prevention
- Officer audit history
- Mandatory matching validation for new records
- Reviewed-candidate filtering
- Prevention of new record insertion when the matching service is unavailable

## 9. Project Structure

```text
Landowner-Matching-System/
├── backend/
├── frontend/
│   ├── index.html
│   ├── style.css
│   └── script.js
├── matching-engine/
│   ├── generate_data.py
│   ├── root_cause_analysis.py
│   ├── matcher.py
│   ├── evaluate.py
│   ├── import_data.py
│   └── app.py
├── database/
│   ├── schema.sql
│   └── seed_data.sql
├── data/
│   ├── land_records.csv
│   ├── name_pairs.csv
│   └── failed_searches.csv
├── outputs/
│   ├── root_cause_analysis.csv
│   └── evaluation_results.csv
└── README.md
```

## 10. Running the Application

### Prerequisites

- Java 21
- Python
- MySQL Server
- Maven Wrapper
- Configured MySQL database and application user

### Start the Python Matching API

Open CMD from the project directory.

```cmd
cd matching-engine
.venv\Scripts\activate
python -m uvicorn app:app --host 127.0.0.1 --port 8000
```

### Start Spring Boot

Open another CMD terminal from the project directory.

```cmd
cd backend
set "DB_PASSWORD=YourDatabasePassword"
set "OFFICER_PASSWORD=YourOfficerPassword"
mvnw.cmd spring-boot:run
```

### Open the Application

Visit:

http://127.0.0.1:8080/

Authenticate using the configured officer credentials.

## 11. Final Database Results

| Database table | Records |
|---|---:|
| Land records | 202 |
| Approved record links | 2 |
| Audit logs | 4 |

The audit logs contain two approved decisions and two rejected decisions.

## 12. Permanent Fix

Every new land record must pass the matching validation before insertion.

If probable matches exist, registration is blocked for further verification. Existing records are progressively reconciled through officer-approved links.

## 13. Limitations

- Evaluation uses synthetic data rather than real government records.
- Matching weights and thresholds are heuristic.
- False-positive recommendations require officer verification.
- Legitimate new owners with similar details require a separate clearance workflow.
- The phonetic algorithm has limited language coverage.
- The current application is a local prototype and requires further scalability and security testing before production deployment.

## 14. Conclusion

The Landowner Matching System demonstrates how NLP-based matching and human approval can reduce manual verification, identify probable duplicate records and prevent unchecked new entries while maintaining an auditable record of officer decisions.

## Developed By

Venkata Balaji Reddy Busipalli

Batch 5 — AI