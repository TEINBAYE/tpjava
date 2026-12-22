package app;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Règles de gestion + indicateurs (méthodes dédiées). */
public class Rules {

	 static LocalDate date(String s, String champ) throws Exception {
	        try { return LocalDate.parse(s.trim()); }
	        catch (DateTimeParseException e) { throw new Exception(champ + " invalide (format AAAA-MM-JJ)."); }
	    }

	    /** Règle 3 : tarif strictement positif. */
	    static double tarif(String s) throws Exception {
	        try {
	            double t = Double.parseDouble(s.trim().replace(',', '.'));
	            if (t <= 0) throw new Exception("Le tarif doit être strictement positif.");
	            return t;
	        } catch (NumberFormatException e) { throw new Exception("Tarif invalide."); }
	    }

	    /** Règles 1 et 2 : fin après début, pas de chevauchement actif. */
	    static void verifierPeriode(int idMateriel, LocalDate debut, LocalDate fin, int exclureId) throws Exception {
	        if (!fin.isAfter(debut)) throw new Exception("La date de fin prévue doit être postérieure à la date de début.");
	        long n = Db.scalar("SELECT COUNT(*) FROM location WHERE id_materiel=? AND statut='EN_COURS' "
	                + "AND id<>? AND date_debut<? AND date_fin_prevue>?",
	                idMateriel, exclureId, Date.valueOf(fin), Date.valueOf(debut));
	        if (n > 0) throw new Exception("Ce matériel est déjà loué (location active) sur cette période.");
	    }

	    /** Réserver : le tarif du matériel est copié dans la location (règle 4). */
	    static void reserver(int idClient, int idMateriel, LocalDate debut, LocalDate fin) throws Exception {
	        verifierPeriode(idMateriel, debut, fin, 0);
	        Db.exec("INSERT INTO location(id_client,id_materiel,date_debut,date_fin_prevue,tarif_applique,statut) "
	                + "SELECT ?,id,?,?,tarif_jour,'EN_COURS' FROM materiel WHERE id=?",
	                idClient, Date.valueOf(debut), Date.valueOf(fin), idMateriel);
	    }

	    /** Modifier une location en cours (le tarif appliqué reste conservé). */
	    static void modifier(int id, int idClient, int idMateriel, LocalDate debut, LocalDate fin) throws Exception {
	        verifierPeriode(idMateriel, debut, fin, id);
	        int n = Db.exec("UPDATE location SET id_client=?, date_debut=?, date_fin_prevue=? WHERE id=? AND statut='EN_COURS'",
	                idClient, Date.valueOf(debut), Date.valueOf(fin), id);
	        if (n == 0) throw new Exception("Seule une location en cours peut être modifiée.");
	    }

	    /** Enregistrer la restitution. */
	    static void restituer(int id, LocalDate retour) throws Exception {
	        int n = Db.exec("UPDATE location SET date_retour=?, statut='TERMINEE' "
	                + "WHERE id=? AND statut='EN_COURS' AND date_debut<=?",
	                Date.valueOf(retour), id, Date.valueOf(retour));
	        if (n == 0) throw new Exception("Restitution impossible (location déjà terminée ou retour avant le début).");
	    }

	    /** Indicateur 1 : durée prévue (jours) × tarif appliqué. */
	    static double coutPrevu(LocalDate debut, LocalDate fin, double tarif) {
	        return java.time.temporal.ChronoUnit.DAYS.between(debut, fin) * tarif;
	    }

	    /** Indicateur 2 : nombre de locations en retard. */
	    static long nombreRetards() throws SQLException {
	        return Db.scalar("SELECT COUNT(*) FROM location WHERE statut='EN_COURS' AND date_fin_prevue<CURDATE()");
	    }
	    public static void main(String[] a) throws Exception {
	    	LocalDate d=LocalDate.now();
	    	reserver(1,1,d,d.plusDays(3));
	    	System.out.println("Réservation OK");
	    	try {reserver(2,1,d.plusDays(1),d.plusDays(2));}
	    	catch(Exception e) {System.out.println("Réfusée:"+ e.getMessage());}
	    	try { tarif("-5");}
	    	catch(Exception e) {System.out.println("Réfusée:"+ e.getMessage());}
	    	System.out.println("Retard:" +nombreRetards());
	    	}
	}


