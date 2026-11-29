package com.ExamenFinal.biblioteca.DTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter @Setter
@NoArgsConstructor
public class CatalogoLibroDTO {
    private Long idLibro;
    private String titulo;
    private String codigoLibro;
    private List<String> autores = new ArrayList<>();
    private List<String> categorias = new ArrayList<>();
    private int ejemplaresDisponibles;
    private int totalEjemplares;
}
