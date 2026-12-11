package parqueadero.pago;

public class MedioEfectivo implements MedioPago {

    @Override
    public String getNombre() {
        return "EFECTIVO";
    }

    @Override
    public String getEtiqueta() {
        return "Efectivo";
    }
}