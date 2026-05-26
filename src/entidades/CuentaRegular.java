package entidades;

public class CuentaRegular extends Cuenta{
	public static double SALDO_MAXIMO = 5000000.0;
	
	public CuentaRegular(String cvu, String alias) {
		super(cvu, alias, 0.0);
	}
	
	// sobrescribe depositar para controlar el límite de saldo máximo, genera erro si el saldo + monto supera saldo maximo
	@Override
	public void depositar(double monto) {
		if(monto <= 0) {
			throw new IllegalArgumentException("El monto a depositar debe ser mayor a 0");
		}
		if (getSaldo() + monto > SALDO_MAXIMO) {
			throw new IllegalStateException("El depósito supera el saldo máximo de la cuenta regular ($5.000.000)");
		}
		super.depositar(monto);
	}
	
	@Override
	protected double limiteMaximoSaldo() {
		return SALDO_MAXIMO;
	}
	
	// la cuenta regular no puede invertir en FondoLiquidezEmpresarial
	@Override
	public boolean puedeInvertir(Inversion inversion) {
		return !(inversion instanceof FondoLiquidezEmpresarial);
	}
	
	@Override
	public String tipoCuenta() {
		return "Regular";
	}
}
