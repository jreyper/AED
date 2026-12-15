package ies.puesto.talleres.repository;

import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;

import java.util.List;
import java.util.Optional;

public interface ITallerRepository {
    /**
     * Metodo que lista talleres
     * @return lista de taller
     */
    List<Taller> listar();

    /**
     * Metodo que busca un taller por su id
     * @param id id del taller
     * @return Optional del taller, si no encuentra es vacio
     */
    Optional<Taller> buscarPorId(long id);

    /**
     * Metodo que crea un taller
     * @param datos datos del taller
     * @return Taller creado
     */
    long crear(DatosTaller datos);

    /**
     * Metodo que actualiza un taller por su id
     * @param id id del taller
     * @param datos datos del taller
     * @return Optional del taller, si no encuentra es vacio
     */
    Optional<Taller> actualizar(long id, DatosTaller datos);

    /**
     * Metodo que elimina un taller por su id
     * @param id id del taller
     * @return true/false
     */
    boolean eliminar(long id);

    /**
     * Metodo que busca un taller por su nombre
     * @param texto texto a introducir para buscar
     * @return lista de talleres
     */
    List<Taller> buscarPorNombre(String texto);

    /**
     * Metodo que busca un taller por su categoria y su duracion
     * @param categoria categoria del taller
     * @param maxMinutos minutos maximos
     * @return lista de talleres
     */
    List<Taller> buscarPorCategoriaYDuracion(String categoria, int maxMinutos);

    /**
     * Metodo que busca el taller mas barato
     * @param participantes participantes
     * @param maxMinutos minutos maximos
     * @return Optional del taller, si no encuentra es vacio
     */
    Optional<Taller> buscarMasBaratoParaGrupo(int participantes, int maxMinutos);
}
