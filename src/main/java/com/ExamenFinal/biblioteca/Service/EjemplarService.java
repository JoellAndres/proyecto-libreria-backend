package com.ExamenFinal.biblioteca.Service;

import com.ExamenFinal.biblioteca.DTO.EjemplarResponseDTO;
import com.ExamenFinal.biblioteca.Entity.Ejemplar;
import com.ExamenFinal.biblioteca.Entity.Libro;
import com.ExamenFinal.biblioteca.Repository.IEjemplarRepository;
import com.ExamenFinal.biblioteca.Repository.ILibroRepository;
import com.ExamenFinal.biblioteca.Repository.IPrestamoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class EjemplarService {
    @Autowired
    private IEjemplarRepository ejemplarRepo;
    @Autowired
    private ILibroRepository libroRepo;
    @Autowired
    private IPrestamoRepository prestamoRepo;

    @Transactional
    public EjemplarResponseDTO crearEjemplar(Long idLibro, String numeroInventario) {
        Libro libro = libroRepo.findById(idLibro)
                .orElseThrow(() -> new RuntimeException("El libro no existe"));

        Ejemplar nuevoEjemplar = new Ejemplar();
        nuevoEjemplar.setLibro(libro);
        nuevoEjemplar.setNumeroInventario(numeroInventario);
        nuevoEjemplar.setDisponible(true);
        nuevoEjemplar.setEstadoConserva("NUEVO");

        Ejemplar ejemplarGuardado = ejemplarRepo.save(nuevoEjemplar);

        return convertirADto(ejemplarGuardado);
    }

    @Transactional(readOnly = true)
    public List<EjemplarResponseDTO> obtenerPorLibro(Long idLibro) {
        List<Ejemplar> ejemplares = ejemplarRepo.findByLibro_IdLibro(idLibro);

        List<EjemplarResponseDTO> dtos = new ArrayList<>();
        for (Ejemplar e : ejemplares) {
            dtos.add(convertirADto(e));
        }
        return dtos;
    }

    @Transactional
    public EjemplarResponseDTO cambiarEstadoConserva(Long idEjemplar, String nuevoEstado) {
        Ejemplar ejemplar = ejemplarRepo.findById(idEjemplar)
                .orElseThrow(() -> new RuntimeException("Ejemplar no encontrado"));

        if ("DADO_DE_BAJA".equalsIgnoreCase(ejemplar.getEstadoConserva())) {
            throw new RuntimeException("No se puede modificar un ejemplar que ya fue dado de baja.");
        }

        String estadoNormalizado = nuevoEstado != null ? nuevoEstado.trim().toUpperCase() : "";
        if (estadoNormalizado.isEmpty()) {
            throw new RuntimeException("El estado de conservación no puede estar vacío.");
        }

        boolean estaPrestado = prestamoRepo.existsByEjemplar_IdEjemplarAndEstadoIgnoreCase(idEjemplar, "ENTREGADO");

        // Regla de Negocio: Si el ejemplar está prestado, no se le puede modificar el estado
        if (estaPrestado) {
            throw new RuntimeException("No se puede modificar el estado de un ejemplar mientras se encuentra prestado.");
        }

        boolean fueraDeCirculacion = "DESTRUIDO".equals(estadoNormalizado) || "PERDIDO".equals(estadoNormalizado);

        ejemplar.setEstadoConserva(estadoNormalizado);
        ejemplar.setDisponible(!fueraDeCirculacion);

        ejemplarRepo.save(ejemplar);
        return convertirADto(ejemplar, false);
    }

    @Transactional
    public void darDeBajaEjemplar(Long idEjemplar) {
        Ejemplar ejemplar = ejemplarRepo.findById(idEjemplar)
                .orElseThrow(() -> new RuntimeException("Ejemplar no encontrado"));

        boolean estaPrestado = prestamoRepo.existsByEjemplar_IdEjemplarAndEstadoIgnoreCase(idEjemplar, "ENTREGADO");

        // Regla de Negocio: Solo se bloquea la baja si el ejemplar tiene un préstamo activo
        if (estaPrestado) {
            throw new RuntimeException("No podés dar de baja un ejemplar que se encuentra prestado actualmente.");
        }

        ejemplar.setDisponible(false);
        ejemplar.setEstadoConserva("DADO_DE_BAJA");
        ejemplarRepo.save(ejemplar);
    }

    private EjemplarResponseDTO convertirADto(Ejemplar ej) {
        boolean estaPrestado = prestamoRepo.existsByEjemplar_IdEjemplarAndEstadoIgnoreCase(
                ej.getIdEjemplar(), "ENTREGADO"
        );
        return convertirADto(ej, estaPrestado);
    }

    private EjemplarResponseDTO convertirADto(Ejemplar ej, boolean estaPrestado) {
        EjemplarResponseDTO dto = new EjemplarResponseDTO();

        dto.setIdEjemplar(ej.getIdEjemplar());
        dto.setTituloLibro(ej.getLibro().getTitulo());
        dto.setNumeroInventario(ej.getNumeroInventario());
        dto.setDisponible(ej.getDisponible());
        dto.setEstadoConserva(ej.getEstadoConserva());
        dto.setPrestado(estaPrestado);

        return dto;
    }
}
