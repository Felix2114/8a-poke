package edu.usbi.programa8;

public class Regresion {
    public Resultado calcular(double[][] datos, double[] horas, double[] estimacion) {
        if (datos == null || horas == null || estimacion == null || datos.length != horas.length
                || datos.length < 5 || estimacion.length != 3) {
            throw new IllegalArgumentException("se necesitan al menos 5 registros y 3 valores para la estimacion.");
        }
        int n = datos.length;
        double[] promedio = new double[3];
        for (int j = 0; j < 3; j++) {
            if (!Double.isFinite(estimacion[j])) {
                throw new IllegalArgumentException("la estimacion debe tener numeros finitos.");
            }
        }
        for (int i = 0; i < n; i++) {
            if (datos[i] == null || datos[i].length != 3 || !Double.isFinite(horas[i])) {
                throw new IllegalArgumentException("cada registro debe tener 3 valores y horas validas.");
            }
            for (int j = 0; j < 3; j++) {
                if (!Double.isFinite(datos[i][j])) {
                    throw new IllegalArgumentException("los datos deben ser numeros finitos.");
                }
                promedio[j] += datos[i][j] / n;
            }
        }
        double[] sumaCuadrados = new double[3];
        double[] escala = new double[3];
        for (double[] fila : datos) {
            for (int j = 0; j < 3; j++) {
                double diferencia = fila[j] - promedio[j];
                sumaCuadrados[j] += diferencia * diferencia;
            }
        }
        for (int j = 0; j < 3; j++) {
            if (!Double.isFinite(sumaCuadrados[j]) || sumaCuadrados[j] == 0) {
                throw new IllegalArgumentException("las variables deben variar y tener valores validos.");
            }
            escala[j] = Math.sqrt(sumaCuadrados[j] / n);
        }
        double[][] matriz = new double[4][5];
        for (int i = 0; i < n; i++) {
            double[] fila = {1, (datos[i][0] - promedio[0]) / escala[0],
                (datos[i][1] - promedio[1]) / escala[1], (datos[i][2] - promedio[2]) / escala[2]};
            for (int j = 0; j < 4; j++) {
                for (int k = 0; k < 4; k++) {
                    matriz[j][k] += fila[j] * fila[k];
                }
                matriz[j][4] += fila[j] * horas[i];
            }
        }
        double[] solucion = resolver(matriz);
        double[] beta = new double[4];
        beta[0] = solucion[0];
        for (int j = 0; j < 3; j++) {
            beta[j + 1] = solucion[j + 1] / escala[j];
            beta[0] -= beta[j + 1] * promedio[j];
        }
        double prediccion = beta[0];
        double factor = 1 + 1.0 / n;
        for (int j = 0; j < 3; j++) {
            prediccion += beta[j + 1] * estimacion[j];
            double diferencia = estimacion[j] - promedio[j];
            factor += diferencia * diferencia / sumaCuadrados[j];
        }
        double sumaErrores = 0;
        for (int i = 0; i < n; i++) {
            double calculado = beta[0];
            for (int j = 0; j < 3; j++) {
                calculado += beta[j + 1] * datos[i][j];
            }
            double error = horas[i] - calculado;
            sumaErrores += error * error;
        }
        double desviacion = Math.sqrt(sumaErrores / (n - 4));
        double tCritica = new StudentT().buscarX(0.35, n - 4);
        double rango = tCritica * desviacion * Math.sqrt(factor);
        if (!Double.isFinite(prediccion) || !Double.isFinite(rango)
                || !Double.isFinite(prediccion - rango) || !Double.isFinite(prediccion + rango)) {
            throw new ArithmeticException("los valores son demasiado grandes para calcular el resultado.");
        }
        return new Resultado(n, beta[0], beta[1], beta[2], beta[3], prediccion, desviacion,
                tCritica, rango, prediccion - rango, prediccion + rango);
    }

    private double[] resolver(double[][] matriz) {
        int n = matriz.length;
        for (int columna = 0; columna < n; columna++) {
            int pivote = columna;
            for (int fila = columna + 1; fila < n; fila++) {
                if (Math.abs(matriz[fila][columna]) > Math.abs(matriz[pivote][columna])) {
                    pivote = fila;
                }
            }
            if (!Double.isFinite(matriz[pivote][columna]) || Math.abs(matriz[pivote][columna]) < 1e-10) {
                throw new IllegalArgumentException("no se puede resolver la regresion con variables dependientes.");
            }
            double[] temporal = matriz[columna];
            matriz[columna] = matriz[pivote];
            matriz[pivote] = temporal;
            for (int fila = columna + 1; fila < n; fila++) {
                double factor = matriz[fila][columna] / matriz[columna][columna];
                for (int j = columna; j <= n; j++) {
                    matriz[fila][j] -= factor * matriz[columna][j];
                }
            }
        }
        double[] solucion = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            double valor = matriz[i][n];
            for (int j = i + 1; j < n; j++) {
                valor -= matriz[i][j] * solucion[j];
            }
            solucion[i] = valor / matriz[i][i];
        }
        return solucion;
    }
}
