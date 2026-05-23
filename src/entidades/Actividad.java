package entidades;

import java.time.LocalDate;

public abstract class Actividad {
	private LocalDate fecha;
	private Cuenta cuenta;
	private String dniUsuario;
	private boolean aprobada;
	
	public Actividad(LocalDate fecha, Cuenta cuenta, String dniUsuario, boolean aprobada) {
		this.fecha = fecha;
		this.cuenta = cuenta;
		this.dniUsuario = dniUsuario;
		this.aprobada = aprobada;
	}
	
	//getters
	public LocalDate getFecha() {
		return fecha;
	}
	public Cuenta getCuenta() {
		return cuenta;
	}
	public String getDni() {
		return dniUsuario;
	}
	public boolean isAprobada() {
		return aprobada;
	}
	
	// estado legible ppara el historial
	protected String estadoStr() {
		return aprobada ? "Aprobado" : "Rechazado";
	}
	
	
	//esto es la descripcion textual de la actividad
	public abstract String getDescripcion();

	// este toString delega en getDescrippcion para que el historial sea uniforme 
	@Override
	public String toString() {
		return getDescripcion();
	}
}
