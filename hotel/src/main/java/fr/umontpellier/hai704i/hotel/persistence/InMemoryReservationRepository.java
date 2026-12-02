package fr.umontpellier.hai704i.hotel.persistence;

import fr.umontpellier.hai704i.hotel.domain.Reservation;
import fr.umontpellier.hai704i.hotel.domain.ReservationRepository;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "hotel.persistence", havingValue = "memory")
public class InMemoryReservationRepository implements ReservationRepository
{
    private final Map<String, Reservation> reservations = new ConcurrentHashMap<>();
    private final Map<String, String> idempotencyIndex = new ConcurrentHashMap<>();
    private final AtomicInteger sequence = new AtomicInteger(101);

    @Override
    public Reservation save(Reservation reservation)
    {
        reservations.put(reservation.getId(), reservation);
        return reservation;
    }

    @Override
    public Reservation findById(String id)
    {
        return reservations.get(id);
    }

    @Override
    public boolean existsConfirmedByOffreId(String offreId)
    {
        for (Reservation r : reservations.values())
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
        String reservationId = idempotencyIndex.get(cle);
        if (reservationId == null)
        {
            return null;
        }
        return reservations.get(reservationId);
    }

    @Override
    public void saveIdempotencyKey(String cle, String reservationId)
    {
        idempotencyIndex.put(cle, reservationId);
    }

    @Override
    public String nextId()
    {
        return "res-" + sequence.getAndIncrement();
    }
}
