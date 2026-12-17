package ies.puesto.salas.repository;

import ies.puesto.salas.model.DatosSala;
import ies.puesto.salas.model.Sala;

import java.util.List;
import java.util.Optional;

/**
 * Documenta las operaciones de la api que se pueden realizar sobre los salas.
 */
public interface ISalaRepository {
    List<Sala> listar();

    Optional<Sala> buscarPorId(long id);

    long crear(DatosSala datos);

    Optional<Sala> actualizar(long id, DatosSala datos);

    boolean eliminar(long id);

    List<Sala> buscarPorNombre(String texto);

    List<Sala> buscarPorTematicaYDuracion(String tematica, int maxMinutos);

    Optional<Sala> buscarMasBarataParaGrupo(int jugadores, int maxMinutos);
}
