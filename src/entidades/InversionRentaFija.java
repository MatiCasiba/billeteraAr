package entidades;

import java.time.LocalDate;
public class InversionRentaFija extends Inversion {

		private static double TASA_ANUAL = 0.20;
		
		public InversionRentaFija(int id, LocalDate fechaConstitucion, int plazo, double monto, Cuenta cuenta, String dniUsuario) {
			super(id, fechaConstitucion, plazo, monto, cuenta, dniUsuario);
		}
	@Override
	public double calcularRentabilidad() {
		return getMonto() * (TASA_ANUAL / 365.0) * diasTranscurridos();
    }

    @Override
    public boolean esPrecancelable() {
        return true;
    }

    @Override
    public String tipoInversion() {
        return "Renta Fija";
    }
}

