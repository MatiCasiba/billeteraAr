package entidades;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public abstract  class Inversion extends Actividad {
	private int id;
	private LocalDate fechaConstitucion;
	private int plazo;
	private double monto;
	private boolean precancelada;
	private boolean activa;
	
	public Inversion(int id, LocalDate fechaConstitucion, int plazo, double monto, Cuenta cuenta, String dniUsuario) {
		super(fechaConstitucion, cuenta, dniUsuario, true);
		this.id = id;
		this.fechaConstitucion = fechaConstitucion;
		this.plazo = plazo;
		this.monto = monto;
		this.precancelada = false;
		this.activa = true;
	}
	
	public int getId() {
		return id;
	} 
	public LocalDate getFechaConstitucion() {
		return fechaConstitucion;
	}
	public int getPlazo() {
		return plazo;
	}
	public double getMonto() {
		return monto;
	}
	public boolean isActiva() {
		return activa;
	}
	public boolean isPrecancelada() {
		return precancelada;
	}
	
	/*
	 dias transcurridos desde la constitucion hasta hoy
	 (o hasta el vencimiento sii ya vencio), acotados al plazo máximo de la inverión
	 */
	protected long diasTranscurridos() {
		long dias = ChronoUnit.DAYS.between(fechaConstitucion, Utilitarios.hoy());
		return Math.min(dias, plazo);
	}
	
	// calcula la rentabilidad generada hasta el momento
	public abstract double calcularRentabilidad();
	
	// va a indicar si este tipo de inversión admite precancelación
	public abstract boolean esPrecancelable();
	
	/*
	 va a calcular el resultado final de la inversion
	 - si fue precancelada -> mitad de la rentabilidad generada
	 - si vencio noramalmente -> rentabilidad completa
	 */
	public double calccularResultado() {
		double rentabilidad = calcularRentabilidad();
		return precancelada ? rentabilidad / 2.0 : rentabilidad;
	}
	
	// METODOS MODIFICADOR DE ESTADO
	
	public void cancelar() {
		if(!esPrecancelable()) {
			throw new IllegalArgumentException("Esta inversión no es precancelable");
		}
		if(!activa) {
			throw new IllegalArgumentException("La inversión ya no está activa");
		}
		this.precancelada = true;
		this.activa = false;
	}
	
	public void vencer() {
		if(!activa) {
			throw new IllegalArgumentException("La inversión ya no está activa");
		}
	}
	
	@Override
    public String getDescripcion() {
        StringBuilder sb = new StringBuilder();
        sb.append("fecha: ").append(getFecha())
          .append(" origen: ").append(getDni())
          .append(" (").append(getCuenta().getCvu()).append(")")
          .append(" desc: ").append(tipoInversion())
          .append(" monto: ").append(monto)
          .append(" plazo: ").append(plazo)
          .append(" ").append(estadoStr());
        return sb.toString();
    }
	
	public abstract String tipoInversion();

}
