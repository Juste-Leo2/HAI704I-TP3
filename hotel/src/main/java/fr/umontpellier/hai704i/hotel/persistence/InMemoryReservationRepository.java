package fr.umontpellier.hai704i.hotel.persistence;

import fr.umontpellier.hai704i.hotel.domain.Reservation;
import fr.umontpellier.hai704i.hotel.domain.ReservationRepository;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryReservationRepository implements ReservationRepository
{
    private final Map<String, Reservation> reservations = new ConcurrentHashMap<>();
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
    public String nextId()
    {
        return "res-" + sequence.getAndIncrement();
    }
}
