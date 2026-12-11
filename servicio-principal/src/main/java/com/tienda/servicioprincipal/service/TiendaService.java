package com.tienda.servicioprincipal.service;

import com.tienda.servicioprincipal.dto.*;
import com.tienda.servicioprincipal.model.*;
import com.tienda.servicioprincipal.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class TiendaService {

    private final CategoriaRepository categoriaRepo;
    private final ProductoRepository productoRepo;
    private final RestTemplate restTemplate;

    @Value("${AUX_URL}")
    private String auxUrl;

    public TiendaService(CategoriaRepository categoriaRepo, ProductoRepository productoRepo, RestTemplate restTemplate) {
        this.categoriaRepo = categoriaRepo;
        this.productoRepo = productoRepo;
        this.restTemplate = restTemplate;
    }

    public List<ProductoResponseDTO> listarProductos() {
        return productoRepo.findAll().stream().map(this::convertirConDescuento).toList();
    }

    public ProductoResponseDTO buscarProductoPorId(Long id) {
        Producto producto = productoRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        return convertirConDescuento(producto);
    }

    public List<ProductoResponseDTO> listarProductosPorCategoria(Long categoriaId) {
        if (!categoriaRepo.existsById(categoriaId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria no encontrada");
        }
        return productoRepo.findByCategoriaId(categoriaId).stream().map(this::convertirConDescuento).toList();
    }

    public List<CategoriaConProductosDTO> listarCategoriasConProductos() {
        return categoriaRepo.findAll().stream().map(cat -> {
            CategoriaConProductosDTO dto = new CategoriaConProductosDTO();
            dto.setId(cat.getId());
            dto.setNombre(cat.getNombre());
            dto.setProductos(cat.getProductos().stream().map(this::convertirConDescuento).toList());
            return dto;
        }).toList();
    }

    public Categoria crearCategoria(Categoria categoria) {
        return categoriaRepo.save(categoria);
    }

    public ProductoResponseDTO crearProducto(ProductoRequestDTO req) {
        Categoria categoria = categoriaRepo.findById(req.getCategoriaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoriaId no existe"));

        Producto producto = new Producto();
        producto.setNombre(req.getNombre());
        producto.setPrecio(req.getPrecio());
        producto.setCategoria(categoria);

        Producto guardado = productoRepo.save(producto);
        return convertirConDescuento(guardado);
    }

    private ProductoResponseDTO convertirConDescuento(Producto producto) {
        ProductoResponseDTO dto = new ProductoResponseDTO();
        dto.setId(producto.getId());
        dto.setNombre(producto.getNombre());
        dto.setPrecio(producto.getPrecio());
        dto.setCategoriaId(producto.getCategoria().getId());
        dto.setCategoria(producto.getCategoria().getNombre());

        // Llamada al servicio auxiliar con tolerancia a fallos
        try {
            String base = auxUrl.endsWith("/") ? auxUrl.substring(0, auxUrl.length() - 1) : auxUrl;
            String url = base + "/api/descuento?precio=" + producto.getPrecio()
                    + "&categoria=" + producto.getCategoria().getNombre();

            @SuppressWarnings("unchecked")
            Map<String, Object> respuesta = restTemplate.getForObject(url, Map.class);

            if (respuesta != null) {
                if (respuesta.get("porcentaje") != null) {
                    dto.setPorcentajeDescuento(((Number) respuesta.get("porcentaje")).intValue());
                }
                if (respuesta.get("precioFinal") != null) {
                    dto.setPrecioFinal(((Number) respuesta.get("precioFinal")).doubleValue());
                }
            }
        } catch (Exception e) {
            // Si el auxiliar se cae, responde sin descuento y no truena
        }
        return dto;
    }
}