package fr.umontpellier.hai704i.hotel.domain;

public interface ReservationRepository
{
    Reservation save(Reservation reservation);

    Reservation findById(String id);

    boolean existsConfirmedByOffreId(String offreId);

    Reservation findByIdempotencyKey(String cle);

    void saveIdempotencyKey(String cle, String reservationId);

    String nextId();
}
