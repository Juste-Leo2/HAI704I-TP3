package fr.umontpellier.hai704i.hotel.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataReservationRepository extends JpaRepository<ReservationEntity, String>
{
    boolean existsByOffreIdAndStatut(String offreId, String statut);
}
