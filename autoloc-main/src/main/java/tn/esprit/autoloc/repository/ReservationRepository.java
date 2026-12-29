package tn.esprit.autoloc.repository;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;
import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    @Override
    @EntityGraph(attributePaths = {"client", "vehicule"})
    List<Reservation> findAll();
    @EntityGraph(attributePaths = {"client", "vehicule"})
    List<Reservation> findByClientIdClient(Long idClient);
    @EntityGraph(attributePaths = {"client", "vehicule"})
    List<Reservation> findByDateDebutAfter(LocalDate date);
    @EntityGraph(attributePaths = {"client", "vehicule"})
    List<Reservation> findByDateFinBefore(LocalDate date);
    @Query("select r from Reservation r join fetch r.client join fetch r.vehicule where r.client.idClient = :idClient")
    List<Reservation> getReservationsByClient(@Param("idClient") Long idClient);
    @Query("select c.idClient, count(r) from Client c left join c.reservations r group by c.idClient order by c.idClient")
    List<Object[]> countReservationsByClient();
}
