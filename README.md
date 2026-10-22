# Manejo de Archivos Binarios en Java (.dat)

> 📚 **Material educativo**
> Este proyecto se creó como **material de apoyo para clases** del *Curso de Java Base*.
> Su objetivo es enseñar cómo guardar y leer información en archivos binarios con Java.
> El código prioriza la **claridad**, no la optimización ni las buenas prácticas de producción.

---

## Índice

1. [¿Qué vas a aprender?](#qué-vas-a-aprender)
2. [Estructura del proyecto](#estructura-del-proyecto)
3. [Cómo ejecutarlo](#cómo-ejecutarlo)
4. [Conceptos previos: los streams](#conceptos-previos-los-streams)
5. [Los 4 tipos de guardado](#los-4-tipos-de-guardado)
6. [¿Qué pasa cuando se ejecuta el Main?](#qué-pasa-cuando-se-ejecuta-el-main)
7. [Dos formas de cerrar un stream](#dos-formas-de-cerrar-un-stream)
8. [Excepciones importantes](#excepciones-importantes)
9. [Errores comunes](#errores-comunes)
10. [Ejercicios propuestos](#ejercicios-propuestos)

---

## ¿Qué vas a aprender?

- Qué es un **archivo binario** (`.dat`) y en qué se diferencia de uno de texto (`.txt`).
- Cómo usar `FileOutputStream`, `BufferedOutputStream`, `DataOutputStream` y `ObjectOutputStream` (y sus equivalentes de lectura).
- Cómo guardar **datos primitivos** (`int`, `double`, `boolean`, `String`).
- Cómo guardar **objetos** con **serialización** (`Serializable`).
- Cómo leer un archivo **hasta el final** usando `EOFException`.
- Cómo cerrar recursos con `finally` y con **try-with-resources**.
- Cómo **modularizar** el código: separar la lógica de archivos (`GestoraDeArchivos`) del programa principal (`Main`).

---

## Estructura del proyecto

```
Archivos/
├── pom.xml                         → Configuración de Maven (Java 17)
├── src/main/java/com/app/back/
│   ├── Main.java                   → Punto de entrada: prepara los datos y llama a la gestora
│   ├── GestoraDeArchivos.java      → Toda la lógica de escritura y lectura de archivos
│   ├── Persona.java                → Clase modelo que se guarda como objeto (Serializable)
│   └── EdadInvalidaException.java  → Excepción personalizada (validación de edad)
│
└── *.dat                           → Archivos binarios que genera el programa al ejecutarse
    ├── primitivos.dat
    ├── numeros.dat
    ├── personas.dat
    └── coleccion.dat
```

### Responsabilidad de cada clase

| Clase | Responsabilidad |
|---|---|
| `Main` | Decide **qué** guardar y leer. No sabe **cómo** se hace. |
| `GestoraDeArchivos` | Sabe **cómo** escribir y leer cada tipo de dato en un archivo. |
| `Persona` | Representa los datos de una persona. Implementa `Serializable` para poder guardarse. |
| `EdadInvalidaException` | Excepción propia que se lanza si se intenta asignar una edad negativa. |

> 💡 Esta separación es la idea central de la **modularización**: cada clase tiene una sola tarea.
> Si mañana cambiamos la forma de guardar, solo tocamos `GestoraDeArchivos` y el `Main` sigue igual.

---

## Cómo ejecutarlo

**Requisitos:** Java 17 o superior.

- **Desde el IDE (IntelliJ / Eclipse / VS Code):** abrir el proyecto y ejecutar la clase `Main`.
- **Desde la terminal con Maven:**
  ```bash
  mvn compile
  java -cp target/classes com.app.back.Main
  ```

Los archivos `.dat` se crean en la **carpeta desde donde se ejecuta** el programa (normalmente la raíz del proyecto).

> ⚠️ Si abrís un `.dat` con un editor de texto vas a ver caracteres raros. **Es normal:** el archivo guarda bytes, no texto legible.

---

## Conceptos previos: los streams

Un **stream** (flujo) es un "canal" por donde viajan bytes entre el programa y un archivo.
En Java los streams se **encadenan**: cada uno envuelve al anterior y le agrega una capacidad.

### Escritura

```
 Programa ──► DataOutputStream ──► BufferedOutputStream ──► FileOutputStream ──► archivo.dat
              (o ObjectOutputStream)
```

| Stream | ¿Qué hace? |
|---|---|
| `FileOutputStream` | Abre el archivo y escribe **bytes** sueltos. Es el que "toca" el disco. |
| `BufferedOutputStream` | Junta los bytes en memoria (buffer) y los escribe de a bloques. Es **más rápido**. |
| `DataOutputStream` | Convierte tipos primitivos (`int`, `double`, etc.) en bytes. |
| `ObjectOutputStream` | Convierte **objetos completos** en bytes (serialización). |

### Lectura

```
 archivo.dat ──► FileInputStream ──► BufferedInputStream ──► DataInputStream ──► Programa
                                                            (o ObjectInputStream)
```

Funciona igual pero al revés: los `InputStream` reconstruyen los datos a partir de los bytes.

> 💡 Al cerrar el stream **más externo** (por ejemplo `dos.close()`), se cierran también todos los que tiene adentro.

En código, el encadenamiento se ve así:

```java
FileOutputStream fos = new FileOutputStream("primitivos.dat");
BufferedOutputStream bos = new BufferedOutputStream(fos);
DataOutputStream dos = new DataOutputStream(bos);
```

---

## Los 4 tipos de guardado

Todos los métodos están en `GestoraDeArchivos` y van **de a pares**: uno escribe y otro lee.

### 1. Datos primitivos → `primitivos.dat`

**Métodos:** `escribirPrimitivos(...)` / `leerPrimitivos(...)`
**Streams:** `DataOutputStream` / `DataInputStream`

Guarda valores sueltos de distintos tipos:

```java
dos.writeInt(entero);       // 4 bytes
dos.writeDouble(decimal);   // 8 bytes
dos.writeUTF(texto);        // 2 bytes de longitud + los caracteres
dos.writeBoolean(booleano); // 1 byte
```

Y los lee **en el mismo orden**:

```java
int entero     = dis.readInt();
double decimal = dis.readDouble();
String texto   = dis.readUTF();
boolean valor  = dis.readBoolean();
```

> ⚠️ **Regla de oro:** el archivo **no guarda qué tipo de dato es cada cosa**, solo bytes.
> Si escribís `int, double` y leés `double, int`, Java no da error: interpreta los bytes mal y obtenés **valores basura**.
> **Siempre hay que leer en el mismo orden y con el mismo tipo con que se escribió.**

---

### 2. Varios datos del mismo tipo → `numeros.dat`

**Métodos:** `escribirNumeros(...)` / `leerNumeros(...)`
**Streams:** `DataOutputStream` / `DataInputStream`

Se escribe una lista de enteros uno detrás de otro.
El problema al leer es: **¿cuántos números hay?** No lo sabemos.

La solución es leer en un **bucle infinito** y cortar cuando Java avisa que llegó al final del archivo con una `EOFException` (*End Of File*):

```java
while (true) {
    try {
        int numero = dis.readInt();
        lista.add(numero);
    } catch (EOFException e) {
        System.out.println("Fin de archivo alcanzado");
        break; // salimos del bucle
    }
}
```

> 💡 En este caso la excepción **no es un error**, es la señal de que ya no quedan datos.

---

### 3. Objetos uno a uno → `personas.dat`

**Métodos:** `escribirPersonas(...)` / `leerPersonas(...)`
**Streams:** `ObjectOutputStream` / `ObjectInputStream`

Cada `Persona` se guarda con su propio `writeObject`:

```java
for (Persona persona : personas) {
    oos.writeObject(persona);
}
```

Para leerlos se usa la misma técnica del bucle + `EOFException`. Como `readObject()` devuelve un `Object`, hay que **castearlo**:

```java
Persona p = (Persona) ois.readObject();
```

#### ¿Qué es la serialización?

**Serializar** es convertir un objeto (con todos sus atributos) en una secuencia de bytes para guardarlo o enviarlo.
**Deserializar** es el proceso inverso: reconstruir el objeto a partir de esos bytes.

Para que una clase se pueda serializar **tiene que implementar `Serializable`**:

```java
public class Persona implements Serializable {
    private static final long serialVersionUID = 1L;
    ...
}
```

- `Serializable` es una interfaz **marcadora**: no tiene métodos, solo le "da permiso" a Java para serializar la clase.
- `serialVersionUID` es el "número de versión" de la clase. Si cambiás la clase y este número no coincide con el del archivo, Java lanza `InvalidClassException` al leer.
- Si una clase **no** implementa `Serializable`, al escribirla se lanza `NotSerializableException`.

---

### 4. Colección completa → `coleccion.dat`

**Métodos:** `escribirColeccion(...)` / `leerColeccion(...)`
**Streams:** `ObjectOutputStream` / `ObjectInputStream`

En lugar de guardar las personas de a una, se guarda **la lista entera** con un solo `writeObject`:

```java
oos.writeObject(personas); // personas es un ArrayList<Persona>
```

Y se lee también en una sola operación:

```java
ArrayList<Persona> leidas = (ArrayList<Persona>) ois.readObject();
```

Esto funciona porque `ArrayList` **ya es Serializable**, y como `Persona` también lo es, se guarda todo junto.

#### ¿Uno a uno o colección completa?

| | Uno a uno (`personas.dat`) | Colección completa (`coleccion.dat`) |
|---|---|---|
| Escritura | Un `writeObject` por objeto | Un solo `writeObject` |
| Lectura | Bucle + `EOFException` | Un solo `readObject` |
| Necesito saber cuántos hay | No, leo hasta el final | No, la lista ya lo sabe |
| Código | Más largo | Más simple |

---

## ¿Qué pasa cuando se ejecuta el Main?

El `Main` crea **una sola** instancia de la gestora y la usa para todo:

```java
GestoraDeArchivos gestora = new GestoraDeArchivos();
```

Después ejecuta estos pasos en orden:

| Paso | Llamada | Resultado |
|---|---|---|
| 1 | `escribirPrimitivos("primitivos.dat", 42, 3.14, "Hola Joako", true)` | Crea `primitivos.dat` con 4 valores |
| 2 | `leerPrimitivos("primitivos.dat")` | Muestra los 4 valores por consola |
| 3 | `escribirNumeros("numeros.dat", List.of(42, 96, 7, 15))` | Crea `numeros.dat` con 4 enteros |
| 4 | `leerNumeros("numeros.dat")` | Devuelve la lista `[42, 96, 7, 15]` |
| 5 | Crea un `ArrayList<Persona>` con Joako, Ana y Luis | Datos de ejemplo en memoria |
| 6 | `escribirPersonas("personas.dat", personas)` | Guarda las 3 personas de a una |
| 7 | `leerPersonas("personas.dat")` | Devuelve la lista y el `Main` la imprime |
| 8 | `escribirColeccion("coleccion.dat", personas)` | Guarda la lista completa |
| 9 | `leerColeccion("coleccion.dat")` | Devuelve la lista y el `Main` la imprime |

> 💡 Los métodos de lectura **devuelven** los datos en lugar de solo imprimirlos.
> Así el `Main` decide qué hacer con ellos (mostrarlos, filtrarlos, ordenarlos, etc.).

> ⚠️ `FileOutputStream` **sobrescribe** el archivo cada vez que se ejecuta. Si querés **agregar** al final, se usa `new FileOutputStream(ruta, true)` (aunque con `ObjectOutputStream` esto trae problemas: ver [Errores comunes](#errores-comunes)).

---

## Dos formas de cerrar un stream

Un stream abierto ocupa recursos del sistema operativo y, si no se cierra, **los datos del buffer pueden no llegar a escribirse**. Por eso siempre hay que cerrarlo. En el proyecto se muestran las dos formas a propósito, para compararlas.

### Forma clásica: `finally`

Usada en `escribirPrimitivos`, `leerPrimitivos`, `escribirColeccion` y `leerColeccion`.

```java
DataOutputStream dos = null;
try {
    dos = new DataOutputStream(...);
    dos.writeInt(42);
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
} finally {
    if (dos != null) {        // por si falló al abrir
        try {
            dos.close();
        } catch (IOException e) {
            System.err.println("Error al cerrar: " + e.getMessage());
        }
    }
}
```

El bloque `finally` se ejecuta **siempre**, haya error o no.

### Forma moderna: try-with-resources (Java 7+)

Usada en `escribirNumeros`, `leerNumeros`, `escribirPersonas` y `leerPersonas`.

```java
try (DataOutputStream dos = new DataOutputStream(...)) {
    dos.writeInt(42);
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
// dos se cierra solo al salir del try
```

Todo lo que se declara entre los paréntesis del `try` se **cierra automáticamente**. Es más corto y evita olvidos.
Funciona con cualquier clase que implemente `AutoCloseable`.

---

## Excepciones importantes

| Excepción | ¿Cuándo ocurre? |
|---|---|
| `FileNotFoundException` | No se puede abrir el archivo (no existe al leer, o no hay permisos al escribir). |
| `IOException` | Error general de entrada/salida. Es la "madre" de las anteriores. |
| `EOFException` | Se intentó leer más allá del final del archivo. La usamos para cortar los bucles. |
| `ClassNotFoundException` | Al deserializar, Java no encuentra la clase del objeto guardado. |
| `NotSerializableException` | Se intentó guardar un objeto cuya clase no implementa `Serializable`. |
| `InvalidClassException` | El `serialVersionUID` del archivo no coincide con el de la clase actual. |
| `EdadInvalidaException` | **Propia del proyecto.** La lanza `Persona.setEdad()` si la edad es negativa. |

### Excepción personalizada

`EdadInvalidaException` muestra cómo crear una excepción propia heredando de `Exception`:

```java
public class EdadInvalidaException extends Exception {
    public EdadInvalidaException(String mensaje) {
        super(mensaje);
    }
}
```

Y cómo usarla en `Persona`:

```java
public void setEdad(int edad) throws EdadInvalidaException {
    if (edad < 0) {
        throw new EdadInvalidaException("La edad no puede ser negativa.");
    }
    this.edad = edad;
}
```

---

## Errores comunes

1. **Leer en distinto orden que se escribió** → valores basura, sin error visible.
2. **Leer un archivo que no existe** → `FileNotFoundException`. Siempre escribir antes de leer.
3. **Olvidar `implements Serializable`** → `NotSerializableException`.
4. **No cerrar el stream** → el archivo puede quedar vacío o incompleto (los datos quedan en el buffer).
5. **Agregar objetos con `new FileOutputStream(ruta, true)`** → cada `ObjectOutputStream` nuevo escribe una cabecera, y al leer aparece `StreamCorruptedException`. Para agregar objetos conviene leer la colección, sumarle el nuevo elemento y volver a guardarla completa.
6. **Modificar la clase `Persona` después de guardar** sin mantener el `serialVersionUID` → `InvalidClassException` al leer los archivos viejos.
7. **Atributos `null` en el constructor** → si se llama a un método sobre un atributo que todavía no tiene valor (por ejemplo `fechaNacimiento.isBefore(...)` sin haberlo inicializado), se lanza `NullPointerException`.

---

## Ejercicios propuestos

1. Agregar un método `escribirTexto` / `leerTexto` que guarde varios `String` con `writeUTF` y los lea con un bucle.
2. Modificar `leerPrimitivos` para que **devuelva** los datos (por ejemplo en un arreglo o en una clase propia) en lugar de imprimirlos.
3. Crear un método `agregarPersona(String ruta, Persona p)` que lea `coleccion.dat`, agregue la persona y vuelva a guardar.
4. Agregar el atributo `fechaNacimiento` al constructor de `Persona` y validar que no sea una fecha futura.
5. Usar `EdadInvalidaException` en el constructor de `Persona` y manejarla desde el `Main`.
6. Marcar un atributo de `Persona` como `transient` y observar qué valor tiene después de leerlo del archivo.
7. Guardar un `HashMap<String, Persona>` (clave = documento) en lugar de un `ArrayList`.

---

> 📚 **Material educativo**: este código es para aprender. En un proyecto real conviene, por ejemplo, propagar las excepciones en lugar de solo imprimirlas, usar logs en vez de `System.out` y elegir formatos más portables (JSON, bases de datos) para guardar información a largo plazo.
