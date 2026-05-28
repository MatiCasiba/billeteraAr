package entidades;

import java.util.*;
import java.util.stream.Collectors;
public class Billetera implements IBilletera{

	private Map<String, Usuario> usuarios = new HashMap<>();
    private Map<String, Cuenta> cuentas = new HashMap<>(); // Key: CVU
    private Map<String, String> aliasACvu = new HashMap<>();
    private Map<String, String> cvuATitularDni = new HashMap<>(); 
    private Map<Integer, Inversion> inversionesActivas = new HashMap<>();
    private List<Actividad> historialGlobal = new ArrayList<>();
    private Map<String, String> nombresDeEmpresasPorCuit = new HashMap<>();
    private Map<String, List<String>> dnisAutorizadosPorCuit = new HashMap<>();

    private int contadorInversiones = 1;

    @Override
    public void registrarEmpresa(String cuit, String nombreFantasia, String telefono, String email, String nombreContacto) {
        if (nombresDeEmpresasPorCuit.containsKey(cuit)) {
            throw new IllegalArgumentException("Empresa ya registrada");
        }
        nombresDeEmpresasPorCuit.put(cuit, nombreFantasia);
        dnisAutorizadosPorCuit.put(cuit, new ArrayList<>()); // Inicializamos la lista de autorizados vacía
    }

    @Override
    public void agregarPersonaAutorizada(String cuitEmpresa, String dniAutorizado) {
        if (!dnisAutorizadosPorCuit.containsKey(cuitEmpresa)) {
            throw new IllegalArgumentException("Empresa inexistente");
        }
        
        List<String> autorizados = dnisAutorizadosPorCuit.get(cuitEmpresa);
        if (!autorizados.contains(dniAutorizado)) {
            autorizados.add(dniAutorizado);
        }
    }

    @Override
    public void registrarUsuario(String dni, String nombre, String telefono, String email) {
        if (usuarios.containsKey(dni)) throw new IllegalArgumentException("Usuario ya registrado");
        usuarios.put(dni, new Usuario(dni, nombre, telefono, email));
    }

    @Override
    public String crearCuentaRegular(String dniUsuario, String alias) {
        return registrarNuevaCuenta(dniUsuario, alias, new CuentaRegular(Utilitarios.generarSiguienteCvu(), alias));
    }

    @Override
    public String crearCuentaPremium(String dniUsuario, String alias, double depositoInicial) {
        if (depositoInicial < CuentaPremium.MONTO_MINIMO) {
            throw new IllegalArgumentException("El deposito inicial no alcanza el minimo para Premium");
        }
        return registrarNuevaCuenta(dniUsuario, alias, new CuentaPremium(Utilitarios.generarSiguienteCvu(), alias, depositoInicial));
    }

    @Override
    public String crearCuentaCorporativa(String dniUsuario, String alias, String cuitEmpresa) {
        List<String> autorizados = dnisAutorizadosPorCuit.get(cuitEmpresa);
        
        if (autorizados == null || !autorizados.contains(dniUsuario)) {
            throw new IllegalArgumentException("Empresa inexistente o usuario no autorizado");
        }
        return registrarNuevaCuenta(dniUsuario, alias, new CuentaCorporativa(Utilitarios.generarSiguienteCvu(), alias, cuitEmpresa));
    }

    private String registrarNuevaCuenta(String dniUsuario, String alias, Cuenta nuevaCuenta) {
        if (!usuarios.containsKey(dniUsuario)) throw new IllegalArgumentException("Usuario no existe");
        if (aliasACvu.containsKey(alias)) throw new IllegalArgumentException("El alias ya existe");

        String cvu = nuevaCuenta.getCvu();
        cuentas.put(cvu, nuevaCuenta);
        aliasACvu.put(alias, cvu);
        cvuATitularDni.put(cvu, dniUsuario);
        
        // Vinculamos usando el método refactorizado de Usuario
        usuarios.get(dniUsuario).vincularCuenta(cvu);
        
        return cvu;
    }

    @Override
    public List<String> obtenerCuentas(String dniUsuario) {
        if (!usuarios.containsKey(dniUsuario)) throw new IllegalArgumentException("Usuario no existe");
        
        List<String> listado = new ArrayList<>();
        // Uso de foreach exigido por la consigna 
        for (String cvu : usuarios.get(dniUsuario).getCvusCuentas()) {
            Cuenta c = cuentas.get(cvu);
            listado.add(String.format("%s: %s (%s)", c.tipoCuenta(), c.getAlias(), c.getCvu()));
        }
        return listado;
    }

    @Override
    public double obtenerSaldoDisponible(String cvu) {
        if (!cuentas.containsKey(cvu)) throw new IllegalArgumentException("Cuenta inexistente");
        return cuentas.get(cvu).getSaldo();
    }

    @Override
    public void realizarTransferencia(String cvuOrigen, String cvuDestino, double monto) {
        Cuenta origen = cuentas.get(cvuOrigen);
        Cuenta destino = cuentas.get(cvuDestino);
        if (origen == null || destino == null) throw new IllegalArgumentException("Una de las cuentas no existe");

        String dniOrigen = cvuATitularDni.get(cvuOrigen);
        String dniDestino = cvuATitularDni.get(cvuDestino);

        origen.transferirA(destino, monto); // lanza error automáticamente si no hay fondos

        Transferencia tSalida = new Transferencia(Utilitarios.hoy(), origen, dniOrigen, destino, dniDestino, monto, false, true);
        Transferencia tEntrada = new Transferencia(Utilitarios.hoy(), destino, dniDestino, origen, dniOrigen, monto, true, true);
        
        origen.registrarActividad(tSalida);
        destino.registrarActividad(tEntrada);
        historialGlobal.add(tSalida);
    }

    @Override
    public int realizarInversionRentaFija(String dni, String cvu, double monto, int plazoDias) {
        Cuenta c = cuentas.get(cvu);
        Inversion inv = new InversionRentaFija(contadorInversiones++, Utilitarios.hoy(), plazoDias, monto, c, dni);
        return procesarInversion(dni, c, inv);
    }

    @Override
    public int realizarInversionDivisa(String dni, String cvu, double monto, int plazoDias, String divisa, double tasa) {
        Cuenta c = cuentas.get(cvu);
        Inversion inv = new InversionVinculadaDivisa(contadorInversiones++, Utilitarios.hoy(), plazoDias, monto, divisa, tasa, c, dni);
        return procesarInversion(dni, c, inv);
    }

    @Override
    public int realizarInversionLiquidez(String dni, String cvu, double monto, int plazoDias) {
        Cuenta c = cuentas.get(cvu);
        Inversion inv = new FondoLiquidezEmpresarial(contadorInversiones++, Utilitarios.hoy(), plazoDias, monto, c, dni);
        return procesarInversion(dni, c, inv);
    }

    private int procesarInversion(String dni, Cuenta c, Inversion inv) {
        if (c == null || !usuarios.containsKey(dni)) throw new IllegalArgumentException("Datos inválidos");
        
        c.invertir(inv);
        usuarios.get(dni).sumarInversion(inv.getMonto());
        
        inversionesActivas.put(inv.getId(), inv);
        c.registrarActividad(inv);
        historialGlobal.add(inv);
        
        return inv.getId();
    }

    @Override
    public void precancelarInversion(String dni, String cvu, int idInversion) {
        if (!inversionesActivas.containsKey(idInversion)) throw new IllegalArgumentException("Inversión inexistente");
        Inversion inv = inversionesActivas.get(idInversion);
        
        inv.cancelar(); 
        Cuenta c = cuentas.get(cvu);
        c.liquidarInversion(inv); 
        
        usuarios.get(dni).restarInversion(inv.getMonto());
        inversionesActivas.remove(idInversion);
    }

    @Override
    public String consultarCvu(String alias) {
        if (!aliasACvu.containsKey(alias)) throw new IllegalArgumentException("Alias no registrado");
        return aliasACvu.get(alias);
    }

    @Override
    public List<String> consultarHistorialGlobal() {
        List<String> hist = new ArrayList<>();
        for (Actividad act : historialGlobal) {
            hist.add(act.getDescripcion());
        }
        return hist;
    }

    @Override
    public List<String> consultarHistorialCuenta(String cvu) {
        if (!cuentas.containsKey(cvu)) throw new IllegalArgumentException("Cuenta inexistente");
        List<String> hist = new ArrayList<>();
        for (Actividad act : cuentas.get(cvu).getActividades()) {
            hist.add(act.getDescripcion());
        }
        return hist;
    }

    @Override
    public List<String> consultarHistorialUsuario(String dniUsuario) {
        if (!usuarios.containsKey(dniUsuario)) throw new IllegalArgumentException("Usuario no existe");
        List<String> hist = new ArrayList<>();
        Usuario u = usuarios.get(dniUsuario);
        
        for (String cvu : u.getCvusCuentas()) {
            for (Actividad act : cuentas.get(cvu).getActividades()) {
                hist.add(act.getDescripcion());
            }
        }
        return hist;
    }

    @Override
    public double obtenerTotalInvertido(String dniUsuario) {
        if (!usuarios.containsKey(dniUsuario)) throw new IllegalArgumentException("Usuario no existe");
        return usuarios.get(dniUsuario).getTotalInvertido();
    }

    @Override
    public List<String> cuentasConMayorVolumen(int cantidadTop) {
        if (cantidadTop <= 0) throw new IllegalArgumentException("Cantidad inválida");
        
        return cuentas.values().stream()
                .sorted((c1, c2) -> Integer.compare(c2.cantidadActividades(), c1.cantidadActividades()))
                .limit(cantidadTop)
                .map(c -> String.format("%s: %s (%s)", c.tipoCuenta(), c.getAlias(), c.getCvu()))
                .collect(Collectors.toList());
    }

    @Override
    public String toString() {
        // Uso de StringBuilder exigido por la consigna 
        StringBuilder sb = new StringBuilder();
        sb.append("ESTADO DE LA BILLETERA:\n");
        sb.append("Usuarios Registrados: ").append(usuarios.size()).append("\n");
        
        for (Usuario u : usuarios.values()) {
            sb.append(" - ").append(u.getNombre())
              .append(" (Total Invertido: $").append(u.getTotalInvertido()).append(")\n");
            
            for (String cvu : u.getCvusCuentas()) {
                sb.append("    -> ").append(cuentas.get(cvu).toString()).append("\n");
            }
        }
        return sb.toString();
    }
}
