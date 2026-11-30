package fr.umontpellier.hai704i.comparateur.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ComparateurService
{
    private final AgenceRegistry agenceRegistry;
    private final AgenceClient agenceClient;

    public ComparateurService(AgenceRegistry agenceRegistry, AgenceClient agenceClient)
    {
        this.agenceRegistry = agenceRegistry;
        this.agenceClient = agenceClient;
    }

    public ResultatComparaison comparer(String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes)
    {
        List<AgenceConfig> agences = agenceRegistry.getAgences();
        List<OffreComparee> offres = new ArrayList<>();
        List<IncidentAgence> incidents = new ArrayList<>();

        for (int i = 0; i < agences.size(); i++)
        {
            ResultatComparaison res = agenceClient.chercherOffres(agences.get(i), ville, dateDebut, dateFin, nbPersonnes);
            offres.addAll(res.offres());
            incidents.addAll(res.incidents());
        }

        offres.sort(Comparator.comparingDouble(OffreComparee::prix));
        return new ResultatComparaison(offres, incidents);
    }
}
