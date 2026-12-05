package fr.umontpellier.hai704i.hotel.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ReservationServiceTest
{
    @Test
    void offreServiceValideLesCriteresDeRecherche()
    {
        OffreService offreService = new OffreService(new FakeOffreRepository());

        List<Offre> resultats = offreService.chercher("Montpellier", null, null, 2);
        assertEquals(1, resultats.size());

        assertThrows(ValidationMetierException.class, () -> offreService.chercher(null, null, null, 0));
        assertThrows(ValidationMetierException.class, () -> offreService.chercher(null, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 1), null));
    }

    @Test
    void creerRejouerModifierEtAnnulerSansBaseNiReseau()
    {
        FakeOffreRepository offreRepo = new FakeOffreRepository();
        FakeReservationRepository resRepo = new FakeReservationRepository();
        ReservationService service = new ReservationService(resRepo, offreRepo);

        // Creation initiale
        ResultatCreation c1 = service.creer("1", "Dupont", "Jean", "jean@exemple.fr", "cle-1");
        assertFalse(c1.dejaExistante());
        assertEquals("res-101", c1.reservation().getId());
        assertEquals(120.0, c1.reservation().getPrixTotal());

        // Rejeu avec la meme cle d'idempotence -> meme reservation sans doublon
        ResultatCreation c2 = service.creer("1", "Dupont", "Jean", "jean@exemple.fr", "cle-1");
        assertTrue(c2.dejaExistante());
        assertEquals("res-101", c2.reservation().getId());

        // Conflit sur offre deja reservee avec une autre cle
        assertThrows(ConflitException.class, () -> service.creer("1", "Martin", "Paul", "paul@exemple.fr", "cle-2"));

        // Offre inexistante
        assertThrows(OffreIntrouvableException.class, () -> service.creer("999", "Dupont", "Jean", "jean@exemple.fr", "cle-3"));

        // Modification avec ETag valide puis ETag perime
        Reservation modifiee = service.modifier("res-101", "Dupont", "Marc", "marc@exemple.fr", "\"1\"");
        assertEquals(2, modifiee.getVersion());
        assertEquals("Marc", modifiee.getPrenomClient());
        assertThrows(PreconditionEchoueeException.class, () -> service.modifier("res-101", "Dupont", "Luc", "luc@exemple.fr", "\"1\""));

        // Annulation idempotente
        service.annuler("res-101");
        service.annuler("res-101");
        assertEquals("ANNULEE", service.trouverParId("res-101").getStatut());

        // Modification interdite apres annulation
        assertThrows(ConflitException.class, () -> service.modifier("res-101", "Dupont", "Luc", "luc@exemple.fr", "\"3\""));
    }

    private static class FakeOffreRepository implements OffreRepository
    {
        private final List<Offre> offres = List.of(
            new Offre("1", "Hotel du Parc", "Montpellier", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5), 2, 120.0, "chambre1.png")
        );

        @Override
        public List<Offre> findAll(String ville, LocalDate dateDebut, LocalDate dateFin, Integer nbPersonnes)
        {
            List<Offre> res = new ArrayList<>();
            for (Offre o : offres)
            {
                if (ville != null && !o.ville().equalsIgnoreCase(ville))
                {
                    continue;
                }
                res.add(o);
            }
            return res;
        }

        @Override
        public Offre findById(String id)
        {
            for (Offre o : offres)
            {
                if (o.id().equals(id))
                {
                    return o;
                }
            }
            return null;
        }
    }

    private static class FakeReservationRepository implements ReservationRepository
    {
        private final Map<String, Reservation> store = new HashMap<>();
        private final Map<String, String> idempotency = new HashMap<>();
        private int seq = 101;

        @Override
        public Reservation save(Reservation reservation)
        {
            store.put(reservation.getId(), reservation);
            return reservation;
        }

        @Override
        public Reservation findById(String id)
        {
            return store.get(id);
        }

        @Override
        public boolean existsConfirmedByOffreId(String offreId)
        {
            for (Reservation r : store.values())
            {
                if (r.getOffreId().equals(offreId) && "CONFIRMEE".equals(r.getStatut()))
                {
                    return true;
                }
            }
            return false;
        }

        @Override
        public Reservation findByIdempotencyKey(String cle)
        {
            String id = idempotency.get(cle);
            return id == null ? null : store.get(id);
        }

        @Override
        public void saveIdempotencyKey(String cle, String reservationId)
        {
            idempotency.put(cle, reservationId);
        }

        @Override
        public String nextId()
        {
            return "res-" + seq++;
        }
    }
}
