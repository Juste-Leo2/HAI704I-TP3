// Architecture inspiree des TP1 et TP2 (exemple employe-demo de Bachar Rima)
// Respect de la separation stricte : la console ignore totalement HTTP, les URLs et les codes de statut

package fr.umontpellier.hai704i.comparateur.cli;

import fr.umontpellier.hai704i.comparateur.domain.ComparateurService;
import fr.umontpellier.hai704i.comparateur.domain.IncidentAgence;
import fr.umontpellier.hai704i.comparateur.domain.OffreComparee;
import fr.umontpellier.hai704i.comparateur.domain.ReservationComparateur;
import fr.umontpellier.hai704i.comparateur.domain.ResultatComparaison;
import fr.umontpellier.hai704i.comparateur.domain.ResultatReservationComparateur;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "comparateur.mode", havingValue = "cli", matchIfMissing = true)
public class ConsoleComparateur implements CommandLineRunner
{
    private final ComparateurService service;
    private final Scanner entree = new Scanner(System.in);
    private List<OffreComparee> offresEnMemoire;

    public ConsoleComparateur(ComparateurService service)
    {
        this.service = service;
    }

    @Override
    public void run(String... args)
    {
        boucle();
    }

    private void boucle()
    {
        while (true)
        {
            System.out.println();
            System.out.println("1: chercher\n2: reserver\n3: consulter une reservation\n4: quitter");
            System.out.print("> ");

            String choix = entree.hasNextLine() ? entree.nextLine().trim() : "4";

            try
            {
                switch (choix)
                {
                    case "1":
                        rechercher();
                        break;
                    case "2":
                        reserver();
                        break;
                    case "3":
                        consulter();
                        break;
                    case "4":
                        System.out.println("au revoir");
                        return;
                    default:
                        System.out.println("choix inconnu");
                        break;
                }
            }
            catch (RuntimeException e)
            {
                System.out.println("operation impossible : " + e.getMessage());
            }
        }
    }

    private void rechercher()
    {
        String ville = demander("ville", "Montpellier");
        LocalDate dateDebut = dateOptionnelle(demander("date d'arrivee (AAAA-MM-JJ, vide = aucune)", ""));
        LocalDate dateFin = dateOptionnelle(demander("date de depart (AAAA-MM-JJ, vide = aucune)", ""));
        int nbPersonnes = entier(demander("nombre de personnes", "2"), 2);

        ResultatComparaison res = service.comparer(ville, dateDebut, dateFin, nbPersonnes);
        offresEnMemoire = res.offres();

        for (int i = 0; i < res.incidents().size(); i++)
        {
            IncidentAgence inc = res.incidents().get(i);
            System.out.println("! " + inc.agence() + " : " + inc.cause());
        }

        afficherOffres();
    }

    private void afficherOffres()
    {
        if (offresEnMemoire == null || offresEnMemoire.isEmpty())
        {
            System.out.println("aucune offre");
            return;
        }

        System.out.printf("%-4s %-12s %-18s %-18s %-14s %-6s %10s%n", "N°", "REF", "AGENCE", "HOTEL", "VILLE", "PERS.", "PRIX");

        for (int i = 0; i < offresEnMemoire.size(); i++)
        {
            OffreComparee o = offresEnMemoire.get(i);
            System.out.printf("%-4d %-12s %-18s %-18s %-14s %-6d %8.2f EUR%n", (i + 1), o.id(), o.nomAgence(), o.nomHotel(), o.ville(), o.nbPersonnes(), o.prix());
        }
    }

    private void reserver()
    {
        if (offresEnMemoire == null || offresEnMemoire.isEmpty())
        {
            System.out.println("aucune offre disponible : lancez d'abord une recherche");
            return;
        }

        int numOffre = entier(demander("numero de l'offre (1 a " + offresEnMemoire.size() + ")", "1"), -1);
        if (numOffre < 1 || numOffre > offresEnMemoire.size())
        {
            System.out.println("! numero d'offre invalide");
            return;
        }

        OffreComparee offreChoisie = offresEnMemoire.get(numOffre - 1);
        String nom = demander("nom du client", "Dupont");
        String prenom = demander("prenom du client", "Jean");
        String email = demander("email du client", "jean.dupont@exemple.fr");

        ResultatReservationComparateur res = service.reserver(offreChoisie, nom, prenom, email);
        if (res.accepte())
        {
            ReservationComparateur r = res.reservation();
            System.out.println("reservation " + r.id() + " confirmee (" + r.prixTotal() + " EUR, statut=" + r.statut() + ")");
        }
        else
        {
            System.out.println("! " + res.messageErreur());
        }
    }

    private void consulter()
    {
        String ref = demander("reference de la reservation", "hotel1:res-101");
        ResultatReservationComparateur res = service.trouverReservation(ref);

        if (res.accepte())
        {
            ReservationComparateur r = res.reservation();
            System.out.println("- " + r.id() + " | offre=" + r.offreId() + " | " + r.nomClient() + " " + r.prenomClient() + " | " + r.prixTotal() + " EUR | " + r.statut());
        }
        else
        {
            System.out.println("! " + res.messageErreur());
        }
    }

    private String demander(String libelle, String defaut)
    {
        if (defaut.isEmpty())
        {
            System.out.print(libelle + " : ");
        }
        else
        {
            System.out.print(libelle + " [" + defaut + "] : ");
        }
        String s = entree.hasNextLine() ? entree.nextLine().trim() : "";
        return s.isEmpty() ? defaut : s;
    }

    private static int entier(String s, int valeurParDefaut)
    {
        try
        {
            return Integer.parseInt(s.trim());
        }
        catch (NumberFormatException e)
        {
            return valeurParDefaut;
        }
    }

    private static LocalDate dateOptionnelle(String s)
    {
        if (s == null || s.isBlank())
        {
            return null;
        }
        try
        {
            return LocalDate.parse(s.trim());
        }
        catch (DateTimeParseException e)
        {
            System.out.println("! format de date ignore (attendu AAAA-MM-JJ)");
            return null;
        }
    }
}
