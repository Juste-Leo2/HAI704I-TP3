package fr.umontpellier.hai704i.hotel.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataIdempotencyRepository extends JpaRepository<IdempotencyKeyEntity, String>
{
}
