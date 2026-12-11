package parqueadero.servicio;

import parqueadero.modelo.Registro;

public class ImpresorConsola implements Impresor {

    @Override
    public void imprimirEntrada(Registro registro) {
        System.out.println("==============================");
        System.out.println("     PARQUEADERO EL PARQUE");
        System.out.println("      TIQUETE DE ENTRADA");
        System.out.println("==============================");
        System.out.println("Vehiculo: " + registro.getNombreTipo() + " " + registro.getIdentificador());
        System.out.println("Cliente:  " + registro.getCliente().getNombre());
        System.out.println("Entrada:  " + registro.getHoraEntrada().toLocalTime());
        System.out.println("==============================");
        System.out.println();
    }

    @Override
    public void imprimirSalida(Registro registro) {
        System.out.println("==============================");
        System.out.println("     PARQUEADERO EL PARQUE");
        System.out.println("      TIQUETE DE SALIDA");
        System.out.println("==============================");
        System.out.println("Vehiculo: " + registro.getNombreTipo() + " " + registro.getIdentificador());
        System.out.println("Cliente:  " + registro.getCliente().getNombre());
        System.out.println("Entrada:  " + registro.getHoraEntrada().toLocalTime());
        System.out.println("Salida:   " + registro.getHoraSalida().toLocalTime());
        System.out.println("Tiempo:   " + registro.getHorasCobradas() + " h");
        System.out.println("Valor:    " + registro.getCliente().textoValor(registro.getValor()));
        System.out.println("Pago:     " + registro.getMedioPago());
        if (!registro.getReferencia().equals("")) {
            System.out.println("Ref.:     " + registro.getReferencia());
        }
        System.out.println("==============================");
    }

    @Override
    public void imprimirAviso(String mensaje) {
        System.out.println(mensaje);
        System.out.println();
    }

    @Override
    public void imprimirSeparador() {
        System.out.println();
    }
}