package aula.tareas.repository;

import aula.tareas.modelo.Tarea;
import aula.tareas.entity.TareaEntityOrm;
import aula.tareas.mapper.TareaMapperOrm;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@Qualifier("tareaRepositoryOrm")
public class TareaRepositoryOrm implements ITareaRepository {
    private final ITareaRepositoryJpa jpa;

    public TareaRepositoryOrm(ITareaRepositoryJpa jpa) {
        this.jpa = jpa;
    }

    public List<Tarea> findAll() {
        return jpa.findAll().stream().map(TareaMapperOrm::toDomain).toList();
    }

    public Optional<Tarea> findById(long id) {
        return jpa.findById(id).map(TareaMapperOrm::toDomain);
    }

    public Tarea create(Tarea tarea) {
        TareaEntityOrm e = jpa.save(TareaMapperOrm.toEntity(tarea));
        return TareaMapperOrm.toDomain(e);
    }

    public Optional<Tarea> update(Tarea tarea) {
        return jpa.findById(tarea.identificador()).map(e -> {
            e.setNombreTarea(tarea.nombre());
            return TareaMapperOrm.toDomain(jpa.save(e));
        });
    }

    public boolean delete(long id) {
        if (!jpa.existsById(id)) return false;
        jpa.deleteById(id);
        return true;
    }
}
