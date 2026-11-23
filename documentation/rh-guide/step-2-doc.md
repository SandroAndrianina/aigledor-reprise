# Step 2: Trace Debauche

## VERIFIED
- paie_info_personnel contains date_depart.
- Existing HR flow has a suspected dedicated form and handler.
- Database contains several potential history tables.

## ASSUMED
- LogPersonnelNonValide handles debauche.
- EmployeService coordinates the operation.
- Mouvement_contrat represents contract movements.
- Debauche updates date_depart.

## TO CHECK
- Actual JSP form fields.
- Handler dispatch condition (acte).
- Java method called.
- SQL INSERT / UPDATE operations.
- Tables receiving data.
- Transaction and history behavior.

## NEXT
Inspect personnelnonvalide-saisie.jsp.