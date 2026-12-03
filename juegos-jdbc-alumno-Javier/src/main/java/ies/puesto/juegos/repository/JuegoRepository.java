package ies.puesto.juegos.repository;

import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.NuevoJuego;
import ies.puesto.juegos.model.ResumenCategoria;
import java.util.List;
import java.util.Optional;

public interface JuegoRepository {
    /**
     * Metodo que lista todos los juegos
     * @return lista de juegos
     */
    List<Juego> listar();

    /**
     * Metodo que busca un juego por su id
     * @param id id del juego
     * @return optinal de un juego si lo encuentra, si no encuentra, optional vacio
     */
    Optional<Juego> buscarPorId(long id);

    /**
     * Metodo que crea un juego
     * @param juego juego a crear
     * @return el juego nuevo
     */
    Juego crear(NuevoJuego juego);

    /**
     * Metodo que actualiza un juego
     * @param juego juego a actualizar
     * @return true/false
     */
    boolean actualizar(Juego juego);

    /**
     * Metodo que elimina un juego por su id
     * @param id id del juego
     * @return true/false
     */
    boolean eliminar(long id);

    /**
     * Metodo que busca un juego por el nombre
     * @param texto el nombre del juego a buscar
     * @return Lista con el juego buscado
     */
    List<Juego> buscarPorNombre(String texto);

    /**
     * Metodo que busca un juego por su precio y su duracion
     * @param desde el precio minimo
     * @param hasta el precio maximo
     * @param maxMinutos minutos maximos que dura el juego
     * @return lista con el juego buscado
     */
    List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos);

    /**
     * Metodo que busca para un grupo
     * @param jugadores jugadores del juego
     * @return lista de los grupos del juego
     */
    List<Juego> buscarParaGrupo(int jugadores);

    /**
     * Metodo que busca el juego mas corto de la categoria
     * @param categoria categoria del juego
     * @return optinal de un juego si lo encuentra, si no encuentra, optional vacio
     */
    Optional<Juego> buscarMasCortoDeCategoria(String categoria);

    /**
     * Metodo que busca las categorias con menos juegos
     * @param minimo minimo de juegos
     * @return lista de los juegos
     */
    List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo);
}
