# Aigle d'Or — Understanding the HR Data Flow

## 1. The big picture

Think of the application as a **restaurant**:

- `apresTarif.jsp` = the receptionist who receives the order.
- `UserEJB` = the service contract defining what operations are available.
- `UserEJBBean` = the manager who executes the operation.
- `CreateObject` = the coordinator who directs the work.
- `LogPersonnelNonValide.java` = the specialist who handles an employee departure.

Each component has a specific responsibility.

## 2. The data flow we discovered

```text
JSP FORM
   |
   | HTTP POST
   | classe = paie.log.LogPersonnelNonValide
   | but = apresTarif.jsp
   v
apresTarif.jsp
   |
   | Reads "classe" using request
   | Creates Java object using reflection
   | PageInsert fills object with form values
   v
UserEJB (retrieved from HTTP session)
   |
   | Calls createObject()
   v
UserEJBBean
   |
   | Opens database connection
   | Disables auto-commit
   | Calls overloaded createObject()
   | Commits or rolls back transaction
   v
CreateObject
   |
   | Checks object type
   | Sets user/status information when applicable
   | Delegates to object's createObject()
   v
LogPersonnelNonValide.java
   |
   | Saves departure information
   | Creates a professional snapshot
   | Delegates insertion to parent class
   v
DATABASE
```

## 3. Two important operations

### A. createObject()

Responsible for preparing and creating the departure record.

In `LogPersonnelNonValide.java`:

- `savePersonnelNonValide()` prepares departure information.
- `handleSavePaieAvancement()` creates a snapshot of the employee's professional information.
- The parent `createObject()` handles the record insertion.

### B. validerObject()

Responsible for applying the departure to the main employee record.

In `LogPersonnelNonValide.java`, it:

- Retrieves the employee from `PAIE_INFO_PERSONNEL`.
- Changes the employee's status (`etat`).
- Sets `date_depart`.
- Updates the employee record.

**Important:** Creating a departure record and validating a departure are two different operations.

## 4. Key concepts to remember

| Concept | Meaning |
|---|---|
| `classe` | Java class to instantiate |
| `nomtable` | Database table associated with the object |
| Reflection | Creating an object dynamically from a class name |
| `PageInsert` | Transfers submitted form values into Java object attributes |
| `UserEJB` | Service interface |
| `UserEJBBean` | Service implementation |
| Transaction | Groups database operations into a commit or rollback |

## 5. What we can reuse for our assignment

Our objective is to implement:

1. Changing an employee's position.
2. Recording the old and new positions with their dates.
3. Displaying the employee's position history.

The existing flow gives us a pattern:

**JSP form → `apresTarif.jsp` → `UserEJBBean` → `CreateObject` → Java business class → Database.**

We must still investigate the existing `CHANGEMENT DE FONCTION` implementation before deciding exactly what to reuse.

---

**Knowledge checkpoint:** You understand how a form becomes a Java object, reaches the business layer, and eventually triggers database operations. The exact SQL insertion mechanism inside the parent class remains outside the scope of this investigation.