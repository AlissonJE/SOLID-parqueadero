package parqueadero.servicio;

import java.util.List;

import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;
import parqueadero.repositorio.RepositorioRegistros;
import parqueadero.util.Moneda;

public class ReporteMensual {

    private final RepositorioRegistros repositorio;
    private final List<TipoVehiculo> tiposVehiculo;

    public ReporteMensual(RepositorioRegistros repositorio, List<TipoVehiculo> tiposVehiculo) {
        this.repositorio = repositorio;
        this.tiposVehiculo = tiposVehiculo;
    }

    public void generar() {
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
}