package parqueadero.roles;

public class Administrador implements OperacionesAdministracion {

    private String nombre;
    private OperacionesAdministracion servicio;

    public Administrador(String nombre, OperacionesAdministracion servicio) {
        this.nombre = nombre;
        this.servicio = servicio;
    }

    @Override
    public void cerrarCaja() {
        servicio.cerrarCaja();
    }

    @Override
    public void generarReporteMensual() {
        servicio.generarReporteMensual();
    }

    @Override
    public void enviarCorreoPromocional(String mensaje) {
        servicio.enviarCorreoPromocional(mensaje);
    }
}