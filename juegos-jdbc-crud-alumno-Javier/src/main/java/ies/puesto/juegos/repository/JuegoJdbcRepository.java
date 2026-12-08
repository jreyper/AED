package ies.puesto.juegos.repository;

import ies.puesto.juegos.entity.JuegoEntity;
import ies.puesto.juegos.mapper.JuegoEntityMapper;
import ies.puesto.juegos.mapper.JuegoRowMapper;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class JuegoJdbcRepository implements IJuegoRepository {
    private final JdbcTemplate jdbc;
    private final JuegoRowMapper rowMapper;

    public JuegoJdbcRepository(JdbcTemplate jdbc, JuegoRowMapper rowMapper) {
        this.jdbc = jdbc;
        this.rowMapper = rowMapper;
    }

    private Optional<Juego> convertir(List<JuegoEntity> filas) {
        return filas.stream().findFirst().map(JuegoEntityMapper::toDomain);
    }

    @Override
    public List<Juego> listar() {
        return jdbc.query("SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos FROM juegos ORDER BY id ASC", rowMapper)
                .stream().map(JuegoEntityMapper::toDomain).toList();
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        return convertir(jdbc.query("SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos FROM juegos WHERE id = ?", rowMapper, id));
    }

    @Override
    public long crear(DatosJuego datos) {
        String sql = "INSERT INTO juegos (nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos) VALUES (?, ?, ?, ?, ?, ?)";
        KeyHolder claves = new GeneratedKeyHolder();
        jdbc.update(con -> {
            var ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, datos.nombreSolicitado());
            ps.setString(2, datos.categoriaSolicitada());
            ps.setInt(3, datos.precioSolicitado());
            ps.setInt(4, datos.minJugadoresSolicitado());
            ps.setInt(5, datos.maxJugadoresSolicitado());
            ps.setInt(6, datos.duracionSolicitada());
            return ps;
        }, claves);
        Number clave = claves.getKey();
        if (clave == null) throw new IllegalStateException("No se pudo obtener el ID generado");
        return clave.longValue();
    }

    @Override
    public Optional<Juego> actualizar(long id, DatosJuego datos) {
        int filas = jdbc.update("UPDATE juegos SET nombre=?, categoria=?, precio_centimos=?, min_jugadores=?, max_jugadores=?, duracion_minutos=? WHERE id=?",
                datos.nombreSolicitado(), datos.categoriaSolicitada(), datos.precioSolicitado(),
                datos.minJugadoresSolicitado(), datos.maxJugadoresSolicitado(),
                datos.duracionSolicitada(), id);
        return filas == 1 ? buscarPorId(id) : Optional.empty();
    }

    @Override
    public boolean eliminar(long id) {
        return jdbc.update("DELETE FROM juegos WHERE id = ?", id) == 1;
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        return jdbc.query("SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos FROM juegos WHERE instr(nombre, ?) > 0 ORDER BY id ASC", rowMapper, texto)
                .stream().map(JuegoEntityMapper::toDomain).toList();
    }

    @Override
    public List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        return jdbc.query("SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos FROM juegos WHERE categoria = ? AND duracion_minutos <= ? ORDER BY duracion_minutos ASC, id ASC",
                rowMapper, categoria, maxMinutos).stream().map(JuegoEntityMapper::toDomain).toList();
    }

    @Override
    public Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos) {
        return convertir(jdbc.query("SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos FROM juegos WHERE min_jugadores <= ? AND max_jugadores >= ? AND duracion_minutos <= ? ORDER BY precio_centimos ASC, id ASC LIMIT 1",
                rowMapper, jugadores, jugadores, maxMinutos));
    }
}
