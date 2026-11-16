package fr.umontpellier.hai704i.hotel.web;

import fr.umontpellier.hai704i.hotel.domain.Offre;
import java.time.LocalDate;

public record OffreDto(
    String id,
    String nomHotel,
    String ville,
    LocalDate dateDebut,
    LocalDate dateFin,
    int nbPersonnes,
    double prix,
    String photoUrl
)
{
    public static OffreDto from(Offre offre)
    {
        return new OffreDto(
            offre.id(),
            offre.nomHotel(),
            offre.ville(),
            offre.dateDebut(),
            offre.dateFin(),
            offre.nbPersonnes(),
            offre.prix(),
            "/api/v1/offres/" + offre.id() + "/photo"
        );
    }
}
