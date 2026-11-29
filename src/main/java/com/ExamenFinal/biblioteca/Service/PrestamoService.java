package com.ExamenFinal.biblioteca.Service;

import com.ExamenFinal.biblioteca.DTO.PrestamoRequestDTO;
import com.ExamenFinal.biblioteca.DTO.PrestamoResponseDTO;
import com.ExamenFinal.biblioteca.Entity.Ejemplar;
import com.ExamenFinal.biblioteca.Entity.Prestamo;
import com.ExamenFinal.biblioteca.Entity.Usuario;
import com.ExamenFinal.biblioteca.Repository.IEjemplarRepository;
import com.ExamenFinal.biblioteca.Repository.IPrestamoRepository;
import com.ExamenFinal.biblioteca.Repository.IUsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PrestamoService {

    @Autowired
    private IEjemplarRepository ejemplarRepo;

    @Autowired
    private IUsuarioRepository usuarioRepo;

    @Autowired
    private IPrestamoRepository prestamoRepo;

    // Inyecta el valor desde application.properties. Si no lo encuentra, usa 14 por defecto.
    @Value("${biblioteca.prestamo.dias:14}")
    private int diasPrestamo;

    @Transactional
    public PrestamoResponseDTO crearPrestamo(PrestamoRequestDTO prestamoReqDTO) {

        // 1. Buscamos el usuario
        Usuario usuario = usuarioRepo.findById(prestamoReqDTO.getUsuarioSub())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // 2. VALIDACIÓN DE MOROSIDAD (Regla de negocio)
        boolean tieneMorosidad = prestamoRepo.existsByUsuarioAndEstadoAndFechaDevolPrevistaBefore(
                usuario, "ENTREGADO", LocalDate.now()
        );

        if (tieneMorosidad) {
            throw new RuntimeException("Préstamo denegado: El usuario tiene libros vencidos sin devolver.");
        }

        // 3. Buscamos el ejemplar
        Ejemplar ejemplar = ejemplarRepo.findById(prestamoReqDTO.getEjemplarId())
                .orElseThrow(() -> new RuntimeException("Ejemplar no encontrado"));

        // 4. Chequeo de disponibilidad
        if (!ejemplar.getDisponible()) {
            throw new RuntimeException("El ejemplar no se encuentra disponible actualmente.");
        }

        // 5. Armamos el préstamo
        Prestamo prestamo = new Prestamo();
        prestamo.setUsuario(usuario);
        prestamo.setEjemplar(ejemplar);
        prestamo.setFechaSalida(LocalDate.now());
        prestamo.setFechaDevolPrevista(LocalDate.now().plusDays(diasPrestamo));
        prestamo.setEstado("ENTREGADO");

        // 6. Modifico datos del ejemplar
        ejemplar.setDisponible(false);

        Prestamo prestamoCreado = prestamoRepo.save(prestamo);
        return convertirResponseDTO(prestamoCreado);
    }

    @Transactional
    public PrestamoResponseDTO devolverPrestamo(Long idPrestamo) {
        Prestamo prestamo = prestamoRepo.findById(idPrestamo)
                .orElseThrow(() -> new RuntimeException("Préstamo no encontrado"));

        if ("DEVUELTO".equalsIgnoreCase(prestamo.getEstado())) {
            throw new RuntimeException("Este préstamo ya fue registrado como devuelto anteriormente.");
        }

        prestamo.setEstado("DEVUELTO");
        prestamo.setFechaDevolReal(LocalDate.now());

        Ejemplar ejemplar = prestamo.getEjemplar();
        ejemplar.setDisponible(true);
        ejemplarRepo.save(ejemplar);

        return convertirResponseDTO(prestamo);
    }

    // Historial de préstamos de un usuario específico
    @Transactional(readOnly = true)
    public List<PrestamoResponseDTO> obtenerPrestamosDeUsuario(String sub) {
        List<Prestamo> misPrestamos = prestamoRepo.findByUsuario_Auth0Sub(sub);
        return misPrestamos.stream()
                .map(this::convertirResponseDTO)
                .collect(Collectors.toList());
    }

    // Listado global de préstamos para administradores (opcionalmente filtrado por estado)
    @Transactional(readOnly = true)
    public List<PrestamoResponseDTO> obtenerTodosLosPrestamos(String estado) {
        List<Prestamo> prestamos;
        if (estado != null && !estado.trim().isEmpty()) {
            prestamos = prestamoRepo.findByEstadoIgnoreCaseOrderByFechaDevolPrevistaAsc(estado.trim());
        } else {
            prestamos = prestamoRepo.findAllByOrderByIdPrestamoDesc();
        }
        return prestamos.stream()
                .map(this::convertirResponseDTO)
                .collect(Collectors.toList());
    }

    private PrestamoResponseDTO convertirResponseDTO(Prestamo prestamoGuardado) {
        PrestamoResponseDTO dto = new PrestamoResponseDTO();
        dto.setId(prestamoGuardado.getIdPrestamo());
        dto.setEstado(prestamoGuardado.getEstado() != null ? prestamoGuardado.getEstado().trim() : null);
        dto.setFechaSalida(prestamoGuardado.getFechaSalida());
        dto.setFechaDevolucionPrevista(prestamoGuardado.getFechaDevolPrevista());
        dto.setFechaDevolucionReal(prestamoGuardado.getFechaDevolReal());

        if (prestamoGuardado.getEjemplar() != null) {
            dto.setIdEjemplar(prestamoGuardado.getEjemplar().getIdEjemplar());
            dto.setNumeroInventario(prestamoGuardado.getEjemplar().getNumeroInventario());
            if (prestamoGuardado.getEjemplar().getLibro() != null) {
                dto.setTituloLibro(prestamoGuardado.getEjemplar().getLibro().getTitulo());
            }
        }

        if (prestamoGuardado.getUsuario() != null) {
            Usuario u = prestamoGuardado.getUsuario();
            dto.setUsuarioSub(u.getAuth0Sub());
            String nombre = u.getNombre() != null ? u.getNombre().trim() : "";
            String apellido = u.getApellido() != null ? u.getApellido().trim() : "";
            String nombreCompleto = (nombre + " " + apellido).trim();
            dto.setNombreUsuario(nombreCompleto.isEmpty() ? u.getEmail() : nombreCompleto);
            dto.setEmailUsuario(u.getEmail());
        }

        return dto;
    }
}
