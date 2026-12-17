package ies.puesto.salas.service;

import ies.puesto.salas.model.DatosSala;
import ies.puesto.salas.model.Sala;
import ies.puesto.salas.repository.ISalaRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SalaService implements ISalaService {

    private final ISalaRepository repository;

    public SalaService(ISalaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Sala> listar() {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Optional<Sala> buscarPorId(long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Sala crear(DatosSala datos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Optional<Sala> actualizar(long id, DatosSala datos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public boolean eliminar(long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<Sala> buscarPorNombre(String texto) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<Sala> buscarPorTematicaYDuracion(String tematica, int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Optional<Sala> buscarMasBarataParaGrupo(int jugadores, int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
