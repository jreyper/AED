package ies.puesto.salas.mapper;

import ies.puesto.salas.api.SalaRequest;
import ies.puesto.salas.api.SalaResponse;
import ies.puesto.salas.model.DatosSala;
import ies.puesto.salas.model.Sala;

public final class SalaApiMapper {
    private SalaApiMapper() {
    }

    public static DatosSala toDomain(SalaRequest request) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public static SalaResponse toApi(Sala sala) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
