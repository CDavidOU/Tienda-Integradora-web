package com.tienda.servicioprincipal.repository;

import com.tienda.servicioprincipal.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}