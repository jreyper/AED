package ies.puesto.salas.repository;

import ies.puesto.salas.entity.SalaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


/**
 * Nota: Construye las query para cada una de las operaciones de busqueda especificas
 */

public interface SalaSpringDataRepository extends JpaRepository<SalaEntity, Long> {

    default List<SalaEntity> buscarPorNombreLiteral(String texto) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    default List<SalaEntity> buscarPorTematicaYDuracion(String tematica, int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    default List<SalaEntity> buscarCandidatosParaGrupo(int jugadores, int maxMinutos, Pageable pagina) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    default int eliminarPorId(long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
