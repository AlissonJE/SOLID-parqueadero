package parqueadero.modelo;

public class TipoBicicleta implements TipoVehiculo {

    @Override
    public String getNombre() {
        return "BICICLETA";
    }

    @Override
    public String getEtiquetaReporte() {
        return "Bicicletas";
    }

    @Override
    public int getCupos() {
        return 5;
    }

    @Override
    public double calcularTarifa(long horas) {
        return horas * 500;
    }
}