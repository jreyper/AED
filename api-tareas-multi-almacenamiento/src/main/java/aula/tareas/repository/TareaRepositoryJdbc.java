package aula.tareas.repository;

import aula.tareas.modelo.Tarea;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Statement;
import java.util.*;

@Repository
@Qualifier("tareaRepositoryJdbc")
public class TareaRepositoryJdbc implements ITareaRepository {
    private final JdbcTemplate jdbc;

    public TareaRepositoryJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Tarea> findAll() {
        return jdbc.query("SELECT id, titulo FROM tareas_jdbc", (rs, n) -> new Tarea(rs.getLong("id"), rs.getString("titulo")));
    }

    public Optional<Tarea> findById(long id) {
        return jdbc.query("SELECT id, titulo FROM tareas_jdbc WHERE id=?", (rs, n) -> new Tarea(rs.getLong("id"), rs.getString("titulo")), id).stream().findFirst();
    }

    public Tarea create(Tarea tarea) {
        GeneratedKeyHolder k = new GeneratedKeyHolder();
        jdbc.update(c -> {
            var p = c.prepareStatement("INSERT INTO tareas_jdbc(titulo) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
            p.setString(1, tarea.nombre());
            return p;
        }, k);
        return new Tarea(Objects.requireNonNull(k.getKey()).longValue(), tarea.nombre());
    }

    public Optional<Tarea> update(Tarea tarea) {
        int n = jdbc.update("UPDATE tareas_jdbc SET titulo=? WHERE id=?", tarea.nombre(), tarea.identificador());
        return n == 0 ? Optional.empty() : Optional.of(tarea);
    }

    public boolean delete(long id) {
        return jdbc.update("DELETE FROM tareas_jdbc WHERE id=?", id) > 0;
    }
}
