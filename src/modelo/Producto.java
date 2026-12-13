package modelo;
import excepciones.DatoInvalidoException;
import excepciones.StockInsuficienteException;
public class Producto {
    public enum Tipo {
        VENTA,   // se vende al tutor y aparece en el recibo
        INSUMO   // se gasta dentro de la clínica (no se vende)
    }

    private String codigo, nombre;
    private Tipo tipo;
    private double precioVenta, costoCompra;
    private int cantidad, stockMinimo;

    public Producto(String codigo, String nombre, Tipo tipo, double precioVenta, double costoCompra, int cantidad, int stockMinimo)throws DatoInvalidoException {
        if(codigo == null || codigo.isBlank()){throw new DatoInvalidoException("El código del producto es obligatorio.");}
        if(nombre == null || nombre.isBlank()){throw new DatoInvalidoException("El nombre del producto es obligatorio.");}
        if(cantidad < 0){throw new DatoInvalidoException("La cantidad no puede ser negativa.");}
        if(stockMinimo < 0){throw new DatoInvalidoException("El stock mínimo no puede ser negativo.");}
        this.codigo = codigo;
        this.nombre = nombre;
        this.tipo = tipo;
        setPrecioVenta(precioVenta);
        setCostoCompra(costoCompra);
        this.cantidad = cantidad;
        this.stockMinimo = stockMinimo;
        
    }

    public String getCodigo(){return codigo;}
    public String getNombre(){return nombre;}
    public Tipo getTipo(){return tipo;}
    public double getPrecioVenta(){return precioVenta;}
    public double getCostoCompra(){return costoCompra;}
    public int getCantidad(){return cantidad;}
    public int getStockMinimo(){return stockMinimo;}

    public void setPrecioVenta(double precioVenta)throws DatoInvalidoException {
        if(precioVenta < 0){throw new DatoInvalidoException("El precio de venta no puede ser negativo.");}
        this.precioVenta = precioVenta;
    }
    public void setCostoCompra(double costoCompra)throws DatoInvalidoException {
        if(costoCompra < 0){throw new DatoInvalidoException("El costo de compra no puede ser negativo.");}
        this.costoCompra = costoCompra;
    }

    public boolean verificarDisponibilidad(int cantidad){
        return cantidad > 0 && this.cantidad >= cantidad;
    }
    // al reabastecer
    public void agregarCantidad(int cantidad)throws DatoInvalidoException {
        if(cantidad <= 0){throw new DatoInvalidoException("La cantidad debe ser mayor que cero.");}
        this.cantidad += cantidad;
    }
    // al vender o gastar un insumo; devuelve false si no alcanza el stock
    public boolean reducirCantidad(int cantidad)throws DatoInvalidoException, StockInsuficienteException {
        if(cantidad <= 0){throw new DatoInvalidoException("La cantidad debe ser mayor que cero.");}
        if(!verificarDisponibilidad(cantidad)){
            throw new StockInsuficienteException("Stock insuficiente de " + nombre + ". Disponible: " + this.cantidad + ", solicitado: " + cantidad);
        }
        this.cantidad -= cantidad;
        return true;
    }
    public boolean verificarStockBajo(){
        return cantidad <= stockMinimo;
    }

    @Override
    public String toString(){
        return "Código: " + codigo +
                "\nNombre: " + nombre +
                "\nTipo: " + tipo +
                "\nPrecio de venta: " + precioVenta +
                "\nCosto de compra: " + costoCompra +
                "\nCantidad: " + cantidad +
                "\nStock mínimo: " + stockMinimo;
    }
}
