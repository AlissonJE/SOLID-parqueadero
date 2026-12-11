package parqueadero.pago;

public class MedioNequi implements MedioPago {

    private int consecutivo = 1000;

    @Override
    public String getNombre() {
        return "NEQUI";
    }

    @Override
    public String getEtiqueta() {
        return "Nequi";
    }

    @Override
    public String generarReferencia() {
        consecutivo++;
        return "NEQUI-" + consecutivo;
    }
}