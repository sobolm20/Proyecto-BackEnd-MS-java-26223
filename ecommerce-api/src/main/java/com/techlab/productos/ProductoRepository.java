package com.techlab.productos;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    List<Producto> findByActivoTrueOrderById();

    List<Producto> findByActivoTrueAndNombreContainingIgnoreCaseOrderById(String nombre);

    Optional<Producto> findByIdAndActivoTrue(int id);

    /** SELECT ... FOR UPDATE: evita que dos operaciones simultáneas pisen el stock. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.id = :id")
    Optional<Producto> buscarParaActualizar(@Param("id") int id);
}
