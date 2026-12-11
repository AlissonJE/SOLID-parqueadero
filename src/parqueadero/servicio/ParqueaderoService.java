package parqueadero.servicio;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.Notificador;
import parqueadero.pago.MedioPago;
import parqueadero.repositorio.RepositorioRegistros;
import parqueadero.roles.OperacionesAdministracion;
import parqueadero.roles.OperacionesTaquilla;
import parqueadero.util.Moneda;

public class ParqueaderoService implements OperacionesTaquilla, OperacionesAdministracion {

    private final RepositorioRegistros repositorio;
    private final Notificador notificador;
    private final List<TipoVehiculo> tiposVehiculo;

    private final Map<String, MedioPago> mediosPago = new LinkedHashMap<>();
    private final Map<String, Double> totalesPorMedio = new LinkedHashMap<>();

    public ParqueaderoService(RepositorioRegistros repositorio, Notificador notificador,
            List<TipoVehiculo> tiposVehiculo, List<MedioPago> medios) {
        this.repositorio = repositorio;
        this.notificador = notificador;
        this.tiposVehiculo = tiposVehiculo;
        for (MedioPago medio : medios) {
            mediosPago.put(medio.getNombre(), medio);
            totalesPorMedio.put(medio.getNombre(), 0.0);
        }
    }

    @Override
    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        String identificador = vehiculo.getIdentificador();
        TipoVehiculo tipo = vehiculo.getTipo();

        if (repositorio.contarActivosPorTipo(tipo.getNombre()) >= tipo.getCupos()) {
            System.out.println("No hay cupo para " + tipo.getNombre() + " (" + identificador + ")");
            System.out.println();
            return;
        }

        repositorio.guardar(new Registro(vehiculo, cliente, hora));

        System.out.println("==============================");
        System.out.println("     PARQUEADERO EL PARQUE");
        System.out.println("      TIQUETE DE ENTRADA");
        System.out.println("==============================");
        System.out.println("Vehiculo: " + tipo.getNombre() + " " + identificador);
        System.out.println("Cliente:  " + cliente.getNombre());
        System.out.println("Entrada:  " + hora.toLocalTime());
        System.out.println("==============================");
        System.out.println();
    }

    @Override
    public void registrarSalida(String identificador, LocalDateTime hora, String medioPago) {
        Registro registro = repositorio.buscarActivo(identificador);
        if (registro == null) {
            System.out.println("No se encontro el vehiculo " + identificador);
            System.out.println();
            return;
        }

        long minutos = Duration.between(registro.getHoraEntrada(), hora).toMinutes();
        long horas = minutos / 60;
        if (minutos % 60 != 0) {
            horas = horas + 1;
        }

        double valor = registro.getVehiculo().getTipo().calcularTarifa(horas);
        valor = registro.getCliente().aplicarDescuento(valor);

        MedioPago medio = mediosPago.get(medioPago);
        if (medio == null) {
            System.out.println("Medio de pago no valido: " + medioPago);
            System.out.println();
            return;
        }
        valor = medio.aplicarRecargo(valor);
        String referencia = medio.generarReferencia();
        totalesPorMedio.merge(medioPago, valor, Double::sum);

        registro.getCliente().pagar(valor);
        registro.registrarSalida(hora, valor, medioPago);

        System.out.println("==============================");
        System.out.println("     PARQUEADERO EL PARQUE");
        System.out.println("      TIQUETE DE SALIDA");
        System.out.println("==============================");
        System.out.println("Vehiculo: " + registro.getNombreTipo() + " " + registro.getIdentificador());
        System.out.println("Cliente:  " + registro.getCliente().getNombre());
        System.out.println("Entrada:  " + registro.getHoraEntrada().toLocalTime());
        System.out.println("Salida:   " + hora.toLocalTime());
        System.out.println("Tiempo:   " + horas + " h");
        System.out.println("Valor:    " + registro.getCliente().textoValor(valor));
        System.out.println("Pago:     " + medioPago);
        if (!referencia.equals("")) {
            System.out.println("Ref.:     " + referencia);
        }
        System.out.println("==============================");

        if (registro.getCliente().getCorreo() != null) {
            notificador.enviar(registro.getCliente().getCorreo(), "Salida registrada",
                    "Su vehiculo " + registro.getIdentificador() + " salio a las " + hora.toLocalTime() + ".");
        }
        System.out.println();
    }

    @Override
    public void cerrarCaja() {
        double total = 0;
        System.out.println("======= CIERRE DE CAJA =======");
        for (MedioPago medio : mediosPago.values()) {
            double subtotal = totalesPorMedio.get(medio.getNombre());
            total = total + subtotal;
            System.out.println(String.format("%-9s %s", medio.getEtiqueta() + ":", Moneda.formatear(subtotal)));
        }
        System.out.println(String.format("%-9s %s", "Total:", Moneda.formatear(total)));
        System.out.println("==============================");
        System.out.println();
        totalesPorMedio.replaceAll((nombre, valor) -> 0.0);
    }

    @Override
    public void generarReporteMensual() {
        double ingresos = 0;
        for (Registro r : repositorio.listar()) {
            if (!r.isActivo()) {
                ingresos = ingresos + r.getValor();
            }
        }
        System.out.println("====== REPORTE MENSUAL =======");
        for (TipoVehiculo tipo : tiposVehiculo) {
            int cantidad = 0;
            for (Registro r : repositorio.listar()) {
                if (r.getNombreTipo().equals(tipo.getNombre())) {
                    cantidad++;
                }
            }
            System.out.println(String.format("%-11s %d", tipo.getEtiquetaReporte() + ":", cantidad));
        }
        System.out.println(String.format("%-11s %s", "Ingresos:", Moneda.formatear(ingresos)));
        System.out.println("==============================");
        System.out.println();
    }

    @Override
    public void enviarCorreoPromocional(String mensaje) {
        for (Registro r : repositorio.listar()) {
            if (r.getCliente().getCorreo() != null) {
                notificador.enviar(r.getCliente().getCorreo(), "Promocion", mensaje);
            }
        }
        System.out.println();
    }
}