package fr.umontpellier.hai704i.agence.domain;

import java.time.LocalDate;
import org.springframework.stereotype.Service;

@Service
public class AgenceService
{
    private final HotelClient hotelClient;

    public AgenceService(HotelClient hotelClient)
    {
        this.hotelClient = hotelClient;
    }

    public ResultatRecherche rechercher(
        String ville,
        LocalDate dateDebut,
        LocalDate dateFin,
        Integer nbPersonnes
    )
    {
        return hotelClient.chercherOffres(ville, dateDebut, dateFin, nbPersonnes);
    }
}
