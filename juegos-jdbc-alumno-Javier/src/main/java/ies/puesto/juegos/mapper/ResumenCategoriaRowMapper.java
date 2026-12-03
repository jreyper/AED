package ies.puesto.juegos.mapper;

import ies.puesto.juegos.model.ResumenCategoria;
import java.sql.ResultSet;
import java.sql.SQLException;

final class ResumenCategoriaRowMapper{
    public ResumenCategoria mapRow(ResultSet rs)  {
        try {
            return new ResumenCategoria(rs.getString("categoria"), rs.getLong("total_juegos"));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
