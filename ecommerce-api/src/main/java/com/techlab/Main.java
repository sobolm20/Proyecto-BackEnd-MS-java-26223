package com.techlab;

import com.techlab.excepciones.DatosInvalidosException;
import com.techlab.excepciones.OperacionNoPermitidaException;
import com.techlab.excepciones.RecursoNoEncontradoException;
import com.techlab.excepciones.StockInsuficienteException;
import com.techlab.pedidos.ItemRequest;
import com.techlab.pedidos.PedidoRequest;
import com.techlab.pedidos.PedidoResponse;
import com.techlab.pedidos.PedidoService;
import com.techlab.productos.ProductoRequest;
import com.techlab.productos.ProductoResponse;
import com.techlab.productos.ProductoService;
import com.techlab.productos.TipoProducto;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/** Menú de consola. Usa los mismos servicios y la misma base de datos que la API. */
public class Main {

    private final Scanner teclado = new Scanner(System.in);
    private final ProductoService productos;
    private final PedidoService pedidos;

    private Main(ProductoService productos, PedidoService pedidos) {
        this.productos = productos;
        this.pedidos = pedidos;
    }

    public static void main(String[] args) {
        try (ConfigurableApplicationContext contexto =
                     new SpringApplicationBuilder(EcommerceApplication.class)
                             .web(WebApplicationType.NONE)
                             .properties("logging.level.root=WARN", "spring.main.banner-mode=off")
                             .run(args)) {
            new Main(contexto.getBean(ProductoService.class), contexto.getBean(PedidoService.class))
                    .ejecutar();
        }
    }

    private void ejecutar() {
        boolean salir = false;
        while (!salir) {
            System.out.println("""

                    ===== E-COMMERCE =====
                    1. Agregar producto
                    2. Listar productos
                    3. Buscar producto por ID
                    4. Eliminar producto
                    5. Crear pedido
                    6. Listar pedidos
                    0. Salir""");
            try {
                switch (leerEntero("Opción: ")) {
                    case 1 -> agregarProducto();
                    case 2 -> productos.listar(null).forEach(this::mostrar);
                    case 3 -> mostrar(productos.buscar(leerEntero("ID: ")));
                    case 4 -> {
                        productos.eliminar(leerEntero("ID: "));
                        System.out.println("Producto eliminado.");
                    }
                    case 5 -> crearPedido();
                    case 6 -> pedidos.listar().forEach(this::mostrar);
                    case 0 -> salir = true;
                    default -> System.out.println("Opción inexistente.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: tenés que ingresar un número válido.");
            } catch (DateTimeParseException e) {
                System.out.println("Error: la fecha debe tener el formato AAAA-MM-DD.");
            } catch (StockInsuficienteException | RecursoNoEncontradoException
                     | DatosInvalidosException | OperacionNoPermitidaException
                     | ConstraintViolationException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (NoSuchElementException e) {
                salir = true; // se cerró la entrada (Ctrl+D / Ctrl+Z)
            }
        }
    }

    private void agregarProducto() {
        System.out.println("Tipo: 1. Producto  2. Bebida  3. Comida");
        int opcion = leerEntero("Tipo: ");
        if (opcion < 1 || opcion > 3) {
            System.out.println("Tipo inexistente.");
            return;
        }
        TipoProducto tipo = TipoProducto.values()[opcion - 1];
        String nombre = leerTexto("Nombre: ");
        double precio = Double.parseDouble(leerTexto("Precio: ").replace(',', '.'));
        int stock = leerEntero("Stock: ");

        Double volumen = null;
        LocalDate vencimiento = null;
        if (tipo == TipoProducto.BEBIDA) {
            volumen = Double.parseDouble(leerTexto("Volumen en litros: ").replace(',', '.'));
        } else if (tipo == TipoProducto.COMIDA) {
            vencimiento = LocalDate.parse(leerTexto("Vencimiento (AAAA-MM-DD): "));
        }
        mostrar(productos.agregar(
                new ProductoRequest(tipo, nombre, precio, stock, volumen, vencimiento)));
    }

    private void crearPedido() {
        String cliente = leerTexto("Cliente: ");
        Map<Integer, Integer> carrito = new LinkedHashMap<>();
        int id = leerEntero("ID de producto (0 para terminar): ");
        while (id != 0) {
            int cantidad = leerEntero("Cantidad: ");
            if (id > 0 && cantidad > 0 && cantidad <= Integer.MAX_VALUE - carrito.getOrDefault(id, 0)) {
                carrito.merge(id, cantidad, Integer::sum);
            } else {
                System.out.println("El ID y la cantidad deben ser positivos y válidos.");
            }
            id = leerEntero("ID de producto (0 para terminar): ");
        }
        List<ItemRequest> items = new ArrayList<>();
        carrito.forEach((productoId, cantidad) -> items.add(new ItemRequest(productoId, cantidad)));
        mostrar(pedidos.crear(new PedidoRequest(cliente, items)));
    }

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return teclado.nextLine().trim();
    }

    private int leerEntero(String mensaje) {
        return Integer.parseInt(leerTexto(mensaje));
    }

    private void mostrar(ProductoResponse p) {
        System.out.printf("#%d [%s] %s - $%.2f - stock: %d%n",
                p.id(), p.tipo(), p.descripcion(), p.precio(), p.stock());
    }

    private void mostrar(PedidoResponse p) {
        System.out.printf("Pedido #%d - %s - %s - total: $%.2f%n",
                p.id(), p.cliente(), p.estado(), p.total());
        p.lineas().forEach(l -> System.out.printf("   %d x %s = $%.2f%n",
                l.cantidad(), l.nombreProducto(), l.subtotal()));
    }
}
