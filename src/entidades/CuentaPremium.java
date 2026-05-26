package entidades;

public class CuentaPremium extends Cuenta{
	public static double MONTO_MINIMO = 500000.0;
	
	public CuentaPremium(String cvu, String alias, double saldoInicial) {
		super(cvu, alias, saldoInicial);
	}
	
	// este sobrescribe extraer para respetar el monto mínimo, genera error si saldo - monto < MONTO_MINIMO
	@Override
	public void extraer(double monto) {
		if(monto <= 0) {
			throw new IllegalArgumentException("El monto a extraer debe ser mayor a 0");
		}
		if(getSaldo() - monto < MONTO_MINIMO) {
			throw new IllegalStateException("La extracción dejaría el saldo por debajo del mínimo requerido ($500.000)");
		}
		super.extraer(monto);
	}
	
	// cuenta premium no puede invertir en FondoLiquiedezEmpresarial
	@Override
	public boolean puedeInvertir(Inversion inversion) {
		return !(inversion instanceof FondoLiquidezEmpresarial);
	}
	
	
	// este método aplica comisión reducida: descuenta un 10% de la rentabilidad
	@Override
	public double calcularResultadoInversion(Inversion inversion) {
		double resultado = inversion.calccularResultado();
		return resultado * 0.90; // 10% de descuento en comisiones
	}
	
	@Override
	public String tipoCuenta() {
		return "Premium";
	}
}
