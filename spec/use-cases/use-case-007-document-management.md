# UC-007: Document Management

> Storing and organizing lease documents and related files.

---

**As a** landlord, **I want to** upload, store, and access lease documents **so that** all important paperwork is centrally located and easy to retrieve.

**Status:** Pending
**Date:** 2024-01-01

---

## Main Flow

- I navigate to a specific lease detail page
- I see the Documents section
- I can upload new documents by selecting a file and assigning a document type (lease, amendment, signed copy, etc.)
- I can view a list of all documents for the lease with upload dates
- I can download documents to view or share
- I can delete documents if needed
- The system stores the file path and metadata

---

## Business Rules

| ID | Rule |
|----|------|
| BR-01 | Documents must be linked to a specific lease |
| BR-02 | Document types include: lease, amendment, signed copy, renewal, other |
| BR-03 | File size is limited to 50MB per document |

---

## Acceptance Criteria

- [ ] User can upload a document and select document type
- [ ] User can view list of documents for a lease with upload dates
- [ ] User can download documents
- [ ] User can delete documents
- [ ] System prevents uploading files larger than 50MB
- [ ] File path is stored securely

---

## Tests

- [ ] `DocumentManagementTest` — covers upload, download, and deletion

---

## UI / Routes

Document management integrated into lease details.

| Route | Access | Notes |
|-------|--------|-------|
| `/leases/{id}/documents` | authenticated | Vaadin @Route — document management view |
