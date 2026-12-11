/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.servlet.http.HttpSession
 */
package affichage;

import bean.ClassMAPTable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import javax.servlet.http.HttpSession;

public class DonneesExport {
    public static final String PARAMETRE = "cleExport";
    private static final String ATTRIBUT_SESSION = "apj.donneesExport";
    private static final int NOMBRE_MAX_PAGES = 5;
    private final ClassMAPTable[] liste;
    private final boolean complet;

    private DonneesExport(ClassMAPTable[] liste, boolean complet) {
        this.liste = liste;
        this.complet = complet;
    }

    public ClassMAPTable[] getListe() {
        return this.liste;
    }

    public boolean isComplet() {
        return this.complet;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static String stocker(HttpSession session, ClassMAPTable[] liste, boolean complet) {
        if (session == null || liste == null) {
            return null;
        }
        String cle = UUID.randomUUID().toString();
        HttpSession httpSession = session;
        synchronized (httpSession) {
            DonneesExport.getCache(session).put(cle, new DonneesExport(liste, complet));
        }
        return cle;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static DonneesExport recuperer(HttpSession session, String cle) {
        if (session == null || cle == null || cle.trim().isEmpty()) {
            return null;
        }
        HttpSession httpSession = session;
        synchronized (httpSession) {
            Object cache = session.getAttribute(ATTRIBUT_SESSION);
            if (cache instanceof Map) {
                return (DonneesExport)((Map)cache).get(cle);
            }
        }
        return null;
    }

    private static Map<String, DonneesExport> getCache(HttpSession session) {
        Object cache = session.getAttribute(ATTRIBUT_SESSION);
        if (cache instanceof Map) {
            return (Map)cache;
        }
        LinkedHashMap<String, DonneesExport> nouveau = new LinkedHashMap<String, DonneesExport>(){

            @Override
            protected boolean removeEldestEntry(Map.Entry<String, DonneesExport> eldest) {
                return this.size() > 5;
            }
        };
        session.setAttribute(ATTRIBUT_SESSION, (Object)nouveau);
        return nouveau;
    }
}

