package fr.umontpellier.hai704i.agence;

import fr.umontpellier.hai704i.agence.domain.AgenceService;
import fr.umontpellier.hai704i.agence.domain.OffreAgence;
import fr.umontpellier.hai704i.agence.domain.ResultatRecherche;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "agence.verification-a4", havingValue = "true")
public class VerificationA4Runner implements CommandLineRunner
{
    private final AgenceService agenceService;

    public VerificationA4Runner(AgenceService agenceService)
    {
        this.agenceService = agenceService;
    }

    @Override
    public void run(String... args)
    {
        System.out.println("- Verification A4 : recherche valide");
        ResultatRecherche resValide = agenceService.rechercher("Montpellier", null, null, 2);
        afficherResultat(resValide);

        System.out.println("- Verification A4 : recherche invalide (nbPersonnes=0)");
        ResultatRecherche resInvalide = agenceService.rechercher(null, null, null, 0);
        afficherResultat(resInvalide);
    }

    private void afficherResultat(ResultatRecherche res)
    {
        if (res.incident() != null)
        {
            System.out.println("INCIDENT [" + res.incident().type() + "] : " + res.incident().cause());
            return;
        }

        if (res.refusMetier() != null)
        {
            System.out.println("REFUS METIER : " + res.refusMetier());
            return;
        }

        System.out.println("Offres recues : " + res.offres().size());
        for (int i = 0; i < res.offres().size(); i++)
        {
            OffreAgence o = res.offres().get(i);
            System.out.println(" - " + o.id() + " | " + o.nomHotel() + " (" + o.ville() + ") : " + o.prix() + " EUR");
        }
    }
}
