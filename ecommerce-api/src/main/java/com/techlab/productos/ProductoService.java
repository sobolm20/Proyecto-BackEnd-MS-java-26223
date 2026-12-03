package com.techlab.productos;

import com.techlab.excepciones.DatosInvalidosException;
import com.techlab.excepciones.OperacionNoPermitidaException;
import com.techlab.excepciones.RecursoNoEncontradoException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

/** Lógica de negocio de productos. La usan tanto la API como el menú de consola. */
@Service
@Validated
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository repositorio;

    public ProductoService(ProductoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<ProductoResponse> listar(String nombre) {
        ArrayList<Producto> productos = new ArrayList<>(
                nombre == null || nombre.isBlank()
                        ? repositorio.findByActivoTrueOrderById()
                        : repositorio.findByActivoTrueAndNombreContainingIgnoreCaseOrderById(nombre.trim()));

        ArrayList<ProductoResponse> respuesta = new ArrayList<>();
        for (Producto producto : productos) {
            respuesta.add(ProductoResponse.desde(producto));
        }
        return respuesta;
    }

    public ProductoResponse buscar(int id) {
        return repositorio.findByIdAndActivoTrue(id)
                .map(ProductoResponse::desde)
                .orElseThrow(() -> new RecursoNoEncontradoException("un producto", id));
    }

    @Transactional
    public ProductoResponse agregar(@NotNull @Valid ProductoRequest datos) {
        Producto producto = switch (datos.tipo()) {
            case BEBIDA -> new Bebida(datos.nombre(), datos.precio(), datos.stock(), datos.volumenLitros());
            case COMIDA -> new Comida(datos.nombre(), datos.precio(), datos.stock(), datos.fechaVencimiento());
            case PRODUCTO -> {
                Producto generico = new Producto(datos.nombre(), datos.precio(), datos.stock());
                generico.actualizarAtributosEspecificos(datos.volumenLitros(), datos.fechaVencimiento());
                yield generico;
            }
        };
        return ProductoResponse.desde(repositorio.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(int id, @NotNull @Valid ProductoRequest datos) {
        Producto producto = obtenerActivoBloqueado(id);
        if (producto.getTipo() != datos.tipo()) {
            throw new OperacionNoPermitidaException("No se puede cambiar el tipo de un producto");
        }
        producto.setNombre(datos.nombre());
        producto.setPrecio(datos.precio());
        producto.setStock(datos.stock());
        producto.actualizarAtributosEspecificos(datos.volumenLitros(), datos.fechaVencimiento());
        return ProductoResponse.desde(producto);
    }

    @Transactional
    public ProductoResponse ajustarStock(int id, int ajuste) {
        if (ajuste == 0 || ajuste == Integer.MIN_VALUE) {
            throw new DatosInvalidosException("El ajuste debe ser un entero válido distinto de cero");
        }
        Producto producto = obtenerActivoBloqueado(id);
        if (ajuste > 0) {
            producto.reponerStock(ajuste);
        } else {
            producto.descontarStock(-ajuste);
        }
        return ProductoResponse.desde(producto);
    }

    @Transactional
    public void eliminar(int id) {
        obtenerActivoBloqueado(id).darDeBaja();
    }

    private Producto obtenerActivoBloqueado(int id) {
        return repositorio.buscarParaActualizar(id)
                .filter(Producto::isActivo)
                .orElseThrow(() -> new RecursoNoEncontradoException("un producto", id));
    }
}
