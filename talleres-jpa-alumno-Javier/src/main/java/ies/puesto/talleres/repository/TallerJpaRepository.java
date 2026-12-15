package ies.puesto.talleres.repository;

import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;
import ies.puesto.talleres.entity.TallerEntity;
import ies.puesto.talleres.mapper.TallerEntityMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public class TallerJpaRepository implements ITallerRepository {

    private final TallerSpringDataRepository entidades;

    public TallerJpaRepository(TallerSpringDataRepository entidades) {
        this.entidades = entidades;
    }

    @Override
    public List<Taller> listar() {
        return entidades.findAll(Sort.by("id")).stream().map(TallerEntityMapper::toDomain).toList();
    }

    @Override
    public Optional<Taller> buscarPorId(long id) {
        return entidades.findById(id).map(TallerEntityMapper::toDomain);
    }

    @Override
    public long crear(DatosTaller datos) {
        TallerEntity guardada = entidades.save(TallerEntityMapper.toEntity(datos));
        return guardada.getId();
    }

    @Override
    @Transactional
    public Optional<Taller> actualizar(long id, DatosTaller datos) {
        Optional<TallerEntity> encontrada = entidades.findById(id);
        if (encontrada.isEmpty()) {
            return Optional.empty();
        }
        TallerEntity entidad = encontrada.get();
        TallerEntityMapper.actualizarEntidad(entidad, datos);
        return Optional.of(TallerEntityMapper.toDomain(entidad));
    }

    @Override
    public boolean eliminar(long id) {
        return entidades.eliminarPorId(id) > 0;
    }

    @Override
    public List<Taller> buscarPorNombre(String texto) {
        return entidades.buscarPorNombreLiteral(texto).stream().map(TallerEntityMapper::toDomain).toList();
    }

    @Override
    public List<Taller> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        return entidades.buscarPorCategoriaYDuracion(categoria, maxMinutos).stream().map(TallerEntityMapper::toDomain).toList();
    }

    @Override
    public Optional<Taller> buscarMasBaratoParaGrupo(int participantes, int maxMinutos) {
        return entidades.buscarCandidatosParaGrupo(participantes, maxMinutos, PageRequest.of(0, 1))
                .stream().findFirst().map(TallerEntityMapper::toDomain);
    }
}
