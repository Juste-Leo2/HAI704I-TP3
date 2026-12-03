package fr.umontpellier.hai704i.comparateur;

import fr.umontpellier.hai704i.comparateur.domain.ComparateurService;
import fr.umontpellier.hai704i.comparateur.domain.IncidentAgence;
import fr.umontpellier.hai704i.comparateur.domain.OffreComparee;
import fr.umontpellier.hai704i.comparateur.domain.ResultatComparaison;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "comparateur.mode", havingValue = "a7")
public class ComparateurRunner implements CommandLineRunner
{
    private final ComparateurService service;

    public ComparateurRunner(ComparateurService service)
    {
        this.service = service;
    }

    @Override
    public void run(String... args)
    {
        System.out.println("- Comparateur A7 : recherche Montpellier (2 personnes)");
        ResultatComparaison res = service.comparer("Montpellier", null, null, 2);

        System.out.println("Offres triees par prix (" + res.offres().size() + ") :");
        for (int i = 0; i < res.offres().size(); i++)
        {
            OffreComparee o = res.offres().get(i);
            System.out.println(" - " + o.prix() + " EUR | " + o.nomAgence() + " | " + o.nomHotel() + " (" + o.ville() + ") | id=" + o.id());
        }

        if (!res.incidents().isEmpty())
        {
            System.out.println("Incidents :");
            for (int i = 0; i < res.incidents().size(); i++)
            {
                IncidentAgence inc = res.incidents().get(i);
                System.out.println(" ! " + inc.agence() + " : " + inc.cause());
            }
        }
    }
}
