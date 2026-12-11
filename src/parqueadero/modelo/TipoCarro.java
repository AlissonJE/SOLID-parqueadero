package parqueadero.modelo;

public class TipoCarro implements TipoVehiculo {

    @Override
    public String getNombre() {
        return "CARRO";
    }

    @Override
    public String getEtiquetaReporte() {
        return "Carros";
    }

    @Override
    public int getCupos() {
        return 2;
    }

    @Override
    public double calcularTarifa(long horas) {
        return horas * 4000;
    }
}