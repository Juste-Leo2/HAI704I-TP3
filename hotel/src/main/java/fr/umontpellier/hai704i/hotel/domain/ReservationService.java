package fr.umontpellier.hai704i.hotel.domain;

import org.springframework.stereotype.Service;

@Service
public class ReservationService
{
    private final ReservationRepository reservationRepository;
    private final OffreRepository offreRepository;

    public ReservationService(ReservationRepository reservationRepository, OffreRepository offreRepository)
    {
        this.reservationRepository = reservationRepository;
        this.offreRepository = offreRepository;
    }

    public ResultatCreation creer(String offreId, String nomClient, String prenomClient, String emailClient, String cleIdempotence)
    {
        if (cleIdempotence != null && !cleIdempotence.isBlank())
        {
            Reservation existante = reservationRepository.findByIdempotencyKey(cleIdempotence);
            if (existante != null)
            {
                return new ResultatCreation(existante, true);
            }
        }

        Offre offre = offreRepository.findById(offreId);
        if (offre == null)
        {
            throw new OffreIntrouvableException("L'offre " + offreId + " n'existe pas.");
        }

        if (reservationRepository.existsConfirmedByOffreId(offreId))
        {
            throw new ConflitException("L'offre " + offreId + " est deja reservee.");
        }

        String id = reservationRepository.nextId();
        Reservation reservation = new Reservation(id, offreId, nomClient, prenomClient, emailClient, offre.prix());
        Reservation enregistree = reservationRepository.save(reservation);

        if (cleIdempotence != null && !cleIdempotence.isBlank())
        {
            reservationRepository.saveIdempotencyKey(cleIdempotence, enregistree.getId());
        }

        return new ResultatCreation(enregistree, false);
    }

    public Reservation trouverParId(String id)
    {
        Reservation reservation = reservationRepository.findById(id);
        if (reservation == null)
        {
            throw new ReservationIntrouvableException("La reservation " + id + " n'existe pas.");
        }
        return reservation;
    }
}
