package fr.umontpellier.hai704i.hotel.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "idempotency_keys")
public class IdempotencyKeyEntity
{
    @Id
    private String cle;
    private String reservationId;

    protected IdempotencyKeyEntity()
    {
    }

    public IdempotencyKeyEntity(String cle, String reservationId)
    {
        this.cle = cle;
        this.reservationId = reservationId;
    }

    public String getCle()
    {
        return cle;
    }

    public String getReservationId()
    {
        return reservationId;
    }
}
