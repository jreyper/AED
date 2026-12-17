package ies.puesto.salas.repository;

import ies.puesto.salas.model.DatosSala;
import ies.puesto.salas.model.Sala;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class SalaJpaRepository implements ISalaRepository {


    public SalaJpaRepository(SalaSpringDataRepository jpaRepository) {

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
    public long crear(DatosSala datos) {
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
