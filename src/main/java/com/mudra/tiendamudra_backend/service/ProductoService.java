package com.mudra.tiendamudra_backend.service;

import com.mudra.tiendamudra_backend.model.Producto;
import com.mudra.tiendamudra_backend.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<Producto> obtenerTodos() {
        return productoRepository.findAll();
    }

    public Optional<Producto> obtenerPorId(Long id) {
        return productoRepository.findById(id);
    }

    public List<Producto> buscarPorCategoria(String categoria) {
        return productoRepository.findByCategoriaIgnoreCase(categoria);
    }

    public List<Producto> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContainingIgnoreCase(nombre);
    }

    public Producto guardar(Producto producto) {
        if (producto.getStockCritico() == null) {
            producto.setStockCritico(3);
        }
        return productoRepository.save(producto);
    }

    public Optional<Producto> actualizar(Long id, Producto datosActualizados) {
        return productoRepository.findById(id).map(existente -> {
            existente.setNombre(datosActualizados.getNombre());
            existente.setPrecio(datosActualizados.getPrecio());
            existente.setStock(datosActualizados.getStock());
            if (datosActualizados.getStockCritico() != null) {
                existente.setStockCritico(datosActualizados.getStockCritico());
            }
            existente.setCategoria(datosActualizados.getCategoria());
            existente.setDescripcion(datosActualizados.getDescripcion());
            existente.setMaterial(datosActualizados.getMaterial());
            existente.setImagen(datosActualizados.getImagen());
            return productoRepository.save(existente);
        });
    }

    public Producto aplicarDescuento(Long id, Double porcentaje) {
        if (porcentaje == null || porcentaje < 0 || porcentaje > 90) {
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 90");
        }
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));
        double nuevoPrecio = Math.round(producto.getPrecio() * (1 - (porcentaje / 100.0)));
        producto.setPrecio(nuevoPrecio);
        return productoRepository.save(producto);
    }

    public boolean eliminar(Long id) {
        if (!productoRepository.existsById(id)) {
            return false;
        }
        productoRepository.deleteById(id);
        return true;
    }
}