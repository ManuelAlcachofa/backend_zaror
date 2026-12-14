package cl.duoc.zaror.finanzas.service;

import cl.duoc.zaror.finanzas.model.EstadoReserva;
import cl.duoc.zaror.finanzas.model.Reserva;
import cl.duoc.zaror.finanzas.repository.ReservaRepository;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;

/** Reglas de las reservas: horarios válidos y nunca dos arriendos confirmados que se solapen. */
@Service
public class ReservaService {

    private static final String SOLAPE = "Ya existe un arriendo confirmado en ese horario";
    private static final Long SIN_EXCLUIR = -1L;

    private final ReservaRepository repositorio;

    public ReservaService(ReservaRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Reserva> listar() {
        return repositorio.findAllByOrderByFechaAscHoraInicioAsc();
    }

    public Reserva obtener(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Reserva " + id + " no encontrada"));
    }

    private void validarHorario(String inicio, String fin) {
        if (fin.compareTo(inicio) <= 0) {
            throw new IllegalArgumentException("La hora de término debe ser posterior a la de inicio");
        }
    }

    private boolean haySolape(Reserva r, Long excluirId) {
        return repositorio.contarSolapes(EstadoReserva.CONFIRMADA, r.getFecha(),
                r.getHoraInicio(), r.getHoraFin(), excluirId) > 0;
    }

    /** Una reserva rechazada puede cruzarse con otra (justamente por eso se rechazó). */
    public Reserva crear(Reserva nueva) {
        validarHorario(nueva.getHoraInicio(), nueva.getHoraFin());
        if (nueva.getEstado() != EstadoReserva.RECHAZADA && haySolape(nueva, SIN_EXCLUIR)) {
            throw new ConflictoException(SOLAPE);
        }
        nueva.setId(null);
        nueva.setMotivo(nueva.getMotivo().trim());
        return repositorio.save(nueva);
    }

    /** Al editar, la reserva vuelve a PENDIENTE para que la directiva la confirme de nuevo. */
    public Reserva actualizar(Long id, Reserva cambios) {
        Reserva actual = obtener(id);
        validarHorario(cambios.getHoraInicio(), cambios.getHoraFin());
        if (haySolape(cambios, id)) {
            throw new ConflictoException(SOLAPE);
        }
        actual.setFecha(cambios.getFecha());
        actual.setHoraInicio(cambios.getHoraInicio());
        actual.setHoraFin(cambios.getHoraFin());
        actual.setMotivo(cambios.getMotivo().trim());
        actual.setEstado(EstadoReserva.PENDIENTE);
        return repositorio.save(actual);
    }

    public Reserva cambiarEstado(Long id, EstadoReserva estado) {
        Reserva actual = obtener(id);
        if (estado == EstadoReserva.CONFIRMADA && haySolape(actual, id)) {
            throw new ConflictoException("No se puede confirmar: se solapa con otro arriendo confirmado");
        }
        actual.setEstado(estado);
        return repositorio.save(actual);
    }

    public void eliminar(Long id) {
        repositorio.delete(obtener(id));
    }
}
