package com.app.back;

import java.util.ArrayList;
import java.util.List;


public class Main {
    public static void main(String[] args) {

        GestoraDeArchivos gestora = new GestoraDeArchivos();

        // 1. Datos primitivos
        System.out.println("=== Datos primitivos ===");
        gestora.escribirPrimitivos("primitivos.dat", 42, 3.14, "Hola Joako", true);
        gestora.leerPrimitivos("primitivos.dat");

        // 2. Varios datos del mismo tipo
        System.out.println("\n=== Lista de números ===");
        gestora.escribirNumeros("numeros.dat", List.of(42, 96, 7, 15));
        List<Integer> numeros = gestora.leerNumeros("numeros.dat");
        System.out.println("Leídos: " + numeros);

        // Datos de ejemplo para los objetos
        ArrayList<Persona> personas = new ArrayList<>();
        personas.add(new Persona("Joako", 30));
        personas.add(new Persona("Ana", 25));
        personas.add(new Persona("Luis", 40));

        // 3. Objetos uno a uno
        System.out.println("\n=== Objetos uno a uno ===");
        gestora.escribirPersonas("personas.dat", personas);
        for (Persona p : gestora.leerPersonas("personas.dat")) {
            System.out.println(p);
        }

        // 4. Colección completa
        System.out.println("\n=== Colección completa ===");
        gestora.escribirColeccion("coleccion.dat", personas);
        for (Persona p : gestora.leerColeccion("coleccion.dat")) {
            System.out.println(p);
        }
    }
}
