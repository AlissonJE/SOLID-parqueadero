package parqueadero.app;

import java.time.LocalDateTime;

import java.util.List;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteEstudiante;
import parqueadero.modelo.ClienteMensualidad;
import parqueadero.modelo.TipoBicicleta;
import parqueadero.modelo.TipoCamioneta;
import parqueadero.modelo.TipoCarro;
import parqueadero.modelo.TipoMoto;
import parqueadero.modelo.TipoVehiculo;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.Notificador;
import parqueadero.notificacion.NotificadorCorreo;
import parqueadero.pago.MedioDaviplata;
import parqueadero.pago.MedioEfectivo;
import parqueadero.pago.MedioNequi;
import parqueadero.pago.MedioPago;
import parqueadero.pago.MedioTarjeta;
import parqueadero.repositorio.RepositorioMemoria;
import parqueadero.repositorio.RepositorioRegistros;
import parqueadero.roles.Administrador;
import parqueadero.roles.Taquillero;
import parqueadero.servicio.Caja;
import parqueadero.servicio.CalculadoraTarifa;
import parqueadero.servicio.CampanaPromocional;
import parqueadero.servicio.ImpresorConsola;
import parqueadero.servicio.ParqueaderoService;
import parqueadero.servicio.ReporteMensual;

public class Main {

    public static void main(String[] args) {
        RepositorioRegistros repositorio = new RepositorioMemoria();
        Notificador notificador = new NotificadorCorreo();

        TipoVehiculo carro = new TipoCarro();
        TipoVehiculo moto = new TipoMoto();
        TipoVehiculo bicicleta = new TipoBicicleta();
        TipoVehiculo camioneta = new TipoCamioneta();
        List<TipoVehiculo> tipos = List.of(carro, moto, bicicleta, camioneta);

        List<MedioPago> medios = List.of(new MedioEfectivo(), new MedioTarjeta(), new MedioNequi(),
                new MedioDaviplata());

        Caja caja = new Caja(medios);
        ParqueaderoService servicio = new ParqueaderoService(
                repositorio, notificador, new CalculadoraTarifa(), caja, new ImpresorConsola());
        Taquillero taquillero = new Taquillero("Pedro", servicio);
        Administrador administrador = new Administrador("Laura", caja,
                new ReporteMensual(repositorio, tipos), new CampanaPromocional(repositorio, notificador));

        Cliente ana = new Cliente("Ana Gomez", "ana@correo.com");
        Cliente luis = new ClienteEstudiante("Luis Rios", null);
        Cliente marta = new ClienteMensualidad("Marta Lopez", "marta@correo.com");
        Cliente jorge = new Cliente("Jorge Perez", null);

        taquillero.registrarEntrada(new Vehiculo("ABC123", carro), ana, LocalDateTime.of(2026, 11, 27, 8, 0));
        taquillero.registrarEntrada(new Vehiculo("XYZ98F", moto), luis, LocalDateTime.of(2026, 11, 27, 8, 15));
        taquillero.registrarEntrada(new Vehiculo("B-07", bicicleta), luis, LocalDateTime.of(2026, 11, 27, 8, 30));
        taquillero.registrarEntrada(new Vehiculo("DEF456", carro), marta, LocalDateTime.of(2026, 11, 27, 9, 0));
        taquillero.registrarEntrada(new Vehiculo("GHI789", carro), jorge, LocalDateTime.of(2026, 11, 27, 9, 10));

        taquillero.registrarSalida("ABC123", LocalDateTime.of(2026, 11, 27, 10, 20), "EFECTIVO");
        taquillero.registrarSalida("XYZ98F", LocalDateTime.of(2026, 11, 27, 9, 0), "NEQUI");
        taquillero.registrarSalida("B-07", LocalDateTime.of(2026, 11, 27, 12, 0), "TARJETA");
        taquillero.registrarSalida("DEF456", LocalDateTime.of(2026, 11, 27, 17, 0), "EFECTIVO");
        taquillero.registrarSalida("ZZZ000", LocalDateTime.of(2026, 11, 27, 17, 5), "EFECTIVO");

        taquillero.registrarEntrada(new Vehiculo("JKL321", camioneta), jorge, LocalDateTime.of(2026, 11, 27, 13, 0));
        taquillero.registrarSalida("JKL321", LocalDateTime.of(2026, 11, 27, 15, 30), "DAVIPLATA");

        administrador.cerrarCaja();
        administrador.generarReporteMensual();
        administrador.enviarCorreoPromocional("Este fin de semana la primera hora es gratis.");
    }
}