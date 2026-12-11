package parqueadero.modelo;

public class Vehiculo {

    private final String identificador;
    private final TipoVehiculo tipo;

    public Vehiculo(String identificador, TipoVehiculo tipo) {
        this.identificador = identificador;
        this.tipo = tipo;
    }

    public String getIdentificador() {
        return identificador;
    }

    public TipoVehiculo getTipo() {
        return tipo;
    }
}