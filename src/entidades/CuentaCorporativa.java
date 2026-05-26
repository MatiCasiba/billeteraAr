package entidades;

import java.util.ArrayList;
import java.util.List;

public class CuentaCorporativa extends Cuenta {
	private String cuit;
	private List<String> dniAutorizados;
	
	public CuentaCorporativa(String cvu, String alias, String cuit) {
		super(cvu, alias, 0.0);
		this.cuit = cuit;
		this.dniAutorizados = new ArrayList<>();
	}
	
	public String getCuit() {
		return cuit;
	}
	public List<String> getDniAutorizados(){
		return new ArrayList<>(dniAutorizados);
	}
	
	// este método autoriza a un dni a operar en esta cuenta, genera error si dni es nulo o vacio
	public void autorizarUsuarios(String dni) {
		if(dni == null || dni.isBlank()) {
			throw new IllegalArgumentException("El DNI no puede ser nulo o vacío");
		}
		if(!dniAutorizados.contains(dni)) {
			dniAutorizados.add(dni);
		}
	}
	
	// este método indica si el dni dado está autorizado a operar en la cuenta
	public boolean estaAutorizado(String dni) {
		return dniAutorizados.contains(dni);
	}
	
	// cuentaCoprorativa puede invertir en todos los tipos
	@Override
	public boolean puedeInvertir(Inversion inversion) {
		if(inversion instanceof FondoLiquidezEmpresarial) {
			return inversion.getMonto() >= FondoLiquidezEmpresarial.MONTO_MINIMO;
		}
		return true;
	}
	
	@Override
	public String tipoCuenta() {
		return "Corporativa";
	}
}
