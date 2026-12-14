public class LineaProducto {
    private Producto producto;
    private int cantidad;
    private double precioUnitario; // se guarda al crear la línea: si el precio del producto cambia, los recibos viejos no cambian
    public LineaProducto(Producto producto, int cantidad){
        this.producto = producto;
        if(cantidad > 0){this.cantidad = cantidad;}
        else{System.out.println("Cantidad inválida");}
        this.precioUnitario = producto.getPrecioVenta();
    }
    public Producto getProducto(){return producto;}
    public int getCantidad(){return cantidad;}
    public double getPrecioUnitario(){return precioUnitario;}

    public double calcularSubtotal(){
        return precioUnitario * cantidad;
    }
    // lo usa el cierre del día para calcular la utilidad bruta
    public double calcularCostoCompra(){
        return producto.getCostoCompra() * cantidad;
    }
    @Override
    public String toString(){
        return producto.getNombre() + " x" + cantidad + " (" + precioUnitario + " c/u) = " + calcularSubtotal();
    }
}
