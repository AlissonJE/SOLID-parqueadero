package parqueadero.modelo;

public class ClienteEstudiante extends Cliente {

    public ClienteEstudiante(String nombre, String correo) {
        super(nombre, correo);
    }

    @Override
    public double aplicarDescuento(double valor) {
        return valor - (valor * 0.10);
    }
}