package com.app.back;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Agrupa las distintas formas de guardar y leer información en archivos binarios (.dat).
 * Cada tipo de guardado tiene su par de métodos: escribir / leer.
 */
public class GestoraDeArchivos {

    // ==================== 1. DATOS PRIMITIVOS ====================

    // Escritura datos primitivos (DataOutputStream)
    public void escribirPrimitivos(String ruta, int entero, double decimal, String texto, boolean booleano) {
        DataOutputStream dos = null;
        try {
            FileOutputStream fos = new FileOutputStream(ruta);
            BufferedOutputStream bos = new BufferedOutputStream(fos);
            dos = new DataOutputStream(bos);
            //todo Hace salto de linea automático, sin importar tipo de dato
            dos.writeInt(entero);
            dos.writeDouble(decimal);
            dos.writeUTF(texto);
            dos.writeBoolean(booleano);
            System.out.println("Primitivos guardados en " + ruta);
        } catch (IOException e) {
            System.err.println("Error al escribir primitivos: " + e.getMessage());
        } finally {
            if (dos != null) {
                try {
                    dos.close(); // cierra también bos y fos
                } catch (IOException e) {
                    System.err.println("Error al cerrar DataOutputStream: " + e.getMessage());
                }
            }
        }
    }

    // Lectura datos primitivos: se deben leer en el MISMO orden y tipo en que se escribieron
    public void leerPrimitivos(String ruta) {
        DataInputStream dis = null;
        try {
            FileInputStream fis = new FileInputStream(ruta);
            BufferedInputStream bis = new BufferedInputStream(fis);
            dis = new DataInputStream(bis);

            int entero = dis.readInt();
            double decimal = dis.readDouble();
            String texto = dis.readUTF();
            boolean valor = dis.readBoolean();

            System.out.println("Entero: " + entero);
            System.out.println("Decimal: " + decimal);
            System.out.println("Texto: " + texto);
            System.out.println("Booleano: " + valor);
        } catch (IOException e) {
            System.err.println("Error al leer primitivos: " + e.getMessage());
        } finally {
            if (dis != null) {
                try {
                    dis.close(); // cierra también bis y fis
                } catch (IOException e) {
                    System.err.println("Error al cerrar DataInputStream: " + e.getMessage());
                }
            }
        }
    }

    // ==================== 2. VARIOS DATOS DEL MISMO TIPO ====================

    // Escritura de varios enteros usando try-with-resources (cierra solo los streams)
    public void escribirNumeros(String ruta, List<Integer> numeros) {
        try (DataOutputStream dos = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(ruta)))) {

            for (int numero : numeros) {
                dos.writeInt(numero);
            }
            System.out.println("Números guardados en " + ruta);
        } catch (IOException e) {
            System.err.println("Error al escribir números: " + e.getMessage());
        }
    }

    //si queremos leer varios elementos del mismo tipo de dato, ponerlo en un bucle y el bucle termina cuando entre en el catch
    public List<Integer> leerNumeros(String ruta) {
        List<Integer> lista = new ArrayList<>();
        try (DataInputStream dis = new DataInputStream(
                new BufferedInputStream(new FileInputStream(ruta)))) {

            while (true) {
                try {
                    int numero = dis.readInt();
                    lista.add(numero);
                } catch (EOFException e) {
                    System.out.println("Fin de archivo alcanzado");
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer números: " + e.getMessage());
        }
        return lista;
    }

    // ==================== 3. OBJETOS UNO A UNO ====================

    // Escritura objeto: cada Persona se escribe por separado (debe implementar Serializable)
    public void escribirPersonas(String ruta, List<Persona> personas) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(ruta)))) {
            //todo Hace salto de linea automático, no sobreescribe al anterior.
            for (Persona persona : personas) {
                oos.writeObject(persona);
            }
            System.out.println("Personas guardadas en " + ruta);
        } catch (IOException e) {
            System.err.println("Error al escribir personas: " + e.getMessage());
        }
    }

    // Lectura objeto: se lee hasta que salte EOFException (fin del archivo)
    public List<Persona> leerPersonas(String ruta) {
        List<Persona> personas = new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(ruta)))) {

            while (true) {
                try {
                    personas.add((Persona) ois.readObject());
                } catch (EOFException e) {
                    break; // Fin del archivo
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer personas: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.err.println("Clase no encontrada: " + e.getMessage());
        }
        return personas;
    }

    // ==================== 4. COLECCIÓN COMPLETA ====================

    // Escritura objeto: se guarda la colección entera en un solo writeObject
    public void escribirColeccion(String ruta, ArrayList<Persona> personas) {
        ObjectOutputStream oos = null;
        try {
            FileOutputStream fos = new FileOutputStream(ruta);
            BufferedOutputStream bos = new BufferedOutputStream(fos);
            oos = new ObjectOutputStream(bos);

            oos.writeObject(personas);
            System.out.println("Colección guardada correctamente.");
        } catch (IOException e) {
            System.err.println("Error al escribir el archivo: " + e.getMessage());
        } finally {
            if (oos != null) {
                try {
                    oos.close();
                } catch (IOException e) {
                    System.err.println("Error al cerrar ObjectOutputStream: " + e.getMessage());
                }
            }
        }
    }

    // Lectura objeto: se lee la colección entera en un solo readObject
    @SuppressWarnings("unchecked")
    public ArrayList<Persona> leerColeccion(String ruta) {
        ArrayList<Persona> leidas = new ArrayList<>();
        ObjectInputStream ois = null;
        try {
            FileInputStream fis = new FileInputStream(ruta);
            BufferedInputStream bis = new BufferedInputStream(fis);
            ois = new ObjectInputStream(bis);

            leidas = (ArrayList<Persona>) ois.readObject();
            System.out.println("Colección leída correctamente.");
        } catch (IOException e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.err.println("Clase no encontrada: " + e.getMessage());
        } finally {
            if (ois != null) {
                try {
                    ois.close();
                } catch (IOException e) {
                    System.err.println("Error al cerrar ObjectInputStream: " + e.getMessage());
                }
            }
        }
        return leidas;
    }
}
