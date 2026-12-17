package ies.puesto.salas.controller;

import ies.puesto.salas.api.SalaRequest;
import ies.puesto.salas.api.SalaResponse;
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
@RequestMapping("/api/v1/salas")
public class SalaJpaController {

   
    @GetMapping
    public List<SalaResponse> listar() {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @GetMapping("/{id}")
    public ResponseEntity<SalaResponse> buscarPorId(@PathVariable("id") long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @PostMapping
    public ResponseEntity<SalaResponse> crear(@RequestBody SalaRequest request) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @PutMapping("/{id}")
    public ResponseEntity<SalaResponse> actualizar(
            @PathVariable("id") long id,
            @RequestBody SalaRequest request) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<SalaResponse> eliminar(@PathVariable("id") long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @GetMapping("/busquedas/nombre")
    public List<SalaResponse> buscarPorNombre(@RequestParam("texto") String texto) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @GetMapping("/busquedas/tematica-y-duracion")
    public List<SalaResponse> buscarPorTematicaYDuracion(
            @RequestParam("tematica") String tematica,
            @RequestParam("maxMinutos") int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @GetMapping("/busquedas/mas-barata-para-grupo")
    public ResponseEntity<SalaResponse> buscarMasBarataParaGrupo(
            @RequestParam("jugadores") int jugadores,
            @RequestParam("maxMinutos") int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
