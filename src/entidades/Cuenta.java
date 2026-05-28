package entidades;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public abstract class Cuenta {
	private String cvu;
	private String alias;
	private double saldo;
	private double saldoInvertido;
	private List<Actividad> actividades;
	
	public Cuenta(String cvu, String alias, double saldo) {
		this.cvu = cvu;
		this.alias = alias;
		this.saldo = saldo;
		this.saldoInvertido = 0;
		this.actividades = new ArrayList<>();
	}
	
	public String getCvu() {
		return cvu;
	}
	public String getAlias() {
		return alias;
	}
	public double getSaldo() {
		return saldo;
	} 
	public double getSaldoInvertido() {
		return saldoInvertido;
	}
	
	// este metodo retorna saldo dispponible + saldo invertido
	public double getSaldoTotal() {
		return saldo + saldoInvertido;
	} 
	
	/*
	 deposiita un monto en la cuenta, genera error si monto <= 0, y las subclases 
	 pueden agregar restriccciones adicionales (ej: saldo máximo)
	 */
	public void depositar(double monto) {
		if(monto <= 0) {
			throw new IllegalArgumentException("El monto a depositar debe ser mayor a 0");
		}
		saldo += monto;
	}
	
	/*
	 esto extrae un monto de la cuenta, genera error si monto <= 0 o 
	 saldo disponible < monto, y las subclases pueden agregar restricciones adicionales
	 (ej: saldo mínimo)
	 */
	public void extraer(double monto) {
		if(monto <= 0) {
			throw new IllegalArgumentException("El monto a extraer debe ser mayor a 0");
		}
		if(monto > saldo) {
			throw new IllegalStateException("Saldo insuficiente. Disponible: " + saldo);
		}
		saldo -= monto;
	}
	
	public void transferirA(Cuenta destino, double monto) {
		extraer(monto); // este puede lanzar excepción si saldo es insuficiente
		destino.depositarInterno(monto);
	}
	
	/*
	 este deposita internamente sin pasar por las validacionesd de la subclase (se usa 
	 para recibir transferencias entrantes, donde el límite de saldo no aplica de la 
	 misma forma)
	 */
	protected void depositarInterno(double monto) {
		if(saldo + monto > limiteMaximoSaldo()) {
			throw new IllegalStateException("El deposito supera el saldo máximo permitido para esta cuenta(" + limiteMaximoSaldo() + ")");
		}
		saldo += monto;
	}
	
	
	 //limite máximo de saldo para esta cuenta, por defecto sin límite (Double.MAX_VALUE).
	protected double limiteMaximoSaldo() {
		return Double.MAX_VALUE;
	}
	
	/* realiza una ivnesion desde esta cuenta, descuenta monto del saldo disponible
	 y lo suma a saldoInvertido, y genera error si puedeInvertir() retorna false
	 */
	public void invertir(Inversion inversion) {
		if(!puedeInvertir(inversion)) {
	        throw new IllegalArgumentException("Esta cuenta no puede realizar este tipo de inversión");
	    }
	   
	    if(inversion.getMonto() > saldo) {
	        throw new IllegalStateException("Saldo disponible insuficiente para invertir.");
	    }
	    
	    // Movemos la plata de saldo a saldoInvertido directamente
	    saldo -= inversion.getMonto();
	    saldoInvertido += inversion.getMonto();
	}
	
	public void liquidarInversion(Inversion inversion) {
		double resultado = calcularResultadoInversion(inversion);
		saldoInvertido -= inversion.getMonto();
		saldo += inversion.getMonto() + resultado;
	}
	
	// idnica si esta cuenta puede realizar el tipod e inversión dado
	public abstract boolean puedeInvertir(Inversion inversion);
	
	// calcula el resultado de una inversión considerando el tipo de cuenta
	public double calcularResultadoInversion(Inversion inversion) {
		return inversion.calcularResultado();
	}
	
	// HISTORIAL DE ACTIVIDADES
	
	public void registrarActividad(Actividad actividad) {
		actividades.add(actividad);
	}
	
	public List<Actividad> getActividades(){
		List<Actividad> copia = new ArrayList<>();
		Iterator<Actividad> it = actividades.iterator();
		while(it.hasNext()) {
			copia.add(it.next());
		}
		return copia;
	}
	
	// cantidad de actividades registradas
	public int cantidadActividades() {
		return actividades.size();
	}
	
	// nombre del tipo para listados 
	public abstract String tipoCuenta();
	
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
        sb.append(tipoCuenta()).append(": ").append(alias)
          .append(" (").append(cvu).append(")")
          .append(" | Saldo: $").append(String.format("%.2f", saldo))
          .append(" | Invertido: $").append(String.format("%.2f", saldoInvertido));
        return sb.toString();
	} 
	
}
