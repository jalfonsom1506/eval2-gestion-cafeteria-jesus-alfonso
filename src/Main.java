import java.sql.SQLOutput;
import java.util.*;

/**
 * Clase principal del programa.
 *
 */
public class Main {

    public static void main(String[] args) {

        Scanner teclado = new Scanner(System.in);

        // El camarero será el mismo durante esta ejecución del programa.
        Camarero camarero1 = new Camarero("Carlos", "C01");
        Camarero camarero2 = new Camarero("Sergio", "C02");
        Camarero camarero3 = new Camarero("Javier", "C03");

        Producto[] catalogo = {
                new Bebida("Café", 1.80, "Bebidas", "mediano"),
                new Comida("Bocadillo", 3.50, "Comidas", true),
                new Bebida("Zumo", 2.20, "Bebidas", "grande"),
                new Producto("Galleta", 1.00, "Postres"),
                new Comida("Croissant", 1.70, "Comidas", false)
        };
        /*
        *Punto 4. Gestión de excepciones
        *throw añadido en setPrecio() de la clase Producto.
        */
        try {
            Producto precioNegativo = new Producto("Tortilla", -6.00, "Comida");
        } catch(IllegalArgumentException e){
            System.out.println(e.getMessage());
        }

        /*
        * Punto2. Clasificacion de productos con HashMap
        */
        HashMap<String, ArrayList<Producto>> categorias = new HashMap<>();

        categorias.put("Bebidas", new ArrayList<>());
        categorias.put("Comidas", new ArrayList<>());
        categorias.put("Postres", new ArrayList<>());

        for(Producto p : catalogo){
            if(categorias.containsKey(p.getCategoria())){
                String cat = p.getCategoria();
                categorias.get(cat).add(p);
            }
        }

        for (String c : categorias.keySet()){
            System.out.println("\n--- " + c.toUpperCase() + " ---");
            for (Producto p : categorias.get(c)){
                System.out.println("* " + p.getNombre() );
            }
        }

        // Esta clase se encarga del archivo donde guardamos el historial.
        GestorTickets gestorTickets = new GestorTickets();

        /*
        *Punto 3. Cola de tickets pendientes
        */
        Queue<Ticket> ticketsPendientes = new LinkedList<>();

        Ticket ticket1 = new Ticket(new Cliente("Lucía", "656221221"), camarero2);
        ticket1.agregarProducto(catalogo[1]);
        ticket1.agregarProducto(catalogo[2]);

        Ticket ticket2 = new Ticket(new Cliente("Alvaro", "611223344"), camarero3);
        ticket2.agregarProducto(catalogo[4]);
        ticket2.agregarProducto(catalogo[0]);

        Ticket ticket3 = new Ticket(new Cliente("Sara", "689123456"), camarero1);
        ticket3.agregarProducto(catalogo[0]);
        ticket3.agregarProducto(catalogo[3]);

        ticketsPendientes.offer(ticket1);
        ticketsPendientes.offer(ticket2);
        ticketsPendientes.offer(ticket3);

        System.out.println("\nTickets pendientes en cola: " + ticketsPendientes.size());

        System.out.println("\nAtendiendo siguiente ticket: ");
        // Usaré ticketAtendido más adelante, en el Punto 5, como ejemplo
        // de exportación a JSON
        Ticket ticketAtendido = ticketsPendientes.poll();
        ticketAtendido.mostrarTicket();

        System.out.println("\nTickets pendientes en cola: " + ticketsPendientes.size());

        System.out.println("\nPróximo ticket: ");
        Ticket ticketProximo = ticketsPendientes.peek();
        ticketProximo.mostrarTicket();

        /*
        * Punto 4. Gestión de excepciones (atender un ticket con la cola vacía)
        */
        ticketsPendientes.poll();
        ticketsPendientes.poll();

        System.out.println("Intentando acceder a la cola de tickets pendientes......");

        Ticket pruebaTicketVacio = ticketsPendientes.poll();
        if (pruebaTicketVacio != null){
            System.out.println("Ticket atendido: ");
            pruebaTicketVacio.mostrarTicket();
        } else {
            System.out.println("Aviso: No hay tickets pendientes de atender en la cola");
        }

        /*
         * Punto 5. Exportación a JSON
         * OJO! He creado una clase TicketJson.java para implantar el método.
         * Aquí voy a generar un ticket para hacer la llamada al método y
         * verificar que funciona correctamente.
         */
        System.out.println("\n---- Exportando a JSON ----");
        TicketJson.exportarTicketJson(ticketAtendido);

        System.out.println("\n=== NUEVO TICKET ===");
        Cliente cliente = crearCliente(teclado);
        Ticket ticketActual = new Ticket(cliente, camarero1);



        int opcion;

        do {
            mostrarMenu(ticketActual);
            opcion = leerEntero(teclado, "Seleccione una opción: ");

            switch (opcion) {
                case 1:
                    mostrarCatalogo(catalogo);
                    break;

                case 2:
                    agregarProductoAlTicket(teclado, catalogo, ticketActual);
                    break;

                case 3:
                    ticketActual.mostrarTicket();
                    break;

                case 4:
                    aplicarDescuento(teclado, ticketActual);
                    break;

                case 5:
                    System.out.printf("Total actual del ticket: %.2f €%n",
                            ticketActual.calcularTotal());
                    break;

                case 6:
                    /*
                     * Finalizamos el ticket actual y lo guardamos en disco.
                     * Después se crea un nuevo cliente y un nuevo Ticket.
                     */
                    if (gestorTickets.guardarTicket(ticketActual)) {
                        System.out.println("Ticket nº "
                                + ticketActual.getNumeroTicket()
                                + " guardado correctamente.");

                        System.out.println("\n=== NUEVO TICKET ===");
                        cliente = crearCliente(teclado);
                        ticketActual = new Ticket(cliente, camarero1);

                        System.out.println("Nuevo ticket nº "
                                + ticketActual.getNumeroTicket()
                                + " creado.");
                    } else {
                        System.out.println("No se puede guardar un ticket vacío.");
                    }
                    break;

                case 7:
                    gestorTickets.mostrarTicketsGuardados();
                    break;

                case 0:
                    if (ticketActual.getContadorProductos() > 0) {
                        System.out.println("ATENCIÓN: el ticket actual tiene productos "
                                + "pero no se ha finalizado ni guardado.");
                    }
                    System.out.println("Gracias por utilizar Cafetería Java.");
                    break;

                default:
                    System.out.println("Opción incorrecta. Inténtelo de nuevo.");
            }

            System.out.println();

        } while (opcion != 0);

        teclado.close();
    }

    /**
     * Muestra las opciones principales e indica qué ticket está abierto.
     */
    private static void mostrarMenu(Ticket ticketActual) {
        System.out.println("================================");
        System.out.println("         CAFETERÍA JAVA");
        System.out.println("       Ticket actual: nº "
                + ticketActual.getNumeroTicket());
        System.out.println("================================");
        System.out.println("1. Ver productos disponibles");
        System.out.println("2. Añadir producto al ticket actual");
        System.out.println("3. Mostrar ticket actual");
        System.out.println("4. Aplicar descuento a un producto");
        System.out.println("5. Consultar total actual");
        System.out.println("6. Finalizar y guardar ticket");
        System.out.println("7. Ver tickets guardados");
        System.out.println("0. Salir");
        System.out.println("================================");
    }

    /**
     * Crea un cliente usando los datos introducidos por teclado.
     */
    private static Cliente crearCliente(Scanner teclado) {
        String nombre;
        String telefono;

        do {
            System.out.print("Nombre del cliente: ");
            nombre = teclado.nextLine().trim();

            if (nombre.isEmpty()) {
                System.out.println("El nombre no puede estar vacío.");
            }
        } while (nombre.isEmpty());

        System.out.print("Teléfono del cliente: ");
        telefono = teclado.nextLine().trim();

        return new Cliente(nombre, telefono);
    }

    /**
     * Recorre el array del catálogo y muestra todos los productos.
     */
    private static void mostrarCatalogo(Producto[] catalogo) {
        System.out.println("\n--- PRODUCTOS DISPONIBLES ---");

        for (int i = 0; i < catalogo.length; i++) {
            System.out.println((i + 1) + ". " + catalogo[i].mostrarInformacion());
        }
    }

    /**
     * Permite elegir un producto del catálogo y añadirlo al ticket actual.
     */
    private static void agregarProductoAlTicket(Scanner teclado,
                                                 Producto[] catalogo,
                                                 Ticket ticket) {
        mostrarCatalogo(catalogo);

        int numeroProducto = leerEntero(teclado,
                "Seleccione el número del producto que desea añadir: ");

        if (numeroProducto < 1 || numeroProducto > catalogo.length) {
            System.out.println("El producto seleccionado no existe.");
            return;
        }

        Producto productoElegido = catalogo[numeroProducto - 1];
        boolean agregado = ticket.agregarProducto(productoElegido);

        if (agregado) {
            System.out.println("Producto añadido correctamente: "
                    + productoElegido.getNombre());
        }
    }

    /**
     * Aplica un descuento a un producto para demostrar la interfaz
     * Descontable. Igual que en la versión anterior, el descuento se calcula
     * y se muestra, pero no modifica el precio original del catálogo.
     */
    private static void aplicarDescuento(Scanner teclado, Ticket ticket) {

        if (ticket.getContadorProductos() == 0) {
            System.out.println("No hay productos en el ticket.");
            return;
        }

        System.out.println("\n--- PRODUCTOS DEL TICKET ---");

        ArrayList<Producto> productos = ticket.getProductos();

        for (int i = 0; i < ticket.getContadorProductos(); i++) {
            System.out.println((i + 1) + ". " + productos.get(i).mostrarInformacion());
        }

        int numeroProducto = leerEntero(teclado,
                "Seleccione el producto al que desea aplicar el descuento: ");

        if (numeroProducto < 1 || numeroProducto > ticket.getContadorProductos()) {
            System.out.println("El producto seleccionado no existe en el ticket.");
            return;
        }

        double porcentaje = leerDouble(teclado,
                "Introduzca el porcentaje de descuento (0-100): ");

        if (porcentaje < 0 || porcentaje > 100) {
            System.out.println("El porcentaje debe estar entre 0 y 100.");
            return;
        }

        Producto producto = productos.get(numeroProducto -1);
        Descontable descontable = producto;
        double precioConDescuento = descontable.aplicarDescuento(porcentaje);

        System.out.println("\n--- DESCUENTO ---");
        System.out.println("Producto: " + producto.getNombre());
        System.out.printf("Precio original: %.2f €%n", producto.getPrecio());
        System.out.printf("Descuento aplicado: %.2f%%%n", porcentaje);
        System.out.printf("Precio con descuento: %.2f €%n", precioConDescuento);
    }

    private static int leerEntero(Scanner teclado, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = teclado.nextLine();

            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Debe introducir un número entero.");
            }
        }
    }

    private static double leerDouble(Scanner teclado, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = teclado.nextLine().replace(',', '.');

            try {
                return Double.parseDouble(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Debe introducir un número válido.");
            }
        }
    }
}