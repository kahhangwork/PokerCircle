# PokerCircle Database Summary

## Tables

### `usr`
Stores user accounts.
- Holds login credentials (email, hashed password), a unique display name, and an optional profile picture.
- Primary key: `id`

---

### `grp`
Represents a poker group/circle.
- Has a unique name, an optional description, and tracks who created it (`created_by` → `usr`).
- Primary key: `id`

---

### `grp_member`
Tracks membership in a group.
- Links a user to a group with a join timestamp and an optional `left_at` for when they left.
- A user can be a member of many groups, but cannot have duplicate membership records for the same group — enforced by a unique constraint on `(grp_id, usr_id)`.
- Primary key: `id`

---

### `session`
Unified table for all poker sessions — both personal (solo) and group sessions, for both cash games and tournaments.
- Personal sessions set `usr_id` and leave `grp_id` NULL. Group sessions set `grp_id` and leave `usr_id` NULL. A CHECK constraint enforces that exactly one is always set.
- `session_type` distinguishes `CASH` from `TOURNAMENT`. The personal vs. group distinction is inferred from which FK is non-null.
- Common fields: stakes, location, start/end times, notes.
- Financial fields (`buy_in_cents`, `cash_out_cents`): set directly for personal sessions. NULL for group sessions — per-member financials are tracked in `grp_session_txn` instead.
- Tournament-only fields (`rebuy_count`, `entrants`, `ranking`): nullable, left NULL for cash sessions.
- Primary key: `id`

---

### `grp_session_participant`
Tracks which group members attended a specific session.
- Records when each member joined and left during that session.
- Uses a composite primary key of `(session_id, member_id)`.
- `session_id` references `session`.

---

### `grp_session_txn`
Records all money movements within a group session.
- Supports three transaction types:
  - `BUY_IN` — a player buys chips (no sender)
  - `CASH_OUT` — a player cashes out (no receiver)
  - `TRANSFER` — one player pays another (for rebuys, side deals, etc.)
- All transactions within a session must zero out across all members — enforced by business logic.
- Stores the amount in cents and enforces that you cannot transfer to yourself.
- `session_id` references `session`.
- Primary key: `id` (BIGINT — high transaction volume expected)
