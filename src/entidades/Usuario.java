package entidades;

import java.util.ArrayList;
import java.util.List;


public class Usuario {
	//atributos
	private String dni;
    private String nombre;
    private String telefono;
    private String email;
    private double totalInvertido; //acumulador para luego sabre el total invertido del usuario
    private List<String> cvusCuentas; 

    public Usuario(String dni, String nombre, String telefono, String email) {
        this.dni = dni;
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.totalInvertido = 0.0;
        this.cvusCuentas = new ArrayList<>();
    }
    //los getters que vamos a necesitar
    public String getDni() {
    	return dni; }
    
    public String getNombre() {
    	return nombre; }
    
    public double getTotalInvertido() {
    	return totalInvertido; }
    public List<String> getCvusCuentas() { //devolvemos una copia de la que necesitamos para no modificar la original.
    	return new ArrayList<>(cvusCuentas); }

    public void vincularCuenta(String cvu) { //vinculamos y verificamos que no haya algun duplicado en la lista...
        if (!cvusCuentas.contains(cvu)) {
            cvusCuentas.add(cvu);
        }
    }

    public void sumarInversion(double monto) {
        this.totalInvertido += monto;
    }

    public void restarInversion(double monto) {
        this.totalInvertido -= monto;
    }
}
