package entidades;

import java.time.LocalDate;

public class Transferencia extends Actividad {
	private Cuenta cuentaDestino;
	private String dniDestino;
	private double monto;
	private boolean esEntrante;
	
	public Transferencia(LocalDate fecha, Cuenta origen, String dniOrigen, Cuenta destino, String dniDestino, double monto, boolean esEntrante, boolean aprobada) {
		super(fecha, origen, dniOrigen, aprobada);
		this.cuentaDestino = destino;
		this.dniDestino = dniDestino;
		this.monto = monto;
		this.esEntrante = esEntrante;
	}
	
	// getters
	public Cuenta getCuentaDestino() {
		return cuentaDestino;
	}
	public String getDniDestino() {
		return dniDestino;
	}
	public double getMonto() {
		return monto;
	}
	public boolean esEntrante() {
		return esEntrante;
	}
	
	@Override
	public String getDescripcion() {
        StringBuilder sb = new StringBuilder();
        sb.append("fecha: ").append(getFecha())
          .append(" origen: ").append(getDni())
          .append(" (").append(getCuenta().getCvu()).append(")")
          .append(" destino: ").append(dniDestino)
          .append(" (").append(cuentaDestino.getCvu()).append(")")
          .append(" monto: ").append(monto)
          .append(" ").append(estadoStr());
        return sb.toString();
    }
}
