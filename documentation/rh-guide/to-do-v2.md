# **Aigle d'Or — HR To-Do**



Updated plan

**\~2h30**



### **1. Inspect the database (15 min)**

- Identify `paie_info_personnel`.
- Identify `type_depart`, `dec_decision`, `dec_decision_type`.
- Identify existing history tables.
- Inspect history table structures and relationships.

### **2. Trace debauche (30 min)**

- Read `personnelnonvalide-saisie.jsp`.
- Follow `apresSpecifique.jsp` (`acte`).
- Trace Java classes and methods.
- Identify actual SQL INSERT/UPDATE.
- Identify transaction and history behavior.

### **3. Design the addition (20 min)**

- Study `DecDecision` / `DecDecisionType`.
- Decide whether to reuse existing history tables.
- Design `career_event` and `career_event_type` if needed.
- Define employee, event, date, old/new post and user fields.

### **4. Implement career events (35 min)**

- Create necessary Java classes.
- Configure APJ mappings.
- Implement `construirePK`.
- Implement `controler`.
- Implement insertion and transaction.

### **5. Build the interface (25 min)**

- Create event insertion page.
- Create career history page.
- Connect through `apresSpecifique.jsp`.
- Reuse existing APJ page mechanisms.

### **6. Test (15 min)**

- Embauche.
- Débauche.
- Renvoi.
- Changement de poste.
- Verify database history and employee status.

### **7. Exam drill (20 min)**

- Create a new Git branch.
- Choose one small feature.
- Implement without AI.
- Test and explain your code.

**Our working rule:**

1. You inspect.
2. You explain what you understand.
3. I quiz and correct you.
4. You implement.
5. I review your code.

**VERIFIED:** Existing employee data and decision models are available.

**ASSUMED:** The existing debauche flow can serve as our implementation template. We'll verify it using the ZIP.