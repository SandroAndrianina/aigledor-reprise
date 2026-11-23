## 6 steps, about 3 hours

### 1. Inventory what already exists (15 min)
- Run the query below in DBeaver (SQL editor).
- In your repo, look at these folders (under `socobis-ejb/src/java/`):
  - `paie/employe`
  - `paie/contrat`
  - `paie/recrutement`
  - `personnel`
- The project already has HR packages and pages (`pages/paie/employe`). Most of the module may exist. ✅
- Goal: decide what to **reuse** and what to **add**.

```sql
select table_name from information_schema.tables
where table_schema = 'public'
  and (table_name ilike '%employ%' or table_name ilike '%personnel%'
    or table_name ilike '%contrat%' or table_name ilike '%embauche%'
    or table_name ilike '%debauch%' or table_name ilike '%licenci%'
    or table_name ilike '%renvoi%' or table_name ilike '%recrut%'
    or table_name ilike '%poste%' or table_name ilike '%histo%')
order by table_name;
```
(I added `poste` and `histo` for the promotion and the history.)

### 2. Trace one existing HR feature (30 min)
- Pick the simplest one (for example employee creation).
- Apply the 4 questions: role, in, out, next.
- Follow the chain you know:
  - page
  - `apres*.jsp`
  - `UserEJB`
  - class
  - table
- This feature is your **template**.

### 3. Design the data: personal and professional (20 min)
- **Personal:** name, birth, address, phone...
- **Professional:** post, service, contract, hiring date, status...
- Decide:
  - reuse the existing tables and add columns, or
  - add one linked table.
- Same-name rule:
  - form input = Java field = column.

### 4. Add the four events (40 min)
- **Embauche** (hiring)
- **Changement de poste** (promotion or transfer)
- **Débauche** (leaving)
- **Renvoi** (dismissal)
- Model them as:
  - dates, status and a reason on the worker, or
  - a small "movement" table (worker, type, date, reason).
- Use the lifecycle you saw:
  - a rule in `controler` (for example: you can't dismiss someone not hired),
  - state changes like `valider`.
- The JSP dispatcher already has an `acte == "debaucher"` block. ✅ Check what it does before reusing it.

### 5. History for everything (part of step 4)
- **Technical history (comes free):** the framework already writes a history row on each insert ("Insertion par <user>"). ✅ Updates seem to do the same (`updateToTableWithHistoBatch`). 🔶 not read in detail.
- **Career history (you design it):** a table such as worker, old post, new post, date, reason.
  - One row for each event: hiring, promotion, leaving, dismissal.
- Rule: every event writes its history row **in the same transaction**.

### 6. Screens (40 min)
- Copy an existing `saisie / liste / fiche` trio.
- Change the class and the fields.
- Open it directly with `module.jsp?but=...`.
- Skip the menu. It may come from the database. 🔶 not verified.

### 7. Rehearse the exam (30 min)
- Create a new git branch.
- Set a timer for **20 min**, with **no AI**.
- Do these in order:
  - add one field,
  - add one rule,
  - add one button,
  - test each one.
- Repeat until you finish under time.

With the history and the fourth event, the plan has 7 blocks now. If you're short on time, merge 5 into 4 (the history rows are part of the events).

Send me the result of the step 1 query when you have it.