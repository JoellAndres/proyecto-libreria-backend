package com.ExamenFinal.biblioteca.DTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter @Setter
@NoArgsConstructor
public class BusquedaGlobalDTO {
    private Long idGlobalDTO;
    private String tipo;
    private String tituloPrincipal;
    private String descripcionSecundaria;
    private List<String> autores;
    private List<String> categorias;
    private Integer ejemplaresDisponibles;
    private Integer totalEjemplares;
    private Integer cantidadLibros;

    public BusquedaGlobalDTO(Long idGlobalDTO, String tipo, String tituloPrincipal, String descripcionSecundaria) {
        this.idGlobalDTO = idGlobalDTO;
        this.tipo = tipo;
        this.tituloPrincipal = tituloPrincipal;
        this.descripcionSecundaria = descripcionSecundaria;
    }
}
