package com.ExamenFinal.biblioteca.Controller;

import com.ExamenFinal.biblioteca.DTO.PrestamoRequestDTO;
import com.ExamenFinal.biblioteca.DTO.PrestamoResponseDTO;
import com.ExamenFinal.biblioteca.Service.PrestamoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
@CrossOrigin(origins = "*")
public class PrestamoController {

    @Autowired
    private PrestamoService prestamoService;

    // Lista todos los préstamos (o filtrados por ?estado=ENTREGADO) - Solo Admin
    @GetMapping
    @PreAuthorize("hasAuthority('admin:access')")
    public ResponseEntity<List<PrestamoResponseDTO>> obtenerTodosLosPrestamos(
            @RequestParam(required = false) String estado) {
        return ResponseEntity.ok(prestamoService.obtenerTodosLosPrestamos(estado));
    }

    // Extrae el Sub(ID) desde el token (Principal) para listar los préstamos propios
    @GetMapping("/mis-prestamos")
    public ResponseEntity<List<PrestamoResponseDTO>> obtenerMisPrestamos(Principal principal) {
        String sub = principal.getName();
        return ResponseEntity.ok(prestamoService.obtenerPrestamosDeUsuario(sub));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('admin:access')")
    public ResponseEntity<PrestamoResponseDTO> crearPrestamo(@RequestBody PrestamoRequestDTO dto) {
        return ResponseEntity.ok(prestamoService.crearPrestamo(dto));
    }

    @PutMapping("/{id}/devolucion")
    @PreAuthorize("hasAuthority('admin:access')")
    public ResponseEntity<PrestamoResponseDTO> procesarDevolucion(@PathVariable Long id) {
        return ResponseEntity.ok(prestamoService.devolverPrestamo(id));
    }
}
