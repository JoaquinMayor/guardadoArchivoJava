package com.app.back;

import java.io.*;
import java.util.ArrayList;
import java.util.List;


public class Main {
    public static void main(String[] args)  {
        //Manejo y creación de excepciones personalizadas

        try {
            Persona p1 = new Persona("Joako", 30);
            Persona p2 = new Persona("Ana", 30);
            p2.setEdad(-5); // Esto lanzará una EdadInvalidaException
            System.out.println(p1);
            System.out.println(p2);
        } catch (EdadInvalidaException e) {
            System.err.println("Error al crear una persona: " + e.getMessage());
        }



        // Escritura datos primitivos
        FileOutputStream fos = null;

        try {
            fos = new FileOutputStream("primitivos.dat");
        } catch (FileNotFoundException e) {
            System.out.println(e.getMessage());
        }


        BufferedOutputStream bos = new BufferedOutputStream(fos);
        DataOutputStream dos = new DataOutputStream(bos);
        //todo Hace salto de linea automático, sin importar tipo de dato
        try {
            dos.writeInt(42);
            dos.writeDouble(3.14);
            dos.writeUTF("Hola Joako");
            dos.writeBoolean(true);

            // cierra también bos y fos
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }finally {
            try {
                dos.close();
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }


        // Lectura datos primitivos
        FileInputStream fis = null;
        try {
            fis = new FileInputStream("primitivos.dat");
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        BufferedInputStream bis = new BufferedInputStream(fis);
        DataInputStream dis = new DataInputStream(bis);


        try {

            int entero = dis.readInt();
            double decimal = dis.readDouble();
            String texto = dis.readUTF();
            boolean valor = dis.readBoolean();

            dis.close(); // cierra también bis y fis
            System.out.println("Entero: " + entero);
            System.out.println("Decimal: " + decimal);
            System.out.println("Texto: " + texto);
            System.out.println("Booleano: " + valor);


        } catch (IOException e) {
            throw new RuntimeException(e);
        }
/*//si queremos leer varios elementos del mismo tipo de dato, ponerlo en un bucle y el bucle termina cuando entre en el catch
        try (DataInputStream dis = new DataInputStream(
                new BufferedInputStream(new FileInputStream("numeros.dat")))) {

            while (true) {
                try {
                    int numero = dis.readInt();
                    System.out.println("Leído: " + numero);
                } catch (EOFException e) {
                    System.out.println("Fin de archivo alcanzado");
                    break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }*/



            // Escritura objeto
        FileOutputStream fos2 = null;
        try {
            fos2 = new FileOutputStream("personas.dat");
            BufferedOutputStream bos2 = new BufferedOutputStream(fos2);
            ObjectOutputStream oos = new ObjectOutputStream(bos2);
            //todo Hace salto de linea automático, no sobreescribe al anterior.
            oos.writeObject(new Persona("Joako", 30));
            oos.writeObject(new Persona("Ana", 25));
            oos.writeObject(new Persona("Luis", 40));

            oos.close();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        // Lectura objeto
        FileInputStream fis2 = null;
        try {
            fis2 = new FileInputStream("personas.dat");

            BufferedInputStream bis2 = new BufferedInputStream(fis2);
            ObjectInputStream ois = new ObjectInputStream(bis2);

            try {
                while (true) {
                    Persona persona = (Persona) ois.readObject();
                    System.out.println(persona);
                }
            } catch (EOFException e) {
                // Fin del archivo
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            } finally {
                ois.close();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }



        ArrayList<Persona> personas = new ArrayList<>();
        personas.add(new Persona("Joako", 30));
        personas.add(new Persona("Ana", 25));
        personas.add(new Persona("Luis", 40));

        // Escritura objeto
        ObjectOutputStream oos = null;
        try {
            FileOutputStream fos3 = new FileOutputStream("coleccion.dat");
            BufferedOutputStream bos3 = new BufferedOutputStream(fos3);
            oos = new ObjectOutputStream(bos3);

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

        // Lectura objeto
        ObjectInputStream ois = null;

        try {
            FileInputStream fis4 = new FileInputStream("coleccion.dat");
            BufferedInputStream bis4 = new BufferedInputStream(fis4);
            ois = new ObjectInputStream(bis4);

            ArrayList<Persona> leidas = (ArrayList<Persona>) ois.readObject();

            System.out.println("Colección leída correctamente:");
            for (Persona p : leidas) {
                System.out.println(p);
            }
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

    }
}