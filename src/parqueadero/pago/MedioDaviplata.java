package parqueadero.pago;

public class MedioDaviplata implements MedioPago {

    private int consecutivo = 2001;

    @Override
    public String getNombre() {
        return "DAVIPLATA";
    }

    @Override
    public String getEtiqueta() {
        return "Daviplata";
    }

    @Override
    public String generarReferencia() {
        return "DAVIPLATA-" + consecutivo++;
    }
}