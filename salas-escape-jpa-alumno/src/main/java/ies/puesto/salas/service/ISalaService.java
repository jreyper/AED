package ies.puesto.salas.service;

import ies.puesto.salas.model.DatosSala;
import ies.puesto.salas.model.Sala;

import java.util.List;
import java.util.Optional;

/**
 * Documenta la api de operaciones que se pueden realizar sobre los salas.
 */

public interface ISalaService {
    List<Sala> listar();

    Optional<Sala> buscarPorId(long id);

    Sala crear(DatosSala datos);

    Optional<Sala> actualizar(long id, DatosSala datos);

    boolean eliminar(long id);

    List<Sala> buscarPorNombre(String texto);

    List<Sala> buscarPorTematicaYDuracion(String tematica, int maxMinutos);

    Optional<Sala> buscarMasBarataParaGrupo(int jugadores, int maxMinutos);
}
