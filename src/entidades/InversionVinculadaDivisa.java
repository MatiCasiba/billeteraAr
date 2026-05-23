package entidades;

import java.time.LocalDate;

public class InversionVinculadaDivisa extends Inversion{
	private String divisa;
	private double tasaSobreDivisa;
	private double montoDivisas; // equivalente en divisa al constituirse
	
	//constructor
	public InversionVinculadaDivisa(int id, LocalDate fechaConstitucion, int plazo, double montoPesos, String divisa, double tasaSobreDivisisa, Cuenta cuenta, String dniUsuario, double tasaSobreDivisa) {
		super(id, fechaConstitucion, plazo, montoPesos, cuenta, dniUsuario);
		this.divisa = divisa;
		this.tasaSobreDivisa = tasaSobreDivisa;
		// convertimos a divisas al momento de constitución usando la cotizacion actual
		this.montoDivisas = montoPesos / Utilitarios.consultarCotizacion(divisa);
	}
	
	//getters
	public String getDivisa() {
		return divisa;
	}
	public double getTasaSobreDivisa() {
		return tasaSobreDivisa;
	}
	public double getMontoDivisas() {
		return montoDivisas;
	}
	
	@Override
	public double calcularRentabilidad() {
		double cotizacionActual = Utilitarios.consultarCotizacion(divisa);
		double interesesEnDivisa = montoDivisas * (tasaSobreDivisa/356.0) * diasTranscurridos();
		double totalEnPesos = (montoDivisas + interesesEnDivisa) * cotizacionActual;
		return totalEnPesos - getMontoDivisas(); // la gananccia neta respecto al monto original en pesos
	}
	
	@Override
	public boolean esPrecancelable() {
		return true;
	}
	
	@Override
	public String tipoInversion() {
		return "Vinculada a divisa (" + divisa + ")";
	}
}
