package aula.tareas.repository;

import aula.tareas.entity.TareaEntityXml;
import aula.tareas.modelo.Tarea;
import aula.tareas.mapper.TareaMapperXml;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import com.fasterxml.jackson.annotation.JsonRootName;
import tools.jackson.dataformat.xml.XmlMapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.nio.file.*;
import java.util.*;

@Repository
@Qualifier("tareaRepositoryXml")
public class TareaRepositoryXml extends RepositorioTareaFichero {
    private final Path path;
    private final XmlMapper mapper = XmlMapper.builder().defaultUseWrapper(false).build();

    public TareaRepositoryXml() {
        this(Path.of("data", "tarea.xml"));
    }

    public TareaRepositoryXml(Path path) {
        this.path = path;
    }

    @JsonRootName("tareas")
    public static class DocumentoXml {
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "tarea")
        private List<TareaEntityXml> tareas;

        public DocumentoXml() {
        }

        public DocumentoXml(List<TareaEntityXml> tareas) {
            this.tareas = tareas;
        }

        public List<TareaEntityXml> getTareas() {
            return tareas;
        }

        public void setTareas(List<TareaEntityXml> tareas) {
            this.tareas = tareas;
        }
    }

    List<Tarea> readAll() {
        try {
            if (!Files.exists(path) || Files.size(path) == 0) return new ArrayList<>();
            DocumentoXml d = mapper.readValue(path.toFile(), DocumentoXml.class);
            if (d.getTareas() == null) return new ArrayList<>();
            return d.getTareas().stream().map(TareaMapperXml::toDomain).collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    void writeAll(List<Tarea> tareas) {
        try {
            Path parent = path.getParent();
            if (parent != null) Files.createDirectories(parent);
            mapper.writeValue(path.toFile(), new DocumentoXml(tareas.stream().map(TareaMapperXml::toEntity).toList()));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
