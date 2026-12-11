package parqueadero.roles;

import parqueadero.servicio.CampanaPromocional;
import parqueadero.servicio.Caja;
import parqueadero.servicio.ReporteMensual;

public class Administrador implements OperacionesAdministracion {

    private final String nombre;
    private final Caja caja;
    private final ReporteMensual reporte;
    private final CampanaPromocional campana;

    public Administrador(String nombre, Caja caja, ReporteMensual reporte, CampanaPromocional campana) {
        this.nombre = nombre;
        this.caja = caja;
        this.reporte = reporte;
        this.campana = campana;
    }

    @Override
    public void cerrarCaja() {
        caja.cerrar();
    }

    @Override
    public void generarReporteMensual() {
        reporte.generar();
    }

    @Override
    public void enviarCorreoPromocional(String mensaje) {
        campana.enviar(mensaje);
    }
}