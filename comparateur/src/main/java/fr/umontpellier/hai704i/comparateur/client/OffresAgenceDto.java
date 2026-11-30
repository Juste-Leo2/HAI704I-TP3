package fr.umontpellier.hai704i.comparateur.client;

import java.time.LocalDate;
import java.util.List;

public record OffresAgenceDto(List<OffreDto> offres, List<IncidentDto> incidents)
{
    public record OffreDto(String id, String nomAgence, String nomHotel, String ville, LocalDate dateDebut, LocalDate dateFin, int nbPersonnes, double prix){}

    public record IncidentDto(String fournisseur, String cause){}
}
