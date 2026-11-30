package fr.umontpellier.hai704i.agence.domain;

import java.util.List;

public record ResultatMultiHotels(List<OffreAgence> offres, List<IncidentFournisseur> incidents, String refusMetier, int nbHotelsInterroges){}
