package ies.puesto.talleres.controller;

import ies.puesto.talleres.api.TallerRequest;
import ies.puesto.talleres.api.TallerResponse;
import ies.puesto.talleres.mapper.TallerApiMapper;
import ies.puesto.talleres.service.ITallerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/talleres")
@Tag(name = "Talleres JPA", description = "Catálogo de talleres culturales almacenado en SQLite")
public class TallerJpaController {

    private final ITallerService service;

    public TallerJpaController(ITallerService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar talleres")
    @ApiResponse(responseCode = "200", description = "Listado ordenado por ID")
    public List<TallerResponse> listar() {
        return service.listar().stream().map(TallerApiMapper::toApi).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar un taller por ID")
    @ApiResponse(responseCode = "200", description = "Taller encontrado")
    @ApiResponse(responseCode = "400", description = "ID inválido")
    @ApiResponse(responseCode = "404", description = "Taller no encontrado")
    public ResponseEntity<TallerResponse> buscarPorId(
            @Parameter(description = "ID del taller (entero positivo)") @PathVariable("id") @Positive long id) {
        return service.buscarPorId(id)
                .map(t -> ResponseEntity.ok(TallerApiMapper.toApi(t)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear un taller")
    @ApiResponse(responseCode = "201", description = "Taller creado con su ID")
    @ApiResponse(responseCode = "400", description = "Cuerpo inválido")
    public ResponseEntity<TallerResponse> crear(@Valid @RequestBody TallerRequest request) {
        if (request.minParticipantes() > request.maxParticipantes()) {
            return ResponseEntity.badRequest().build();
        }
        var taller = service.crear(TallerApiMapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(TallerApiMapper.toApi(taller));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un taller")
    @ApiResponse(responseCode = "200", description = "Taller actualizado")
    @ApiResponse(responseCode = "400", description = "ID o cuerpo inválido")
    @ApiResponse(responseCode = "404", description = "Taller no encontrado")
    public ResponseEntity<TallerResponse> actualizar(
            @Parameter(description = "ID del taller (entero positivo)") @PathVariable("id") @Positive long id,
            @Valid @RequestBody TallerRequest request) {
        if (request.minParticipantes() > request.maxParticipantes()) {
            return ResponseEntity.badRequest().build();
        }
        return service.actualizar(id, TallerApiMapper.toDomain(request))
                .map(t -> ResponseEntity.ok(TallerApiMapper.toApi(t)))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un taller")
    @ApiResponse(responseCode = "204", description = "Taller eliminado")
    @ApiResponse(responseCode = "400", description = "ID inválido")
    @ApiResponse(responseCode = "404", description = "Taller no encontrado")
    public ResponseEntity<TallerResponse> eliminar(
            @Parameter(description = "ID del taller (entero positivo)") @PathVariable("id") @Positive long id) {
        if (service.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/busquedas/nombre")
    @Operation(summary = "Buscar talleres por nombre")
    @ApiResponse(responseCode = "200", description = "Talleres encontrados o lista vacía")
    @ApiResponse(responseCode = "400", description = "Texto inválido")
    public List<TallerResponse> buscarPorNombre(
            @Parameter(description = "Fragmento literal del nombre (máximo 120 caracteres)")
            @RequestParam("texto") @NotBlank @Size(max = 120) String texto) {
        return service.buscarPorNombre(texto).stream().map(TallerApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/categoria-y-duracion")
    @Operation(summary = "Buscar talleres por categoría y duración máxima")
    @ApiResponse(responseCode = "200", description = "Talleres encontrados o lista vacía")
    @ApiResponse(responseCode = "400", description = "Filtros inválidos")
    public List<TallerResponse> buscarPorCategoriaYDuracion(
            @Parameter(description = "Categoría exacta (máximo 60 caracteres)")
            @RequestParam("categoria") @NotBlank @Size(max = 60) String categoria,
            @Parameter(description = "Duración máxima en minutos (1 a 600)")
            @RequestParam("maxMinutos") @Min(1) @Max(600) int maxMinutos) {
        return service.buscarPorCategoriaYDuracion(categoria, maxMinutos)
                .stream().map(TallerApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/mas-barato-para-grupo")
    @Operation(summary = "Buscar el taller más barato para un grupo")
    @ApiResponse(responseCode = "200", description = "Taller encontrado")
    @ApiResponse(responseCode = "400", description = "Filtros inválidos")
    @ApiResponse(responseCode = "404", description = "Ningún taller cumple los filtros")
    public ResponseEntity<TallerResponse> buscarMasBaratoParaGrupo(
            @Parameter(description = "Número de participantes del grupo (1 a 20)")
            @RequestParam("participantes") @Min(1) @Max(20) int participantes,
            @Parameter(description = "Duración máxima en minutos (1 a 600)")
            @RequestParam("maxMinutos") @Min(1) @Max(600) int maxMinutos) {
        return service.buscarMasBaratoParaGrupo(participantes, maxMinutos)
                .map(t -> ResponseEntity.ok(TallerApiMapper.toApi(t)))
                .orElse(ResponseEntity.notFound().build());
    }
}
