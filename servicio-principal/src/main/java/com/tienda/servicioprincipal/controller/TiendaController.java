package com.tienda.servicioprincipal.controller;

import com.tienda.servicioprincipal.dto.*;
import com.tienda.servicioprincipal.model.Categoria;
import com.tienda.servicioprincipal.service.TiendaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TiendaController {

    private final TiendaService service;

    public TiendaController(TiendaService service) {
        this.service = service;
    }

    @GetMapping("/productos")
    public List<ProductoResponseDTO> listarProductos() {
        return service.listarProductos();
    }

    @GetMapping("/productos/{id}")
    public ProductoResponseDTO obtenerProducto(@PathVariable Long id) {
        return service.buscarProductoPorId(id);
    }

    @GetMapping("/categorias/{id}/productos")
    public List<ProductoResponseDTO> obtenerProductosDeCategoria(@PathVariable Long id) {
        return service.listarProductosPorCategoria(id);
    }

    @GetMapping("/categorias")
    public List<CategoriaConProductosDTO> listarCategorias() {
        return service.listarCategoriasConProductos();
    }

    @PostMapping("/categorias")
    public ResponseEntity<Categoria> crearCategoria(@Valid @RequestBody Categoria categoria) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearCategoria(categoria));
    }

    @PostMapping("/productos")
    public ResponseEntity<ProductoResponseDTO> crearProducto(@Valid @RequestBody ProductoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearProducto(request));
    }
}