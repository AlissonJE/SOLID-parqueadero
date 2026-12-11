package parqueadero.modelo;

import java.time.LocalDateTime;

public class Registro {

    private final Vehiculo vehiculo;
    private final Cliente cliente;
    private final LocalDateTime horaEntrada;
    private LocalDateTime horaSalida;
    private long horasCobradas;
    private double valor;
    private String medioPago;
    private String referencia = "";
    private boolean activo = true;

    public Registro(Vehiculo vehiculo, Cliente cliente, LocalDateTime horaEntrada) {
        this.vehiculo = vehiculo;
        this.cliente = cliente;
        this.horaEntrada = horaEntrada;
    }

    public void registrarSalida(LocalDateTime horaSalida, long horasCobradas, double valor,
            String medioPago, String referencia) {
        this.horaSalida = horaSalida;
        this.horasCobradas = horasCobradas;
        this.valor = valor;
        this.medioPago = medioPago;
        this.referencia = referencia;
        this.activo = false;
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDateTime getHoraEntrada() {
        return horaEntrada;
    }

    public LocalDateTime getHoraSalida() {
        return horaSalida;
    }

    public long getHorasCobradas() {
        return horasCobradas;
    }

    public double getValor() {
        return valor;
    }

    public String getMedioPago() {
        return medioPago;
    }

    public String getReferencia() {
        return referencia;
    }

    public boolean isActivo() {
        return activo;
    }

    public String getIdentificador() {
        return vehiculo.getIdentificador();
    }

    public String getNombreTipo() {
        return vehiculo.getTipo().getNombre();
    }
}