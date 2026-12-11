package parqueadero.modelo;

public class ClienteMensualidad extends Cliente {

    public ClienteMensualidad(String nombre, String correo) {
        super(nombre, correo);
    }

    @Override
    public double aplicarDescuento(double valor) {
        return 0;
    }

    @Override
    public String textoValor(double valor) {
        return "Mensualidad";
    }
}