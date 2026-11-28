package aula.tareas.service;

import aula.tareas.api.TareaRequest;
import aula.tareas.modelo.Tarea;
import aula.tareas.repository.ITareaRepository;
import aula.tareas.mapper.TareaMapperServicio;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service("tareaServiceJdbc")
public class TareaServiceJdbc implements ITareaService {
    private final ITareaRepository repository;

    public TareaServiceJdbc(@Qualifier("tareaRepositoryJdbc") ITareaRepository repository) {
        this.repository = repository;
    }

    public List<Tarea> listar() {
        return repository.findAll();
    }

    public Optional<Tarea> buscar(long id) {
        return repository.findById(id);
    }

    public Tarea crear(TareaRequest request) {
        return repository.create(TareaMapperServicio.toDomain(request));
    }

    public Optional<Tarea> actualizar(long id, TareaRequest request) {
        return repository.update(TareaMapperServicio.toDomain(id, request));
    }

    public boolean eliminar(long id) {
        return repository.delete(id);
    }
}
