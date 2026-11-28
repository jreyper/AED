package aula.tareas.repository;

import aula.tareas.modelo.Tarea;
import aula.tareas.entity.TareaEntityJson;
import aula.tareas.mapper.TareaMapperJson;
import org.springframework.beans.factory.annotation.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.*;
import java.util.*;

@Repository
@Qualifier("tareaRepositoryJson")
public class TareaRepositoryJson implements ITareaRepository {
    private final Path path;
    private final JsonMapper mapper;

    @Autowired
    public TareaRepositoryJson(JsonMapper mapper) {
        this(Path.of("data", "tarea.json"), mapper);
    }

    public TareaRepositoryJson(Path path, JsonMapper mapper) {
        this.path = path;
        this.mapper = mapper;
    }

    public synchronized List<Tarea> findAll() {
        try {
            if (!Files.exists(path) || Files.size(path) == 0) return new ArrayList<>();
            TareaEntityJson[] datos = mapper.readValue(path.toFile(), TareaEntityJson[].class);
            return Arrays.stream(datos).map(TareaMapperJson::toDomain).toList().stream().collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public synchronized Optional<Tarea> findById(long id) {
        return findAll().stream().filter(t -> t.identificador() == id).findFirst();
    }

    public synchronized Tarea create(Tarea tarea) {
        List<Tarea> l = findAll();
        long id = l.stream().mapToLong(Tarea::identificador).max().orElse(0) + 1;
        Tarea n = new Tarea(id, tarea.nombre());
        l.add(n);
        saveAll(l);
        return n;
    }

    public synchronized Optional<Tarea> update(Tarea tarea) {
        List<Tarea> l = findAll();
        for (int i = 0; i < l.size(); i++)
            if (l.get(i).identificador().equals(tarea.identificador())) {
                l.set(i, tarea);
                saveAll(l);
                return Optional.of(tarea);
            }
        return Optional.empty();
    }

    public synchronized boolean delete(long id) {
        List<Tarea> l = findAll();
        boolean b = l.removeIf(t -> t.identificador() == id);
        if (b) saveAll(l);
        return b;
    }

    private void saveAll(List<Tarea> tareas) {
        try {
            Path parent = path.getParent();
            if (parent != null) Files.createDirectories(parent);
            mapper.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), tareas.stream().map(TareaMapperJson::toEntity).toList());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
