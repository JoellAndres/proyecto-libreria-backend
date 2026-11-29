package com.ExamenFinal.biblioteca.Repository;

import com.ExamenFinal.biblioteca.Entity.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ILibroRepository extends JpaRepository<Libro, Long> {

    // Busca coincidencias parciales en el título, ignorando mayúsculas/minúsculas
    List<Libro> findByTituloContainingIgnoreCase(String titulo);

    // Busca libros que coincidan por título, nombre/apellido de autor o categoría
    List<Libro> findDistinctByTituloContainingIgnoreCaseOrListaDeAutores_NombreContainingIgnoreCaseOrListaDeAutores_ApellidoContainingIgnoreCaseOrListaDeCategorias_TipoCategoriaContainingIgnoreCase(
            String titulo,
            String nombreAutor,
            String apellidoAutor,
            String tipoCategoria
    );

    // Libros asociados a un autor específico
    List<Libro> findDistinctByListaDeAutores_IdAutor(Long idAutor);

    // Libros asociados a una categoría específica
    List<Libro> findDistinctByListaDeCategorias_IdCategoria(Long idCategoria);

}
