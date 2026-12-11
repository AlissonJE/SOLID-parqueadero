package parqueadero.modelo;

public class TipoCamioneta implements TipoVehiculo {

    @Override
    public String getNombre() {
        return "CAMIONETA";
    }

    @Override
    public String getEtiquetaReporte() {
        return "Camionetas";
    }

    @Override
    public int getCupos() {
        return 1;
    }

    @Override
    public double calcularTarifa(long horas) {
        return horas * 5000;
    }
}