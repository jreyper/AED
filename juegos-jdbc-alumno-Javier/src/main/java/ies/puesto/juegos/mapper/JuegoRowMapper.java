package ies.puesto.juegos.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.repository.entity.JuegoEntity;
import org.springframework.jdbc.core.RowMapper;

import javax.swing.tree.TreePath;


public final class JuegoRowMapper implements RowMapper<Juego> {
    
    @Override
    public Juego mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Juego(rs.getLong("id"), rs.getString("nombre"), rs.getString("categoria"), rs.getInt("precio_centimos"), rs.getInt("min_jugadores"), rs.getInt("max_jugadores"), rs.getInt("duracion_minutos"));
    }
}