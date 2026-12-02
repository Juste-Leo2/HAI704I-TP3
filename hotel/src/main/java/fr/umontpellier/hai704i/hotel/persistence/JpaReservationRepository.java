package fr.umontpellier.hai704i.hotel.persistence;

import fr.umontpellier.hai704i.hotel.domain.Reservation;
import fr.umontpellier.hai704i.hotel.domain.ReservationRepository;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "hotel.persistence", havingValue = "jpa", matchIfMissing = true)
public class JpaReservationRepository implements ReservationRepository
{
    private final SpringDataReservationRepository reservationJpa;
    private final SpringDataIdempotencyRepository idempotencyJpa;

    public JpaReservationRepository(
        SpringDataReservationRepository reservationJpa,
        SpringDataIdempotencyRepository idempotencyJpa
    )
    {
        this.reservationJpa = reservationJpa;
        this.idempotencyJpa = idempotencyJpa;
    }

    @Override
    public Reservation save(Reservation reservation)
    {
        ReservationEntity saved = reservationJpa.save(ReservationEntity.fromDomain(reservation));
        return saved.toDomain();
    }

    @Override
    public Reservation findById(String id)
    {
        ReservationEntity entity = reservationJpa.findById(id).orElse(null);
        if (entity == null)
        {
            return null;
        }
        return entity.toDomain();
    }

    @Override
    public boolean existsConfirmedByOffreId(String offreId)
    {
        return reservationJpa.existsByOffreIdAndStatut(offreId, "CONFIRMEE");
    }

    @Override
    public Reservation findByIdempotencyKey(String cle)
    {
        IdempotencyKeyEntity key = idempotencyJpa.findById(cle).orElse(null);
        if (key == null)
        {
            return null;
        }
        return findById(key.getReservationId());
    }

    @Override
    public void saveIdempotencyKey(String cle, String reservationId)
    {
        idempotencyJpa.save(new IdempotencyKeyEntity(cle, reservationId));
    }

    @Override
    public synchronized String nextId()
    {
        List<ReservationEntity> toutes = reservationJpa.findAll();
        int max = 100;

        for (int i = 0; i < toutes.size(); i++)
        {
            String id = toutes.get(i).getId();
            if (id != null && id.startsWith("res-"))
            {
                int numero = Integer.parseInt(id.substring(4));
                if (numero > max)
                {
                    max = numero;
                }
            }
        }

        return "res-" + (max + 1);
    }
}
