package com.ExamenFinal.biblioteca.Controller;

import com.ExamenFinal.biblioteca.DTO.BusquedaGlobalDTO;
import com.ExamenFinal.biblioteca.DTO.CatalogoLibroDTO;
import com.ExamenFinal.biblioteca.Service.CatalogoPublicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/catalogo") // Esta será la ruta abierta a todo público
@CrossOrigin(origins = "*")
public class CatalogoPublicoController {

    @Autowired
    private CatalogoPublicoService catalogoPublicoService;

    // Endpoint: GET http://localhost:8080/api/catalogo/buscar?q=termino
    @GetMapping("/buscar")
    public ResponseEntity<List<BusquedaGlobalDTO>> busquedaGlobal(@RequestParam(name = "q") String termino) {
        return ResponseEntity.ok(catalogoPublicoService.buscarOmnisearch(termino));
    }

    // Endpoint: GET http://localhost:8080/api/catalogo/autor/{idAutor}/libros
    @GetMapping("/autor/{idAutor}/libros")
    public ResponseEntity<List<CatalogoLibroDTO>> librosPorAutor(@PathVariable Long idAutor) {
        return ResponseEntity.ok(catalogoPublicoService.obtenerLibrosPorAutor(idAutor));
    }

    // Endpoint: GET http://localhost:8080/api/catalogo/categoria/{idCategoria}/libros
    @GetMapping("/categoria/{idCategoria}/libros")
    public ResponseEntity<List<CatalogoLibroDTO>> librosPorCategoria(@PathVariable Long idCategoria) {
        return ResponseEntity.ok(catalogoPublicoService.obtenerLibrosPorCategoria(idCategoria));
    }
}
