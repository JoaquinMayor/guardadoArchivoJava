package com.app.back;

import java.io.Serializable;
import java.time.LocalDate;

public class Persona implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nombre;
    private int edad;
    private LocalDate fechaNacimiento;
    private String documento = null;

    public Persona(String nombre, int edad) {
        this.nombre = nombre;
        this.edad = edad;
        if(fechaNacimiento.isBefore(LocalDate.now())){
            System.out.println("Fecha vencida");
        }
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) throws EdadInvalidaException {
        if (edad < 0) {
            throw new EdadInvalidaException("La edad no puede ser negativa.");
        }
        this.edad = edad;
    }

    @Override
    public String toString() {
        return "Persona[nombre=" + nombre + ", edad=" + edad + "]";
    }
}
