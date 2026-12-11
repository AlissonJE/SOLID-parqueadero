package parqueadero.servicio;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import parqueadero.pago.MedioPago;
import parqueadero.util.Moneda;

public class Caja {

    private final Map<String, MedioPago> mediosPago = new LinkedHashMap<>();
    private final Map<String, Double> totalesPorMedio = new LinkedHashMap<>();

    public Caja(List<MedioPago> medios) {
        for (MedioPago medio : medios) {
            mediosPago.put(medio.getNombre(), medio);
            totalesPorMedio.put(medio.getNombre(), 0.0);
        }
    }

    public MedioPago buscarMedio(String nombre) {
        return mediosPago.get(nombre);
    }

    public void registrarPago(MedioPago medio, double valor) {
        totalesPorMedio.merge(medio.getNombre(), valor, Double::sum);
    }

    public void cerrar() {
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
}