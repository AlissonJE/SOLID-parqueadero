package parqueadero.servicio;

import java.time.Duration;
import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Vehiculo;
import parqueadero.pago.MedioPago;

public class CalculadoraTarifa {

    public long calcularHorasCobradas(LocalDateTime entrada, LocalDateTime salida) {
        long minutos = Duration.between(entrada, salida).toMinutes();
        long horas = minutos / 60;
        if (minutos % 60 != 0) {
            horas = horas + 1;
        }
        return horas;
    }

    public double calcularValor(Vehiculo vehiculo, Cliente cliente, long horas, MedioPago medioPago) {
        double valor = vehiculo.getTipo().calcularTarifa(horas);
        valor = cliente.aplicarDescuento(valor);
        return medioPago.aplicarRecargo(valor);
    }
}