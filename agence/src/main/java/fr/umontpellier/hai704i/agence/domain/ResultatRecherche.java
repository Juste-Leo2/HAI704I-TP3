package fr.umontpellier.hai704i.agence.domain;

import java.util.List;

public record ResultatRecherche(
    List<OffreAgence> offres,
    IncidentFournisseur incident,
    String refusMetier
){}
