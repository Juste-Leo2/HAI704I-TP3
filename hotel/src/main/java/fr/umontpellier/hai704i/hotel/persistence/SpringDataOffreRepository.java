package fr.umontpellier.hai704i.hotel.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataOffreRepository extends JpaRepository<OffreEntity, String>
{
}
