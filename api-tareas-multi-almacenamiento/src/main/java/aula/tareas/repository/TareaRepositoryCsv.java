package aula.tareas.repository;

import aula.tareas.modelo.Tarea;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import org.apache.commons.csv.*;

import java.nio.file.*;
import java.io.*;
import java.util.*;

@Repository
@Qualifier("tareaRepositoryCsv")
public class TareaRepositoryCsv implements ITareaRepository {
    private final Path path;

    public TareaRepositoryCsv() {
        this(Path.of("data", "tarea.csv"));
    }

    public TareaRepositoryCsv(Path path) {
        this.path = path;
    }

    private static final CSVFormat ENTRADA = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get();
    private static final CSVFormat SALIDA = CSVFormat.DEFAULT.builder().setHeader("id", "titulo").get();

    public synchronized List<Tarea> findAll() {
        try {
            if (!Files.exists(path) || Files.size(path) == 0) return new ArrayList<>();
            try (Reader reader = Files.newBufferedReader(path); CSVParser parser = ENTRADA.parse(reader)) {
                List<Tarea> tareas = new ArrayList<>();
                for (CSVRecord row : parser) tareas.add(new Tarea(Long.parseLong(row.get("id")), row.get("titulo")));
                return tareas;
            }
        } catch (IOException e) {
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
            try (BufferedWriter writer = Files.newBufferedWriter(path); CSVPrinter printer = new CSVPrinter(writer, SALIDA)) {
                for (Tarea t : tareas) printer.printRecord(t.identificador(), t.nombre());
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
