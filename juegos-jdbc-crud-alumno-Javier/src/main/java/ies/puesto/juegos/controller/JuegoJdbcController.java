package ies.puesto.juegos.controller;

import ies.puesto.juegos.api.JuegoRequest;
import ies.puesto.juegos.api.JuegoResponse;
import ies.puesto.juegos.mapper.JuegoApiMapper;
import ies.puesto.juegos.service.IJuegoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@Validated
@RequestMapping("/api/v1/juegos")
@Tag(name = "Juegos JDBC", description = "Catálogo de juegos almacenado en SQLite")
public class JuegoJdbcController {
    private final IJuegoService servicio;

    public JuegoJdbcController(IJuegoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar juegos")
    @ApiResponse(responseCode = "200", description = "Listado ordenado por ID")
    public List<JuegoResponse> listar() {
        return servicio.listar().stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar un juego por ID")
    @ApiResponse(responseCode = "200", description = "Juego encontrado")
    @ApiResponse(responseCode = "400", description = "ID inválido")
    @ApiResponse(responseCode = "404", description = "Juego no encontrado")
    public ResponseEntity<?> buscarPorId(@PathVariable @Positive long id) {
        return servicio.buscarPorId(id).<ResponseEntity<?>>map(j -> ResponseEntity.ok(JuegoApiMapper.toApi(j)))
                .orElseGet(() -> error(HttpStatus.NOT_FOUND, "No existe el juego " + id));
    }

    @PostMapping
    @Operation(summary = "Crear un juego")
    @ApiResponse(responseCode = "201", description = "Juego creado")
    @ApiResponse(responseCode = "400", description = "Cuerpo inválido")
    public ResponseEntity<?> crear(@Valid @RequestBody JuegoRequest request) {
        if (request.minJugadores() > request.maxJugadores())
            return error(HttpStatus.BAD_REQUEST, "El mínimo de jugadores no puede superar el máximo");
        var juego = servicio.crear(JuegoApiMapper.toDomain(request));
        return ResponseEntity.created(URI.create("/api/v1/juegos/" + juego.getIdentificador()))
                .body(JuegoApiMapper.toApi(juego));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un juego")
    @ApiResponse(responseCode = "200", description = "Juego actualizado")
    @ApiResponse(responseCode = "400", description = "ID o cuerpo inválido")
    @ApiResponse(responseCode = "404", description = "Juego no encontrado")
    public ResponseEntity<?> actualizar(@PathVariable @Positive long id, @Valid @RequestBody JuegoRequest request) {
        if (request.minJugadores() > request.maxJugadores())
            return error(HttpStatus.BAD_REQUEST, "El mínimo de jugadores no puede superar el máximo");
        return servicio.actualizar(id, JuegoApiMapper.toDomain(request))
                .<ResponseEntity<?>>map(j -> ResponseEntity.ok(JuegoApiMapper.toApi(j)))
                .orElseGet(() -> error(HttpStatus.NOT_FOUND, "No existe el juego " + id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un juego")
    @ApiResponse(responseCode = "204", description = "Juego eliminado")
    @ApiResponse(responseCode = "400", description = "ID inválido")
    @ApiResponse(responseCode = "404", description = "Juego no encontrado")
    public ResponseEntity<?> eliminar(@PathVariable @Positive long id) {
        return servicio.eliminar(id) ? ResponseEntity.noContent().build()
                : error(HttpStatus.NOT_FOUND, "No existe el juego " + id);
    }

    @GetMapping("/busquedas/nombre")
    @Operation(summary = "Buscar por nombre")
    @ApiResponse(responseCode = "200", description = "Juegos encontrados")
    @ApiResponse(responseCode = "400", description = "Texto inválido")
    public List<JuegoResponse> buscarPorNombre(@RequestParam @NotBlank @Size(max = 120) String texto) {
        return servicio.buscarPorNombre(texto).stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/categoria-y-duracion")
    @Operation(summary = "Buscar por categoría y duración máxima")
    @ApiResponse(responseCode = "200", description = "Juegos encontrados")
    @ApiResponse(responseCode = "400", description = "Filtros inválidos")
    public List<JuegoResponse> buscarPorCategoriaYDuracion(
            @RequestParam @NotBlank @Size(max = 60) String categoria,
            @RequestParam @Min(1) @Max(600) int maxMinutos) {
        return servicio.buscarPorCategoriaYDuracion(categoria, maxMinutos)
                .stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/mas-barato-para-grupo")
    @Operation(summary = "Buscar el juego más barato para un grupo")
    @ApiResponse(responseCode = "200", description = "Juego encontrado")
    @ApiResponse(responseCode = "400", description = "Filtros inválidos")
    @ApiResponse(responseCode = "404", description = "No hay juegos para esos filtros")
    public ResponseEntity<?> buscarMasBaratoParaGrupo(
            @RequestParam @Min(1) @Max(20) int jugadores,
            @RequestParam @Min(1) @Max(600) int maxMinutos) {
        return servicio.buscarMasBaratoParaGrupo(jugadores, maxMinutos)
                .<ResponseEntity<?>>map(j -> ResponseEntity.ok(JuegoApiMapper.toApi(j)))
                .orElseGet(() -> error(HttpStatus.NOT_FOUND, "No hay juegos que cumplan los filtros"));
    }

    private ResponseEntity<ProblemDetail> error(HttpStatus estado, String detalle) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
        problema.setTitle(estado == HttpStatus.BAD_REQUEST ? "Solicitud inválida" : "Juego no encontrado");
        problema.setType(URI.create("about:blank"));
        return ResponseEntity.status(estado).body(problema);
    }
}
