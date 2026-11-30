package fr.umontpellier.hai704i.agence.web;

import java.time.LocalDate;
import java.util.List;

public record OffresAgenceResponseDto(List<OffreAgenceDto> offres, List<IncidentDto> incidents)
{
    public record OffreAgenceDto(String id, String nomAgence, String nomHotel, String ville, LocalDate dateDebut, LocalDate dateFin, int nbPersonnes, double prix){}

    public record IncidentDto(String fournisseur, String cause){}
}
