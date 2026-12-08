package ies.puesto.juegos.repository;

import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import java.util.List;
import java.util.Optional;

public interface IJuegoRepository {
    /**
     * Metodo que lista todos los juegos
     * @return lista de juegos
     */
    List<Juego> listar();

    /**
     * Metodo que busca un juego por su id
     * @param id id del juego
     * @return Optional del juego; si no encuentra devuelve vacio
     */
    Optional<Juego> buscarPorId(long id);

    /**
     * Metodo que crea un juego introduciendo sus datos
     * @param datos datos del juego
     * @return id del juego creado
     */
    long crear(DatosJuego datos);

    /**
     * Metodo que actualiza un juego por su id
     * @param id id del juego
     * @param datos datos a actualizar del juego
     * @return Optional del juego; si no encuentra devuelve vacio
     */
    Optional<Juego> actualizar(long id, DatosJuego datos);

    /**
     * Metodo que elimina un juego por su id
     * @param id id del juego
     * @return true/false
     */
    boolean eliminar(long id);

    /**
     * Metodo que busca un juego por su nombre
     * @param texto texto a introducir para buscar el juego
     * @return lista de juegos
     */
    List<Juego> buscarPorNombre(String texto);

    /**
     * Metodo que busca un juego por su categoria y duracion
     * @param categoria categoria del juego
     * @param maxMinutos minutos maximos del juego
     * @return lista de juegos
     */
    List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos);

    /**
     * Metodo que busca un juego mas barato para grupo
     * @param jugadores jugadores del juego para el grupo
     * @param maxMinutos minutos maximos del juego
     * @return Optional del juego; si no encuentra devuelve vacio
     */
    Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos);
}
