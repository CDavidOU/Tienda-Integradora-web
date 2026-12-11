package com.tienda.servicioprincipal.dto;

import java.util.List;

public class CategoriaConProductosDTO {
    private Long id;
    private String nombre;
    private List<ProductoResponseDTO> productos;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public List<ProductoResponseDTO> getProductos() { return productos; }
    public void setProductos(List<ProductoResponseDTO> productos) { this.productos = productos; }
}