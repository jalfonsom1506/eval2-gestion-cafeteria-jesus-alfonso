import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class TicketJson{

    private String cliente;
    private String camarero;
    private List<Producto> productos;
    private double total;

    public TicketJson(String cliente, String camarero, List<Producto> productos, double total){

        this.cliente = cliente;
        this.camarero = camarero;
        this.productos = productos;
        this.total = total;
    }

    public String getCliente() {
        return cliente;
    }

    public String getCamarero() {
        return camarero;
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public double getTotal() {
        return total;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public void setCamarero(String camarero) {
        this.camarero = camarero;
    }

    public void setProductos(List<Producto> productos) {
        this.productos = productos;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public static void exportarTicketJson (Ticket ticket){



        ObjectMapper mapper = new ObjectMapper();

        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        try{
            TicketJson ticketExportar = new TicketJson(
            ticket.getCliente().getNombre(),
            ticket.getCamarero().getNombre(),
            ticket.getProductos(),
            ticket.calcularTotal());

            mapper.writeValue(new File("ticket.json"), ticketExportar);
        } catch (IOException e){
            System.out.println("Error al exportar a JSON: " + e.getMessage());
        }
    }
}