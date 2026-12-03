package ies.puesto.juegos.controller;

import ies.puesto.juegos.controller.api.JuegoRequest;
import ies.puesto.juegos.controller.api.JuegoResponse;
import ies.puesto.juegos.controller.api.ResumenCategoriaResponse;
import ies.puesto.juegos.mapper.JuegoApiMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.service.IJuegoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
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
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/juegos")
@Tag(name = "Juegos", description = "Catálogo de juegos de mesa sobre SQLite con JDBC")
public class JuegoJdbcController {

    private final IJuegoService service;

    public JuegoJdbcController(IJuegoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar los juegos ordenados por ID")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Lista de juegos"))
    public List<JuegoResponse> listar() {
        return service.listar().stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar un juego por su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juego encontrado"),
            @ApiResponse(responseCode = "400", description = "ID no positivo", content = @Content),
            @ApiResponse(responseCode = "404", description = "No existe ningún juego con ese ID")
    })
    public ResponseEntity<?> buscarPorId(@PathVariable @Positive long id) {
        return respuesta(service.buscarPorId(id), "No existe ningún juego con el ID " + id);
    }

    @PostMapping
    @Operation(summary = "Crear un juego")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Juego creado; Location apunta a él"),
            @ApiResponse(responseCode = "400", description = "Cuerpo inválido", content = @Content)
    })
    public ResponseEntity<JuegoResponse> crear(@Valid @RequestBody JuegoRequest request) {
        comprobarJugadores(request);
        Juego creado = service.crear(JuegoApiMapper.toDomain(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.getIdentificador())
                .toUri();
        return ResponseEntity.created(location).body(JuegoApiMapper.toApi(creado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cambiar los datos de un juego")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juego actualizado"),
            @ApiResponse(responseCode = "400", description = "ID o cuerpo inválido", content = @Content),
            @ApiResponse(responseCode = "404", description = "No existe ningún juego con ese ID")
    })
    public ResponseEntity<?> actualizar(@PathVariable @Positive long id, @Valid @RequestBody JuegoRequest request) {
        comprobarJugadores(request);
        return respuesta(service.actualizar(id, JuegoApiMapper.toDomain(request)),
                "No existe ningún juego con el ID " + id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Borrar un juego")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Juego borrado (sin cuerpo)"),
            @ApiResponse(responseCode = "400", description = "ID no positivo", content = @Content),
            @ApiResponse(responseCode = "404", description = "No existe ningún juego con ese ID")
    })
    public ResponseEntity<?> eliminar(@PathVariable @Positive long id) {
        if (service.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return noEncontrado("No existe ningún juego con el ID " + id);
    }

    @GetMapping("/busquedas/por-nombre")
    @Operation(summary = "1 · Juegos cuyo nombre contiene un texto")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de juegos (puede ser [])"),
            @ApiResponse(responseCode = "400", description = "Texto ausente, en blanco, largo o con % o _",
                    content = @Content)
    })
    public List<JuegoResponse> buscarPorNombre(
            @RequestParam @NotBlank @Size(max = 120) @Pattern(regexp = "[^%_]*") String texto) {
        return service.buscarPorNombre(texto).stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/por-precio-y-duracion")
    @Operation(summary = "2 · Juegos en un rango de precio y con una duración máxima")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de juegos (puede ser [])"),
            @ApiResponse(responseCode = "400", description = "Parámetro ausente, fuera de rango o desde > hasta",
                    content = @Content)
    })
    public List<JuegoResponse> buscarPorPrecioYDuracion(
            @RequestParam @Min(0) @Max(1_000_000) int desde,
            @RequestParam @Min(0) @Max(1_000_000) int hasta,
            @RequestParam @Min(1) @Max(600) int maxMinutos) {
        if (desde > hasta) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "desde no puede ser mayor que hasta");
        }
        return service.buscarPorPrecioYDuracion(desde, hasta, maxMinutos).stream()
                .map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/para-grupo")
    @Operation(summary = "3 · Juegos para un grupo de ese tamaño")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de juegos (puede ser [])"),
            @ApiResponse(responseCode = "400", description = "Jugadores ausente o fuera de 1-20", content = @Content)
    })
    public List<JuegoResponse> buscarParaGrupo(@RequestParam @Min(1) @Max(20) int jugadores) {
        return service.buscarParaGrupo(jugadores).stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/mas-corto")
    @Operation(summary = "4 · El juego más corto de una categoría")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juego encontrado"),
            @ApiResponse(responseCode = "400", description = "Categoría ausente, en blanco o larga", content = @Content),
            @ApiResponse(responseCode = "404", description = "La categoría no tiene juegos")
    })
    public ResponseEntity<?> buscarMasCortoDeCategoria(@RequestParam @NotBlank @Size(max = 60) String categoria) {
        return respuesta(service.buscarMasCortoDeCategoria(categoria),
                "No hay juegos de la categoría " + categoria);
    }

    @GetMapping("/busquedas/resumen-categorias")
    @Operation(summary = "5 · Categorías con un mínimo de juegos")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de categorías con su total (puede ser [])"),
            @ApiResponse(responseCode = "400", description = "Mínimo ausente o menor que 1", content = @Content)
    })
    public List<ResumenCategoriaResponse> buscarCategoriasConMinimoDeJuegos(@RequestParam @Min(1) int minimo) {
        return service.buscarCategoriasConMinimoDeJuegos(minimo).stream().map(JuegoApiMapper::toApi).toList();
    }
    
    private ResponseEntity<?> respuesta(Optional<Juego> juego, String detalle) {
        if (juego.isEmpty()) {
            return noEncontrado(detalle);
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }

    private ResponseEntity<ProblemDetail> noEncontrado(String detalle) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, detalle));
    }

    private void comprobarJugadores(JuegoRequest request) {
        if (request.maxJugadores() < request.minJugadores()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "maxJugadores no puede ser menor que minJugadores");
        }
    }
}
