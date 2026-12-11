package parqueadero.servicio;

import parqueadero.modelo.Registro;
import parqueadero.notificacion.Notificador;
import parqueadero.repositorio.RepositorioRegistros;

public class CampanaPromocional {

    private final RepositorioRegistros repositorio;
    private final Notificador notificador;

    public CampanaPromocional(RepositorioRegistros repositorio, Notificador notificador) {
        this.repositorio = repositorio;
        this.notificador = notificador;
    }

    public void enviar(String mensaje) {
        for (Registro r : repositorio.listar()) {
            if (r.getCliente().getCorreo() != null) {
                notificador.enviar(r.getCliente().getCorreo(), "Promocion", mensaje);
            }
        }
        System.out.println();
    }
}