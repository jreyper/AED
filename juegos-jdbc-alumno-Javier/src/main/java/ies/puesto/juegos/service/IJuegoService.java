package ies.puesto.juegos.service;

import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.ResumenCategoria;

import java.util.List;
import java.util.Optional;

public interface IJuegoService {
    /**
     * Metodo que lista todos los juegos
     * @return lista de los juegos
     */
    List<Juego> listar();

    /**
     * Metodo que busca por id el juego
     * @param id id del juego
     * @return optional del juego y si no encuentra, vacio
     */
    Optional<Juego> buscarPorId(long id);

    /**
     * Metodo que crea un juego
     * @param datos datos del juego
     * @return juego guardado con su id
     */
    Juego crear(DatosJuego datos);

    /**
     * Metodo que actualiza los datos del juego
     * @param id id del juego
     * @param datos datos del juego
     * @return el juego actualizado, o vacío si el id no existe
     */
    Optional<Juego> actualizar(long id, DatosJuego datos);

    /**
     * Metodo que elimina juegos por su id
     * @param id id del juego a eliminar
     * @return true/false
     */
    boolean eliminar(long id);

    /**
     * Metodo que busca un juego por su nombre
     * @param texto texto con el que busca
     * @return lista de juegos
     */
    List<Juego> buscarPorNombre(String texto);

    /**
     * Metodo que busca por precio y duracion del juego
     * @param desde precio minimo
     * @param hasta precio maximo
     * @param maxMinutos duracion maxima
     * @return lista de juegos
     */
    List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos);

    /**
     * Metodo que busca para grupo
     * @param jugadores jugadores del juego
     * @return lista de juegos
     */
    List<Juego> buscarParaGrupo(int jugadores);

    /**
     * Metodo que busca el juego mas corto de una categoria
     * @param categoria categoria del juego
     * @return el juego
     */
    Optional<Juego> buscarMasCortoDeCategoria(String categoria);

    /**
     * Metodo que busca categorias con al menos ese numero de juegos
     * @param minimo minimo de juegos
     * @return lista de categorias
     */
    List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo);
}
