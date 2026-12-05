package fr.umontpellier.hai704i.agence.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AgenceService
{
    private final HotelClient hotelClient;
    private final HotelRegistry hotelRegistry;
    private final String hotelId;
    private final double marge;

    public AgenceService(HotelClient hotelClient, HotelRegistry hotelRegistry, @Value("${agence.hotel.id:hotel1}") String hotelId, @Value("${agence.marge:1.20}") double marge)
    {
        this.hotelClient = hotelClient;
        this.hotelRegistry = hotelRegistry;
        this.hotelId = hotelId;
        this.marge = marge;
    }

    public ResultatRecherche rechercher(String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes)
    {
        return hotelClient.chercherOffres(ville, dateDebut, dateFin, nbPersonnes);
    }

    public ResultatMultiHotels rechercherTous(String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes)
    {
        List<HotelConfig> hotels = hotelRegistry.getHotels();
        List<OffreAgence> toutesOffres = new ArrayList<>();
        List<IncidentFournisseur> incidents = new ArrayList<>();
        String refusMetier = null;

        for (int i = 0; i < hotels.size(); i++)
        {
            HotelConfig h = hotels.get(i);
            ResultatRecherche res = hotelClient.chercherOffres(h.id(), h.url(), ville, dateDebut, dateFin, nbPersonnes);

            if (res.incident() != null)
            {
                incidents.add(res.incident());
                continue;
            }

            if (res.refusMetier() != null)
            {
                refusMetier = res.refusMetier();
                continue;
            }

            for (int j = 0; j < res.offres().size(); j++)
            {
                OffreAgence o = res.offres().get(j);
                toutesOffres.add(new OffreAgence(
                    h.id() + ":" + o.id(),
                    o.nomHotel(),
                    o.ville(),
                    o.dateDebut(),
                    o.dateFin(),
                    o.nbPersonnes(),
                    o.prix() * marge,
                    o.photoUrl()
                ));
            }
        }

        return new ResultatMultiHotels(toutesOffres, incidents, refusMetier, hotels.size());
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

        String hotelUrl = trouverUrlHotel(cibleHotelId);
        if (hotelUrl == null)
        {
            return new ResultatReservationAgence(null, false, 404, "Hotel inconnu : " + cibleHotelId);
        }

        ResultatReservationAgence res = hotelClient.reserver(hotelUrl, offreIdHotel, nomClient, prenomClient, emailClient, idempotencyKey);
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

    public ResultatReservationAgence trouverReservation(String idComposite)
    {
        String cibleHotelId = hotelId;
        String reservationIdHotel = idComposite;

        int sep = idComposite.indexOf(':');
        if (sep > 0)
        {
            cibleHotelId = idComposite.substring(0, sep);
            reservationIdHotel = idComposite.substring(sep + 1);
        }

        String hotelUrl = trouverUrlHotel(cibleHotelId);
        if (hotelUrl == null)
        {
            return new ResultatReservationAgence(null, false, 404, "Hotel inconnu : " + cibleHotelId);
        }

        ResultatReservationAgence res = hotelClient.trouverReservation(hotelUrl, reservationIdHotel);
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
        return new ResultatReservationAgence(avecMarge, false, res.statutHttp(), null);
    }

    private String trouverUrlHotel(String cibleHotelId)
    {
        List<HotelConfig> hotels = hotelRegistry.getHotels();
        for (int i = 0; i < hotels.size(); i++)
        {
            if (hotels.get(i).id().equals(cibleHotelId))
            {
                return hotels.get(i).url();
            }
        }
        return null;
    }
}
