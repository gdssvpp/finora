# TASK-039 — Import expenses from an archived household

Origin: spec.md §8.5; data-model.md §9 | Epic: EP-10 | Status: Ready
Dependencies: TASK-016, TASK-025

## Context and objective

During the source household's recovery window, a user who can view the source and create expenses in an active destination may copy or move expenses. This is not file import. Categories and cards are mapped. Card ownership is not transferred.

## Functional requirements

- FR-1. Import is rejected when the source is not archived, when its recovery window has ended, or when the destination is not an active household the user may create expenses in.
- FR-2. The user chooses copy or move.
- FR-3. Description, amount, and purchase date are preserved. Installment structure is preserved. Payment history is preserved to the extent OQ-033 allows without rewriting history.
- FR-4. Unmatched categories become `Sem Categoria` as OQ-015 defines it. A matching global default or destination category is used when the name matches.
- FR-5. If the source card is not available in the destination, the imported expense uses `Cartão Inválido` as OQ-039 defines it. The product does not copy card ownership or availability.
- FR-6. Cycle and payment dates change only as the approved import rule: paid dates stay, only future unpaid dates and an open destination cycle may change allows.
- FR-7. The operation is audited on the source and the destination (TASK-040).

## Non-functional requirements

- NFR-1. Copy or move commits as one transaction. A failure leaves both households as they were.
- NFR-2. After the source window ends, import is impossible because TASK-038 has removed access. Hiding a button is not enough.

## Business rules

- BR-1. Paid instants and paid amounts stay as recorded. Only future unpaid due dates, and an open destination invoice cycle, may be recalculated. `Cartão Inválido` does not invent a cycle. Copy leaves the source in place. Move soft-deletes the source while its archive window is open and does not delete source payment history. The destination gets its own expense and copied payments with import provenance. Audit both households.
- BR-2. Imported rows still obey money exactness and the minimum of 0.01.
- BR-3. The destination user must have create-expense capability. The source user must be allowed to view the source.

## Acceptance criteria

- AC-1. Given an archived source inside the recovery window and an active destination, when an authorized user imports, then the destination has an expense with the same description, amount, and purchase date.
- AC-2. Given a category that matches a destination or default category, when it is imported, then the destination expense uses that category. Given no match, when it is imported, then the category is `Sem Categoria`.
- AC-3. Given a source card that is not available in the destination, when it is imported, then the expense references `Cartão Inválido` and the destination user's personal registry did not gain the source card.
- AC-4. Given a source window that has ended, when import is attempted by API, then it is denied and no destination expense is created.
- AC-5. Given a user who cannot view the source or cannot create in the destination, when they import, then nothing is written.
- AC-6. Given the approved import rule: paid dates stay, only future unpaid dates and an open destination cycle may change, when copy or move finishes, then payment dates and source disposition match that answer and not the opposite sentence.
- AC-7. Given a failure mid-import, when it ends, then the destination has no partial imported purchase and the source was not half-updated.

## Edge cases and exceptions

- Importing into the same household is rejected.
- A move does not hard-delete the source household. It soft-deletes the source expense while the archive window is open.

## Out of scope

- CSV, Excel, OFX, or Open Finance import.
- Moving cards or memberships.

## Open questions

None. The date rule is BR-1. The window is 15 × 24 hours from the stored UTC instant (TASK-016).
