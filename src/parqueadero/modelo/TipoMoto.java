package parqueadero.modelo;

public class TipoMoto implements TipoVehiculo {

    @Override
    public String getNombre() {
        return "MOTO";
    }

    @Override
    public String getEtiquetaReporte() {
        return "Motos";
    }

    @Override
    public int getCupos() {
        return 3;
    }

    @Override
    public double calcularTarifa(long horas) {
        return horas * 2000;
    }
}