package ies.puesto.juegos.repository;

import ies.puesto.juegos.mapper.JuegoRowMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.NuevoJuego;
import ies.puesto.juegos.model.ResumenCategoria;
import org.springframework.boot.autoconfigure.batch.BatchProperties;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JuegoJdbcRepository implements JuegoRepository {
    
    private final JdbcTemplate jdbc;
    private static final RowMapper<Juego> rowMapper = new JuegoRowMapper();

    public JuegoJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Juego> listar() {
        String sql = "SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos FROM juegos";
        return jdbc.query(sql, rowMapper);
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        String sql = "SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos FROM juegos WHERE id = ?";
        return jdbc.query(sql, rowMapper, id).stream().findFirst();
    }

    @Override
    public Juego crear(NuevoJuego juego) {
        String sql = "INSERT INTO juegos(nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos) VALUES(?,?,?,?,?,?)";
        KeyHolder keyholder = new GeneratedKeyHolder();
        jdbc.update(con -> {PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            ps.setString(1, juego.titulo());
            ps.setString(2, juego.genero());
            ps.setInt(3, juego.costeEnCentimos());
            ps.setInt(4, juego.jugadoresMinimos());
            ps.setInt(5, juego.jugadoresMaximos());
            ps.setInt(6, juego.minutosDePartida());
            return ps;
        }, keyholder);
        long id = keyholder.getKey().longValue();
        return new Juego(id, juego.titulo(), juego.genero(), juego.costeEnCentimos(), juego.jugadoresMinimos(), juego.jugadoresMaximos(), juego.minutosDePartida());
    }

    @Override
    public boolean actualizar(Juego juego) {
        String sql = "UPDATE juegos SET nombre = ?, categoria = ?, precio_centimos = ?, min_jugadores = ?, max_jugadores = ?, duracion_minutos = ? WHERE id = ?";
        int filas = jdbc.update(con -> {PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, juego.getTitulo());
            ps.setString(2, juego.getGenero());
            ps.setInt(3, juego.getCosteEnCentimos());
            ps.setInt(4, juego.getJugadoresMinimos());
            ps.setInt(5, juego.getJugadoresMaximos());
            ps.setInt(6, juego.getMinutosDePartida());
            ps.setLong(7, juego.getIdentificador());
        return ps;
        });
        return filas > 0;
    }

    @Override
    public boolean eliminar(long id) {
        String sql = "DELETE FROM juegos WHERE id = ?";

        int filas = jdbc.update(con -> {PreparedStatement ps = con.prepareStatement(sql);
            ps.setLong(1, id);
            return ps;
        });
        return filas > 0;
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        String sql = "SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos FROM juegos WHERE nombre LIKE ? ORDER BY nombre, id";
        return jdbc.query(sql, rowMapper, "%" + texto + "%");
    }

    @Override
    public List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos) {
        String sql = "SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos FROM juegos WHERE precio_centimos BETWEEN ? AND ? AND duracion_minutos <= ? ORDER BY precio_centimos, nombre";
        return jdbc.query(sql, rowMapper, desde, hasta, maxMinutos);
    }

    @Override
    public List<Juego> buscarParaGrupo(int jugadores) {
        String sql = "SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos FROM juegos WHERE min_jugadores <= ? AND max_jugadores >= ? ORDER BY nombre";
        return jdbc.query(sql, rowMapper, jugadores, jugadores);
    }

    @Override
    public Optional<Juego> buscarMasCortoDeCategoria(String categoria) {
        String sql = "SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos FROM juegos WHERE categoria = ? ORDER BY duracion_minutos, id LIMIT 1";
        return jdbc.query(sql, rowMapper, categoria).stream().findFirst();
    }

    @Override
    public List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo) {
        String sql = "SELECT categoria, COUNT(*) AS total_juegos FROM juegos GROUP BY categoria HAVING COUNT(*) >= ? ORDER BY id";
        return jdbc.query(sql, (rs, rowNum) -> 
                new ResumenCategoria(
                        rs.getString("categoria"),
                        rs.getInt("total_juegos")
                ), minimo);
    }
}
