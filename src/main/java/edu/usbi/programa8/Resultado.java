package edu.usbi.programa8;

public record Resultado(int cantidad, double beta0, double beta1, double beta2, double beta3,
        double prediccion, double desviacion, double tCritica, double rango,
        double limiteInferior, double limiteSuperior) {
}
