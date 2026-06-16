PokerCircle

Database schema: ERD (entity relationship diagram)

# Domain Model
User: basic, premium
Group: list of users
Role: admin, member

Multiplicity:
User/Group: n:n
Role/User: 1:n

Dynamic: 
admin: invite
user: join
model as business logic

Inheritance:
User

# DECISIONS
## Session Table Design
### Query
How to structure session table, how to split it into personal / group session, and how to discern between cash/tournament sessions?
### Answer
The decision is to combine personal/group session into 1x session table, using the usr_id/grp_id as a "discriminator". The session table will have both usr_id and grp_id, and one or the other will be null depending on the "discriminator". From the session table, we will split it into two different types of session (cash/tournament). Cash/tournament session will inherit the data from the session table accordingly. 
### Changes
Unified session table - Combined the old personal_session and grp_session tables into a single session table. Personal vs. group sessions are distinguished by which FK is set — usr_id is non-null for personal sessions, grp_id is non-null for group sessions. The other is always NULL. A CHECK constraint enforces that exactly one is set at all times.

session_type discriminates CASH vs TOURNAMENT, not personal vs group. The personal/group distinction is already self-evident from the nullable FKs, so encoding it in session_type would be redundant.

Wide table approach for cash/tournament split: Tournament-specific columns (rebuy_count, entrants, ranking) live in the session table as nullable columns, rather than splitting into separate cash_session and tournament_session tables. This keeps queries and DAO code simple at the cost of a few nullable columns.

buy_in_cents and cash_out_cents are nullable: For personal sessions, these are set directly by the user. For group sessions, they are NULL — per-member financials are tracked in grp_session_txn and computed by business logic.

grp_session_txn is retained: Records BUY_IN, CASH_OUT, and TRANSFER transactions within a group session. Business logic reads these transactions to compute each member's net position and determine who owes whom. The transactions must zero out across all members of a session.

Java Domain Model
Session hierarchy: Session (abstract base) → CashSession and TournamentSession. The base class holds all common session fields plus usr_id and grp_id. Subclasses add their type-specific financial fields.

### Why the DB and Java models look different (single table vs. inheritance hierarchy)
The DB uses a single flat `session` table with all columns for both cash and tournament sessions. Some columns (e.g. `rebuy_count`, `entrants`, `ranking`) will always be NULL for cash sessions, and vice versa. This is called a single-table design — it is simple and avoids joins.

The Java model, however, splits sessions into `CashSession` and `TournamentSession` subclasses. This keeps the objects clean: a `CashSession` only has cash-relevant fields, and a `TournamentSession` only has tournament-relevant fields. Putting all fields on the base `Session` class would mean every object carries dead fields that don't apply to it.

The `SessionDao` acts as the bridge: when reading from the DB, it checks `session_type` and constructs either a `CashSession` or `TournamentSession`, populating only the relevant fields. This is intentional — the inconsistency between the flat DB and the typed Java hierarchy is by design.

Naming Conventions
PK naming: All tables use id as the primary key column name. Foreign key columns in referencing tables use <table>_id (e.g., usr_id, grp_id, session_id).

grp_session_txn.id is BIGINT to accommodate high transaction volume.

