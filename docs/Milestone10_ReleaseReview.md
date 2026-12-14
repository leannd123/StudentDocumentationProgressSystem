# Milestone 10 release review

Student Documentation & Progress System | LeAnn Johnson | CSC 223

## Consolidated revision record

Instructor grades and feedback are available only through Module 4. Later changes below are self-directed; no later instructor approval is claimed. The available Milestone 3 grade identifies baseline algorithm/Java implementation as an area for improvement; exact corrective feedback is not available in this record.

| Milestone | Issue / priority | Action and affected components | Commit / verification | Status |
|---|---|---|---|---|
| 1–2 | Initial scope and sequential lookup baseline | Retained project scope and baseline lookup for comparison | Earlier history; final optimization comparison | Retained |
| 3 | Baseline implementation improvement / medium | Retained array collection and compared sequential lookup with indexed retrieval | 486c580; regression suite and optimization CSV | Improvement documented; instructor resolution not confirmed |
| 4 | FIFO state inspection / medium | Added non-destructive queue snapshot for validation | 486c580; integrated tests | Implemented |
| 5–6 | Lookup scaling and derived index consistency / high | Retained hash index; added rebuild from authoritative collection | 486c580, a67db03; optimization and recovery evidence | Implemented |
| 7 | Tree consistency / high | Rebuild ID tree from collection; retain unbalanced-tree limitation | 486c580; recovery tests | Implemented |
| 8 | Stale priority rating / high | Validate and rebuild priority entries using current record ratings | 486c580; integrated demonstration | Verified in demonstration |
| 9 | Cross-structure consistency / high | Coordinate record removal and validate follow-up graph | 486c580; integration and recovery tests | Implemented |
| 10 | Release reproducibility / high | Separate local copy, complete suite and demo | d90d5c5; clean release screenshots | Local verification complete; repository checkout not independently verified |

## Defect log

D-01 — stale priority entry (high, controlled defect). Reproduce by changing the rating directly through the collection while a record is in the priority queue. Expected: queue rating matches record rating. Observed: entry rating 7, record rating 1, STALE_PRIORITY_ENTRY. Cause: bypassing the coordinator. Correction: rebuild derived structures and use coordinator for changes. Verification: IntegratedSystemDemo reports VALID, zero issues and next record 1 after repair. Status: controlled defect repaired; direct access remains a documented risk.

D-02 — derived index/tree missing entry (high, controlled test scenarios). Reproduce by removing an entry from only a derived structure using the test hooks. Expected: all authoritative records represented. Observed condition under test: missing derived entry. Cause: deliberate isolated mutation. Correction: rebuild index and tree from array. Verification: DocumentationSystemValidatorTest and SystemFailureRecoveryTest; complete suite reported 134 passing. Status: recovery tested.

## Quality, security, privacy and reliability review

- Responsibilities: coordinator, validator, collection, review services and graph separate major operations. Package-private fault hooks support tests; direct access to inner structures remains a limitation. Full style and dead-code audit not independently completed.
- Input and state: validation reports identify issue codes, components and record IDs; coordinator and recovery tests exercise consistency. Queue snapshots allow inspection without removal. Direct mutation is not fully prevented.
- Privacy: demonstration and test data are intended for coursework. Do not enter real children's names, records or media into a public repository. No production authentication, authorization, encryption or persistence is claimed. A complete repository secret scan and dependency audit have not been verified.
- Reliability: 116 prior and 18 new tests passed in BlueJ. Controlled stale priority defect was detected and repaired. Separate local copy passed tests and demonstration. No production restart persistence is provided; restart with sample data.
- Remaining limitations: legacy menu bypasses coordinator (use IntegratedSystemDemo); unbalanced tree (future balanced tree); FIFO order and graph links cannot be reconstructed automatically (repair through service); one-way review status; benchmark variability and untested worst-case long chains. See report sections 9–12.

## Release decision

Version marker: v1.0-rc1. Candidate suitable for coursework demonstration with limitations above. No failed tests reported in the local verification. Full integration of the legacy interactive menu and independent repository checkout remain unverified. Commit evidence: https://github.com/leannd123/StudentDocumentationProgressSystem/commits/main
