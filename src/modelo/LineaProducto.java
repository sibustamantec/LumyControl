package modelo;

import excepciones.DatoInvalidoException;
public class LineaProducto implements Facturable {
    private Producto producto;
    private int cantidad;
    private double precioUnitario;
    public LineaProducto(Producto producto, int cantidad) throws DatoInvalidoException {
        if(producto == null){throw new DatoInvalidoException("El producto no puede ser nulo.");}
        this.producto = producto;
        setCantidad(cantidad);
        this.precioUnitario = producto.getPrecioVenta();
    }
    public LineaProducto(Producto producto, int cantidad, double precioUnitario) throws DatoInvalidoException {
        this(producto, cantidad);
        this.precioUnitario = precioUnitario;
    }
    public Producto getProducto(){return producto;}
    public int getCantidad(){return cantidad;}
    public double getPrecioUnitario(){return precioUnitario;}
    public void setCantidad(int cantidad) throws DatoInvalidoException {
        if(cantidad <= 0){throw new DatoInvalidoException("La cantidad debe ser mayor que cero.");}
        this.cantidad = cantidad;
    }

    public double calcularSubtotal(){
        return precioUnitario*cantidad;
    }
    public double calcularCostoCompra(){
        return producto.getCostoCompra() * cantidad;
    }

    @Override
    public String getConcepto() {
        return producto.getNombre() + " " + cantidad + " uds.";
    }
    @Override
    public double calcularImporte() {
        return calcularSubtotal();
    }

    @Override
    public String toString(){
        return producto.getNombre() + " x" + cantidad + " (" + precioUnitario + " c/u) = " + calcularSubtotal();
    }
}