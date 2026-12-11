package parqueadero.modelo;

public class Bicicleta extends Vehiculo {

    public Bicicleta(String identificador) {
        super(identificador, new TipoBicicleta());
    }
}