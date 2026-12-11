package parqueadero.servicio;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.Notificador;
import parqueadero.repositorio.RepositorioRegistros;
import parqueadero.roles.OperacionesAdministracion;
import parqueadero.roles.OperacionesTaquilla;
import parqueadero.util.Moneda;

public class ParqueaderoService implements OperacionesTaquilla, OperacionesAdministracion {

    private final RepositorioRegistros repositorio;
    private final Notificador notificador;
    private final List<TipoVehiculo> tiposVehiculo;

    private double totalEfectivo = 0;
    private double totalTarjeta = 0;
    private double totalNequi = 0;
    private int consecutivoNequi = 1000;

    public ParqueaderoService(RepositorioRegistros repositorio, Notificador notificador,
            List<TipoVehiculo> tiposVehiculo) {
        this.repositorio = repositorio;
        this.notificador = notificador;
        this.tiposVehiculo = tiposVehiculo;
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
        }Moneda.java

        double valor = registro.getVehiculo().getTipo().calcularTarifa(horas);
        valor = registro.getCliente().aplicarDescuento(valor);

        String referencia = "";
        switch (medioPago) {
            case "EFECTIVO":
                totalEfectivo = totalEfectivo + valor;
                break;
            case "TARJETA":
                valor = valor + (valor * 0.03);
                totalTarjeta = totalTarjeta + valor;
                break;
            case "NEQUI":
                consecutivoNequi++;
                referencia = "NEQUI-" + consecutivoNequi;
                totalNequi = totalNequi + valor;
                break;
            default:
                System.out.println("Medio de pago no valido: " + medioPago);
                System.out.println();
                return;
        }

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
        double total = totalEfectivo + totalTarjeta + totalNequi;
        System.out.println("======= CIERRE DE CAJA =======");
        System.out.println("Efectivo: " + Moneda.formatear(totalEfectivo));
        System.out.println("Tarjeta:  " + Moneda.formatear(totalTarjeta));
        System.out.println("Nequi:    " + Moneda.formatear(totalNequi));
        System.out.println("Total:    " + Moneda.formatear(total));
        System.out.println("==============================");
        System.out.println();
        totalEfectivo = 0;
        totalTarjeta = 0;
        totalNequi = 0;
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