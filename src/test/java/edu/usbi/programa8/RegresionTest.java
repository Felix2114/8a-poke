package edu.usbi.programa8;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RegresionTest {
    private final Regresion regresion = new Regresion();

    private Resultado calcularPrueba(int numero) {
        DatosPrueba datos = DatosPrueba.obtener(numero);
        return regresion.calcular(datos.datos(), datos.horas(), datos.estimacion());
    }

    @Test
    void verificaPrimeraTablaDelPdf() {
        Resultado resultado = calcularPrueba(1);
        assertEquals(0.56645, resultado.beta0(), 0.00001);
        assertEquals(0.06533, resultado.beta1(), 0.00001);
        assertEquals(0.008719, resultado.beta2(), 0.000001);
        assertEquals(0.15105, resultado.beta3(), 0.00001);
        assertEquals(20.76, resultado.prediccion(), 0.01);
        assertEquals(14.63, resultado.limiteInferior(), 0.01);
        assertEquals(26.89, resultado.limiteSuperior(), 0.01);
    }

    @Test
    void verificaSegundaTablaDelPdf() {
        Resultado resultado = calcularPrueba(2);
        assertEquals(6.7013, resultado.beta0(), 0.0001);
        assertEquals(0.0784, resultado.beta1(), 0.0001);
        assertEquals(0.0150, resultado.beta2(), 0.0001);
        assertEquals(0.2461, resultado.beta3(), 0.0001);
        assertEquals(140.9, resultado.prediccion(), 0.1);
        assertEquals(102.1, resultado.limiteInferior(), 0.1);
        assertEquals(179.7, resultado.limiteSuperior(), 0.1);
    }

    @Test
    void calculaRegresionExacta() {
        double[][] datos = {{0, 0, 0}, {1, 0, 0}, {0, 1, 0}, {0, 0, 1}, {1, 1, 1}};
        Resultado resultado = regresion.calcular(datos, new double[]{5, 7, 8, 9, 14}, new double[]{2, 3, 4});
        assertEquals(5, resultado.beta0(), 1e-10);
        assertEquals(2, resultado.beta1(), 1e-10);
        assertEquals(3, resultado.beta2(), 1e-10);
        assertEquals(4, resultado.beta3(), 1e-10);
        assertEquals(34, resultado.prediccion(), 1e-10);
        assertEquals(0, resultado.rango(), 1e-10);
    }

    @Test
    void rechazaDatosInvalidos() {
        DatosPrueba datos = DatosPrueba.obtener(1);
        assertThrows(IllegalArgumentException.class, () -> regresion.calcular(null, datos.horas(), datos.estimacion()));
        assertThrows(IllegalArgumentException.class, () -> regresion.calcular(datos.datos(), new double[]{1}, datos.estimacion()));
        assertThrows(IllegalArgumentException.class, () -> regresion.calcular(datos.datos(), datos.horas(), new double[]{1, 2}));
        assertThrows(IllegalArgumentException.class, () -> regresion.calcular(datos.datos(), datos.horas(), new double[]{1, 2, Double.NaN}));
        double[][] dependientes = {{1, 2, 1}, {2, 4, 3}, {3, 6, 2}, {4, 8, 5}, {5, 10, 4}};
        assertThrows(IllegalArgumentException.class, () -> regresion.calcular(dependientes, new double[]{1, 2, 3, 4, 5}, new double[]{1, 2, 3}));
    }

    @Test
    void verificaDistribucionT() {
        StudentT t = new StudentT();
        assertEquals(1, t.buscarX(0.25, 1), 1e-10);
        assertEquals(1.38620656, t.buscarX(0.35, 2), 1e-8);
    }

    @Test
    void ejecutaProgramaYValidaArgumentos(@TempDir Path directorio) throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String clases = Path.of("target/classes").toAbsolutePath().toString();
        Process normal = new ProcessBuilder(java, "-cp", clases, App.class.getName())
                .directory(directorio.toFile()).redirectErrorStream(true).start();
        assertTrue(normal.waitFor(10, TimeUnit.SECONDS));
        assertEquals(0, normal.exitValue());
        String consola = new String(normal.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(consola.contains("horas estimadas: 20.757369160"));
        assertTrue(consola.contains("horas estimadas: 140.901985561"));
        assertFalse(consola.matches("(?s).*[A-ZÀ-ÿ].*"));
        assertTrue(Files.readString(directorio.resolve("output/output8.txt")).contains("prueba 2 (datos del pdf)"));
        assertTrue(Files.exists(directorio.resolve("output/prueba1.txt")));
        assertTrue(Files.exists(directorio.resolve("output/prueba2.txt")));

        Process propia = new ProcessBuilder(java, "-cp", clases, App.class.getName(), "1", "0", "0", "0")
                .directory(directorio.toFile()).redirectErrorStream(true).start();
        assertTrue(propia.waitFor(10, TimeUnit.SECONDS));
        assertEquals(0, propia.exitValue());
        assertTrue(new String(propia.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .contains("horas estimadas: 0.566457470"));

        Process invalida = new ProcessBuilder(java, "-cp", clases, App.class.getName(), "2", "NaN", "2", "3")
                .directory(directorio.toFile()).redirectErrorStream(true).start();
        assertTrue(invalida.waitFor(10, TimeUnit.SECONDS));
        assertNotEquals(0, invalida.exitValue());
        assertTrue(new String(invalida.getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                .contains("numeros finitos no negativos"));
    }
}
