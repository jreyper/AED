package aula.tareas.repository;

import aula.tareas.modelo.Tarea;

import java.util.*;

abstract class RepositorioTareaFichero implements ITareaRepository {
    abstract List<Tarea> readAll();

    abstract void writeAll(List<Tarea> tareas);

    public synchronized List<Tarea> findAll() {
        return readAll();
    }

    public synchronized Optional<Tarea> findById(long id) {
        return readAll().stream().filter(t -> t.identificador() == id).findFirst();
    }

    public synchronized Tarea create(Tarea tarea) {
        List<Tarea> tareas = readAll();
        long id = tareas.stream().mapToLong(Tarea::identificador).max().orElse(0) + 1;
        Tarea nueva = new Tarea(id, tarea.nombre());
        tareas.add(nueva);
        writeAll(tareas);
        return nueva;
    }

    public synchronized Optional<Tarea> update(Tarea tarea) {
        List<Tarea> tareas = readAll();
        for (int i = 0; i < tareas.size(); i++)
            if (tareas.get(i).identificador().equals(tarea.identificador())) {
                tareas.set(i, tarea);
                writeAll(tareas);
                return Optional.of(tarea);
            }
        return Optional.empty();
    }

    public synchronized boolean delete(long id) {
        List<Tarea> tareas = readAll();
        boolean cambio = tareas.removeIf(t -> t.identificador() == id);
        if (cambio) writeAll(tareas);
        return cambio;
    }
}
