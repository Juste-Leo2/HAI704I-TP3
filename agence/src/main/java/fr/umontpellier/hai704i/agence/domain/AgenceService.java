package fr.umontpellier.hai704i.agence.domain;

import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AgenceService
{
    private final HotelClient hotelClient;
    private final String hotelId;
    private final double marge;

    public AgenceService(HotelClient hotelClient, @Value("${agence.hotel.id:hotel1}") String hotelId, @Value("${agence.marge:1.20}") double marge)
    {
        this.hotelClient = hotelClient;
        this.hotelId = hotelId;
        this.marge = marge;
    }

    public ResultatRecherche rechercher(String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes)
    {
        return hotelClient.chercherOffres(ville, dateDebut, dateFin, nbPersonnes);
    }

    public ResultatReservationAgence reserver(String offreIdComposite, String nomClient, String prenomClient, String emailClient, String idempotencyKey)
    {
        String cibleHotelId = hotelId;
        String offreIdHotel = offreIdComposite;

        int sep = offreIdComposite.indexOf(':');
        if (sep > 0)
        {
            cibleHotelId = offreIdComposite.substring(0, sep);
            offreIdHotel = offreIdComposite.substring(sep + 1);
        }

        ResultatReservationAgence res = hotelClient.reserver(offreIdHotel, nomClient, prenomClient, emailClient, idempotencyKey);
        if (res.reservation() == null)
        {
            return res;
        }

        ReservationAgence r = res.reservation();
        ReservationAgence avecMarge = new ReservationAgence(
            cibleHotelId + ":" + r.id(),
            cibleHotelId + ":" + r.offreId(),
            r.nomClient(),
            r.prenomClient(),
            r.emailClient(),
            r.prixTotal() * marge,
            r.statut()
        );
        return new ResultatReservationAgence(avecMarge, res.dejaExistante(), res.statutHttp(), null);
    }
}
