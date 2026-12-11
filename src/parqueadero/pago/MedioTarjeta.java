package parqueadero.pago;

public class MedioTarjeta implements MedioPago {

    @Override
    public String getNombre() {
        return "TARJETA";
    }

    @Override
    public String getEtiqueta() {
        return "Tarjeta";
    }

    @Override
    public double aplicarRecargo(double valor) {
        return valor + (valor * 0.03);
    }
}