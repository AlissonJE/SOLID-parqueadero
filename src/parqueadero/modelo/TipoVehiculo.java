package parqueadero.modelo;

public interface TipoVehiculo {

    String getNombre();

    String getEtiquetaReporte();

    int getCupos();

    double calcularTarifa(long horas);
}