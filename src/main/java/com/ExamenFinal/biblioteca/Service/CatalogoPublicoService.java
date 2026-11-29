package com.ExamenFinal.biblioteca.Service;

import com.ExamenFinal.biblioteca.DTO.BusquedaGlobalDTO;
import com.ExamenFinal.biblioteca.DTO.CatalogoLibroDTO;
import com.ExamenFinal.biblioteca.Entity.Autor;
import com.ExamenFinal.biblioteca.Entity.Categoria;
import com.ExamenFinal.biblioteca.Entity.Ejemplar;
import com.ExamenFinal.biblioteca.Entity.Libro;
import com.ExamenFinal.biblioteca.Repository.IAutorRepository;
import com.ExamenFinal.biblioteca.Repository.ICategoriaRepository;
import com.ExamenFinal.biblioteca.Repository.ILibroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CatalogoPublicoService {
    @Autowired
    private ILibroRepository libroRepo;
    @Autowired
    private IAutorRepository autorRepo;
    @Autowired
    private ICategoriaRepository categoriaRepo;

    @Transactional(readOnly = true)
    public List<BusquedaGlobalDTO> buscarOmnisearch(String termino) {
        List<BusquedaGlobalDTO> resultadosUnificados = new ArrayList<>();

        if (termino == null || termino.trim().isEmpty()) {
            return resultadosUnificados;
        }

        String q = termino.trim();

        // 1. Buscamos libros que coincidan por título, autor o categoría (deduplicados)
        List<Libro> libros = libroRepo
                .findDistinctByTituloContainingIgnoreCaseOrListaDeAutores_NombreContainingIgnoreCaseOrListaDeAutores_ApellidoContainingIgnoreCaseOrListaDeCategorias_TipoCategoriaContainingIgnoreCase(
                        q, q, q, q
                );
        for (Libro libro : libros) {
            CatalogoLibroDTO detalle = convertirALibroDTO(libro);
            BusquedaGlobalDTO dto = new BusquedaGlobalDTO(
                    libro.getIdLibro(),
                    "LIBRO",
                    libro.getTitulo(),
                    "Código / ISBN: " + libro.getCodigoLibro()
            );
            dto.setAutores(detalle.getAutores());
            dto.setCategorias(detalle.getCategorias());
            dto.setEjemplaresDisponibles(detalle.getEjemplaresDisponibles());
            dto.setTotalEjemplares(detalle.getTotalEjemplares());
            resultadosUnificados.add(dto);
        }

        // 2. Buscamos autores
        List<Autor> autores = autorRepo.findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(q, q);
        for (Autor autor : autores) {
            BusquedaGlobalDTO dto = new BusquedaGlobalDTO(
                    autor.getIdAutor(),
                    "AUTOR",
                    (autor.getNombre() + " " + autor.getApellido()).trim(),
                    "Autor del catálogo"
            );
            int cant = autor.getListaDeLibros() != null ? autor.getListaDeLibros().size() : 0;
            dto.setCantidadLibros(cant);
            resultadosUnificados.add(dto);
        }

        // 3. Buscamos categorías
        List<Categoria> categorias = categoriaRepo.findByTipoCategoriaContainingIgnoreCase(q);
        for (Categoria categoria : categorias) {
            BusquedaGlobalDTO dto = new BusquedaGlobalDTO(
                    categoria.getIdCategoria(),
                    "CATEGORIA",
                    categoria.getTipoCategoria(),
                    "Género literario"
            );
            int cant = categoria.getListaDeLibrosCat() != null ? categoria.getListaDeLibrosCat().size() : 0;
            dto.setCantidadLibros(cant);
            resultadosUnificados.add(dto);
        }

        return resultadosUnificados;
    }

    @Transactional(readOnly = true)
    public List<CatalogoLibroDTO> obtenerLibrosPorAutor(Long idAutor) {
        List<Libro> libros = libroRepo.findDistinctByListaDeAutores_IdAutor(idAutor);
        List<CatalogoLibroDTO> resultado = new ArrayList<>();
        for (Libro libro : libros) {
            resultado.add(convertirALibroDTO(libro));
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public List<CatalogoLibroDTO> obtenerLibrosPorCategoria(Long idCategoria) {
        List<Libro> libros = libroRepo.findDistinctByListaDeCategorias_IdCategoria(idCategoria);
        List<CatalogoLibroDTO> resultado = new ArrayList<>();
        for (Libro libro : libros) {
            resultado.add(convertirALibroDTO(libro));
        }
        return resultado;
    }

    private CatalogoLibroDTO convertirALibroDTO(Libro libro) {
        CatalogoLibroDTO dto = new CatalogoLibroDTO();
        dto.setIdLibro(libro.getIdLibro());
        dto.setTitulo(libro.getTitulo());
        dto.setCodigoLibro(libro.getCodigoLibro());

        if (libro.getListaDeAutores() != null) {
            for (Autor autor : libro.getListaDeAutores()) {
                dto.getAutores().add((autor.getNombre() + " " + autor.getApellido()).trim());
            }
        }

        if (libro.getListaDeCategorias() != null) {
            for (Categoria categoria : libro.getListaDeCategorias()) {
                dto.getCategorias().add(categoria.getTipoCategoria());
            }
        }

        int total = 0;
        int disponibles = 0;
        if (libro.getListaDeEjemplares() != null) {
            for (Ejemplar ej : libro.getListaDeEjemplares()) {
                if (!"DADO_DE_BAJA".equalsIgnoreCase(ej.getEstadoConserva())) {
                    total++;
                    if (Boolean.TRUE.equals(ej.getDisponible())) {
                        disponibles++;
                    }
                }
            }
        }
        dto.setTotalEjemplares(total);
        dto.setEjemplaresDisponibles(disponibles);

        return dto;
    }
}
