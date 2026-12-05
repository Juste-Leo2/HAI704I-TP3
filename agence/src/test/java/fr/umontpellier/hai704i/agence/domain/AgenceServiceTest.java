package fr.umontpellier.hai704i.agence.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class AgenceServiceTest
{
    @Test
    void rechercherTousAppliqueMargeEtConserveResultatPartiel()
    {
        HotelRegistry registry = () -> List.of(
            new HotelConfig("hotel1", "http://hotel1"),
            new HotelConfig("hotel2", "http://hotel2")
        );

        HotelClient client = new FakeHotelClient();
        AgenceService service = new AgenceService(client, registry, "hotel1", 1.20);

        ResultatMultiHotels res = service.rechercherTous("Montpellier", null, null, 2);

        assertEquals(1, res.offres().size());
        assertEquals("hotel1:1", res.offres().get(0).id());
        assertEquals(120.0, res.offres().get(0).prix(), 0.01);
        assertEquals(1, res.incidents().size());
        assertEquals("hotel2", res.incidents().get(0).fournisseur());
    }

    @Test
    void reserverRouteVersLeBonHotelEtAppliqueLaMarge()
    {
        HotelRegistry registry = () -> List.of(
            new HotelConfig("hotel1", "http://hotel1"),
            new HotelConfig("hotel2", "http://hotel2")
        );

        FakeHotelClient client = new FakeHotelClient();
        AgenceService service = new AgenceService(client, registry, "hotel1", 1.20);

        ResultatReservationAgence res = service.reserver("hotel2:1", "Dupont", "Jean", "jean@exemple.fr", "cle-1");

        assertNotNull(res.reservation());
        assertEquals("http://hotel2", client.derniereUrlAppelee);
        assertEquals("hotel2:res-101", res.reservation().id());
        assertEquals(120.0, res.reservation().prixTotal(), 0.01);

        ResultatReservationAgence inconnu = service.reserver("hotel99:1", "Dupont", "Jean", "jean@exemple.fr", "cle-2");
        assertNull(inconnu.reservation());
        assertEquals(404, inconnu.statutHttp());
    }

    private static class FakeHotelClient implements HotelClient
    {
        String derniereUrlAppelee;

        @Override
        public ResultatRecherche chercherOffres(String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes)
        {
            return new ResultatRecherche(List.of(), null, null);
        }

        @Override
        public ResultatRecherche chercherOffres(String hotelId, String hotelUrl, String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes)
        {
            if ("hotel2".equals(hotelId))
            {
                return new ResultatRecherche(List.of(), new IncidentFournisseur("hotel2", "INJOIGNABLE", "Hotel injoignable"), null);
            }
            OffreAgence offre = new OffreAgence("1", "Hotel du Parc", "Montpellier", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5), 2, 100.0, "/api/v1/offres/1/photo");
            return new ResultatRecherche(List.of(offre), null, null);
        }

        @Override
        public ResultatReservationAgence reserver(String hotelUrl, String offreId, String nomClient, String prenomClient, String emailClient, String idempotencyKey)
        {
            this.derniereUrlAppelee = hotelUrl;
            ReservationAgence r = new ReservationAgence("res-101", offreId, nomClient, prenomClient, emailClient, 100.0, "CONFIRMEE");
            return new ResultatReservationAgence(r, false, 201, null);
        }

        @Override
        public ResultatReservationAgence trouverReservation(String hotelUrl, String reservationId)
        {
            this.derniereUrlAppelee = hotelUrl;
            return new ResultatReservationAgence(null, false, 404, "Introuvable");
        }
    }
}
