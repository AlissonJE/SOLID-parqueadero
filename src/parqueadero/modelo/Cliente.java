package parqueadero.modelo;

import parqueadero.util.Moneda;

public class Cliente {

    private final String nombre;
    private final String correo;
    private double totalPagado;

    public Cliente(String nombre, String correo) {
        this.nombre = nombre;
        this.correo = correo;
    }

    public double aplicarDescuento(double valor) {
        return valor;
    }

    public String textoValor(double valor) {
        return Moneda.formatear(valor);
    }

    public void pagar(double valor) {
        totalPagado = totalPagado + valor;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public double getTotalPagado() {
        return totalPagado;
    }
}