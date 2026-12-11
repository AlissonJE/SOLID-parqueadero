package parqueadero.pago;

public interface MedioPago {

    String getNombre();

    String getEtiqueta();

    default double aplicarRecargo(double valor) {
        return valor;
    }

    default String generarReferencia() {
        return "";
    }
}