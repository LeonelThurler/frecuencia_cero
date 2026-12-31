# Frecuencia Cero

Aplicación de escritorio desarrollada en Java (Swing) para explorar y reconocer la respuesta en frecuencia de seis componentes eléctricos. La aplicación grafica la **ganancia en dB** y propone un quiz de seis preguntas para identificar cada componente a partir de la forma de su curva.

## Vista de la aplicación

![Frecuencia Cero mostrando el diagrama de ganancia del filtro pasa-bajos](captura.png)

La ventana principal muestra el diagrama de ganancia (dB) del componente seleccionado y una explicación de su función de transferencia.

## Características

- **Modo libre:** seis botones muestran la curva de un resistor, un capacitor, un inductor y tres filtros (pasa-bajos, pasa-altos y pasa-banda).
- **Modo quiz:** seis preguntas con un componente sorteado al azar en cada una.
- **Seis opciones por pregunta:** el usuario elige entre los seis componentes.
- **Feedback inmediato:** indica si la respuesta fue correcta, cuál era la correcta y una explicación breve.
- **Marcador:** muestra `Aciertos: X / 6` y, al final, `Acertaste X de 6. Fallaste Y.`
- **Escala automática:** el eje vertical en dB se ajusta para que la curva completa quede visible.
- **Rango de análisis:** 10 Hz a 100 kHz, con eje horizontal logarítmico de cuatro décadas.

## Componentes y modelos

| Componente | Modelo de referencia |
|---|---|
| Resistor | `H(s) = 1` |
| Capacitor | `H(s) = 1 / (sRC)` |
| Inductor | `H(s) = sL / R` |
| Filtro pasa-bajos | `H(s) = ωc / (s + ωc)` |
| Filtro pasa-altos | `H(s) = s / (s + ωc)` |
| Filtro pasa-banda | `H(s) = (ω0/Q)s / (s² + (ω0/Q)s + ω0²)` |

La ganancia se calcula como:

```text
G(f) = 20 log10 |H(j2πf)|
```

En los filtros, `fc` es la frecuencia de corte y `f0` la frecuencia central. En `fc`, la ganancia vale `1/√2 ≈ 0.707`, es decir, `−3 dB`.

## Requisitos

- **Java 16 o superior** para ejecutar el programa.
- **JDK 16 o superior** solo si se quiere recompilar el código.
- Windows para usar los scripts `.bat`. En otro sistema operativo se puede compilar y ejecutar manualmente.

## Cómo ejecutarlo

El repositorio incluye `FrecuenciaCero.jar`, compilado con JDK 16 y listo para ejecutar.

### Ejecutar

```bat
java -jar FrecuenciaCero.jar
```

También se puede ejecutar `run.bat`, que abre el programa con `javaw`.

### Recompilar

Si se modifica `FrecuenciaCero.java`, ejecutar `build.bat` o, desde una consola:

```bat
javac -encoding UTF-8 -d out FrecuenciaCero.java
jar cfe FrecuenciaCero.jar FrecuenciaCero -C out .
```

### IntelliJ IDEA

1. Abrir esta carpeta como proyecto.
2. Configurar un JDK 16 o superior.
3. Ejecutar la clase `FrecuenciaCero` (método `main`).

## Estructura del proyecto

```text
FrecuenciaCero.java   Código fuente completo
FrecuenciaCero.jar    Programa compilado, listo para ejecutar
build.bat             Compila y regenera el JAR
run.bat               Ejecuta el JAR
captura.png           Captura de pantalla de la aplicación
README.md             Este documento
LICENSE               Licencia del proyecto
```

## Autor

**Franco Leonel Thurler** — Estudiante de Ingeniería en Software Comercial, Jala University.
[GitHub](https://github.com/LeonelThurler) · [LinkedIn](https://linkedin.com/in/franco-leonel-thurler-ab5905361)

## Créditos y licencia

El programa deriva de **BodeS**, de M. Williamsen, y conserva parte de su motor de evaluación de funciones de transferencia complejas y su eje logarítmico. La interfaz y el modo quiz fueron adaptados para este proyecto.

BodeS se distribuye bajo licencia MIT. El texto completo se incluye en `LICENSE`.
