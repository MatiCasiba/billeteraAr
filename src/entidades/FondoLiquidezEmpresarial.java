package entidades;

import java.time.LocalDate;

public class FondoLiquidezEmpresarial extends Inversion {
	public static double MONTO_MINIMO = 20000000.0;
	public static double TASA = 0.08;
	public static String ACTIVO = "FLE";
	
	public FondoLiquidezEmpresarial(int id, LocalDate fechaConstitucion, int plazo, double monto, Cuenta cuenta, String dniUsuario) {
		super(id, fechaConstitucion, plazo, monto, cuenta, dniUsuario);
	}
	
	/*
	 la rentabilidad del FLE:
	 monto * tasa * cotizacion fle * dias transcurridos / 365
	 la cotizacion del activo fle se consulta a Utilitarios, esto permite que varíe en
	 el tiempo 
	 */
	
	@Override
	public double calcularRentabilidad() {
		double cotizacionFle = Utilitarios.consultarCotizacion(ACTIVO);
		return getMonto() * TASA * cotizacionFle * diasTranscurridos() / 365.0;
	}
	
	// el fondo de liquiedz no es precancelable
	@Override
	public boolean esPrecancelable() {
		return false;
	}
	
	@Override
	public void cancelar() {
		throw new IllegalArgumentException("El Fondo de Liquidez Empresarial no es precanelable");
	}
	
	@Override
	public String tipoInversion() {
		return "Fondo de Liquidez Empresarial";
	}
}
