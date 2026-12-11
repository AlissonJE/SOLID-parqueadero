package parqueadero.servicio;

import parqueadero.modelo.Registro;

public interface Impresor {

    void imprimirEntrada(Registro registro);

    void imprimirSalida(Registro registro);

    void imprimirAviso(String mensaje);

    void imprimirSeparador();
}