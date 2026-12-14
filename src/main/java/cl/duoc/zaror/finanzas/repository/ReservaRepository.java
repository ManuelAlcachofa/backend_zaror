package cl.duoc.zaror.finanzas.repository;

import cl.duoc.zaror.finanzas.model.EstadoReserva;
import cl.duoc.zaror.finanzas.model.Reserva;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findAllByOrderByFechaAscHoraInicioAsc();

    /** Cuenta los arriendos en [estado] que se cruzan con el horario dado (se ignora la reserva [excluirId]). */
    @Query("""
            select count(r) from Reserva r
            where r.estado = :estado and r.fecha = :fecha
              and r.horaInicio < :fin and r.horaFin > :inicio
              and r.id <> :excluirId
            """)
    long contarSolapes(@Param("estado") EstadoReserva estado,
                       @Param("fecha") String fecha,
                       @Param("inicio") String inicio,
                       @Param("fin") String fin,
                       @Param("excluirId") Long excluirId);
}
