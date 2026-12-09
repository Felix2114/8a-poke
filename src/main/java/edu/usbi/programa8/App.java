package edu.usbi.programa8;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class App {
    public static void main(String[] args) {
        try {
            if (args.length != 0 && args.length != 1 && args.length != 4) {
                throw new IllegalArgumentException("usa una prueba del 1 al 2 y, opcionalmente, tres valores de estimacion.");
            }
            int primera = 1;
            int ultima = 2;
            if (args.length > 0) {
                try {
                    primera = Integer.parseInt(args[0]);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("selecciona una prueba del 1 al 2.");
                }
                if (primera < 1 || primera > 2) {
                    throw new IllegalArgumentException("selecciona una prueba del 1 al 2.");
                }
                ultima = primera;
            }
            double[] estimacion = null;
            if (args.length == 4) {
                estimacion = new double[3];
                try {
                    for (int i = 0; i < 3; i++) {
                        estimacion[i] = Double.parseDouble(args[i + 1]);
                        if (!Double.isFinite(estimacion[i]) || estimacion[i] < 0) {
                            throw new NumberFormatException();
                        }
                    }
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("los valores de estimacion deben ser numeros finitos no negativos.");
                }
            }
            Path directorio = Path.of("output");
            Files.createDirectories(directorio);
            StringBuilder resultados = new StringBuilder();
            StringBuilder consola = new StringBuilder();
            for (int numero = primera; numero <= ultima; numero++) {
                DatosPrueba datos = DatosPrueba.obtener(numero);
                double[] valores = estimacion == null ? datos.estimacion() : estimacion;
                Resultado resultado = new Regresion().calcular(datos.datos(), datos.horas(), valores);
                String cuerpo = String.format(Locale.US,
                        "cantidad de registros: %d%nlineas agregadas: %.2f%nlineas reutilizadas: %.2f%n"
                        + "lineas modificadas: %.2f%nbeta 0: %.9f%nbeta 1: %.9f%nbeta 2: %.9f%n"
                        + "beta 3: %.9f%nhoras estimadas: %.9f%ndesviacion residual: %.9f%n"
                        + "t critica (70%%): %.9f%nrango: %.9f%nlimite inferior (70%%): %.9f%n"
                        + "limite superior (70%%): %.9f%n",
                        resultado.cantidad(), valores[0], valores[1], valores[2], resultado.beta0(),
                        resultado.beta1(), resultado.beta2(), resultado.beta3(), resultado.prediccion(),
                        resultado.desviacion(), resultado.tCritica(), resultado.rango(),
                        resultado.limiteInferior(), resultado.limiteSuperior());
                String texto = "prueba " + numero + " (datos del pdf)" + System.lineSeparator() + cuerpo;
                Files.writeString(directorio.resolve("prueba" + numero + ".txt"), texto, StandardCharsets.UTF_8);
                if (resultados.length() > 0) {
                    resultados.append(System.lineSeparator());
                    consola.append(System.lineSeparator());
                }
                resultados.append(texto);
                consola.append(cuerpo);
            }
            Files.writeString(directorio.resolve("output8.txt"), resultados, StandardCharsets.UTF_8);
            System.out.print(consola);
        } catch (IllegalArgumentException | ArithmeticException | IOException e) {
            System.err.println("no se pudo realizar el calculo: " + e.getMessage());
            System.exit(1);
        }
    }
}
