package parqueadero.servicio;

import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.Notificador;
import parqueadero.pago.MedioPago;
import parqueadero.repositorio.RepositorioRegistros;
import parqueadero.roles.OperacionesTaquilla;

public class ParqueaderoService implements OperacionesTaquilla {

    private final RepositorioRegistros repositorio;
    private final Notificador notificador;
    private final CalculadoraTarifa calculadora;
    private final Caja caja;
    private final Impresor impresor;

    public ParqueaderoService(RepositorioRegistros repositorio, Notificador notificador,
            CalculadoraTarifa calculadora, Caja caja, Impresor impresor) {
        this.repositorio = repositorio;
        this.notificador = notificador;
        this.calculadora = calculadora;
        this.caja = caja;
        this.impresor = impresor;
    }

    @Override
    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        TipoVehiculo tipo = vehiculo.getTipo();

        if (repositorio.contarActivosPorTipo(tipo.getNombre()) >= tipo.getCupos()) {
            impresor.imprimirAviso("No hay cupo para " + tipo.getNombre() + " (" + vehiculo.getIdentificador() + ")");
            return;
        }

        Registro registro = new Registro(vehiculo, cliente, hora);
        repositorio.guardar(registro);
        impresor.imprimirEntrada(registro);
    }

    @Override
    public void registrarSalida(String identificador, LocalDateTime hora, String medioPago) {
        Registro registro = repositorio.buscarActivo(identificador);
        if (registro == null) {
            impresor.imprimirAviso("No se encontro el vehiculo " + identificador);
            return;
        }

        MedioPago medio = caja.buscarMedio(medioPago);
        if (medio == null) {
            impresor.imprimirAviso("Medio de pago no valido: " + medioPago);
            return;
        }

        Cliente cliente = registro.getCliente();
        long horas = calculadora.calcularHorasCobradas(registro.getHoraEntrada(), hora);
        double valor = calculadora.calcularValor(registro.getVehiculo(), cliente, horas, medio);
        String referencia = medio.generarReferencia();

        caja.registrarPago(medio, valor);
        cliente.pagar(valor);
        registro.registrarSalida(hora, horas, valor, medioPago, referencia);

        impresor.imprimirSalida(registro);
        if (cliente.getCorreo() != null) {
            notificador.enviar(cliente.getCorreo(), "Salida registrada",
                    "Su vehiculo " + registro.getIdentificador() + " salio a las " + hora.toLocalTime() + ".");
        }
        impresor.imprimirSeparador();
    }
}