package fr.umontpellier.hai704i.comparateur.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ComparateurServiceTest
{
    @Test
    void comparerTrieParPrixEtConserveIncidents()
    {
        AgenceRegistry registry = () -> List.of(
            new AgenceConfig("Agence-Evasion", "http://ag2"),
            new AgenceConfig("Agence Soleil", "http://ag1")
        );

        ComparateurService service = new ComparateurService(registry, new FakeAgenceClient());
        ResultatComparaison res = service.comparer("Montpellier", null, null, 2);

        assertEquals(2, res.offres().size());
        assertEquals(144.0, res.offres().get(0).prix(), 0.01);
        assertEquals(162.0, res.offres().get(1).prix(), 0.01);
        assertEquals(1, res.incidents().size());
    }

    @Test
    void reserverEtConsulterDeleguentALaBonneAgence()
    {
        AgenceRegistry registry = () -> List.of(
            new AgenceConfig("Agence Soleil", "http://ag1")
        );

        FakeAgenceClient client = new FakeAgenceClient();
        ComparateurService service = new ComparateurService(registry, client);

        OffreComparee offre = new OffreComparee("hotel1:1", "Agence Soleil", "Hotel du Parc", "Montpellier", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5), 2, 144.0);
        ResultatReservationComparateur res = service.reserver(offre, "Dupont", "Jean", "jean@exemple.fr");
        assertTrue(res.accepte());
        assertNotNull(client.derniereCle);

        OffreComparee offreInconnue = new OffreComparee("hotel1:1", "Inconnue", "H", "V", LocalDate.now(), LocalDate.now().plusDays(1), 2, 100.0);
        assertFalse(service.reserver(offreInconnue, "Dupont", "Jean", "jean@exemple.fr").accepte());

        assertTrue(service.trouverReservation("hotel1:res-101").accepte());
        assertFalse(service.trouverReservation("hotel1:res-999").accepte());
    }

    private static class FakeAgenceClient implements AgenceClient
    {
        String derniereCle;

        @Override
        public ResultatComparaison chercherOffres(AgenceConfig agence, String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes)
        {
            if ("Agence-Evasion".equals(agence.nom()))
            {
                OffreComparee chere = new OffreComparee("hotel1:1", "Agence-Evasion", "Hotel du Parc", "Montpellier", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5), 2, 162.0);
                return new ResultatComparaison(List.of(chere), List.of(new IncidentAgence("Agence-Evasion -> hotel3", "Injoignable")));
            }
            OffreComparee moinsChere = new OffreComparee("hotel1:1", "Agence Soleil", "Hotel du Parc", "Montpellier", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5), 2, 144.0);
            return new ResultatComparaison(List.of(moinsChere), List.of());
        }

        @Override
        public ResultatReservationComparateur reserver(AgenceConfig agence, String offreId, String nomClient, String prenomClient, String emailClient, String idempotencyKey)
        {
            this.derniereCle = idempotencyKey;
            ReservationComparateur r = new ReservationComparateur("hotel1:res-101", offreId, nomClient, prenomClient, emailClient, 144.0, "CONFIRMEE");
            return new ResultatReservationComparateur(true, r, null);
        }

        @Override
        public ResultatReservationComparateur trouverReservation(AgenceConfig agence, String reservationId)
        {
            if ("hotel1:res-101".equals(reservationId))
            {
                ReservationComparateur r = new ReservationComparateur(reservationId, "hotel1:1", "Dupont", "Jean", "jean@exemple.fr", 144.0, "CONFIRMEE");
                return new ResultatReservationComparateur(true, r, null);
            }
            return new ResultatReservationComparateur(false, null, "Introuvable");
        }
    }
}
