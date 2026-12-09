package edu.usbi.programa8;

public record DatosPrueba(double[][] datos, double[] horas, double[] estimacion) {
    public static DatosPrueba obtener(int numero) {
        return switch (numero) {
            case 1 -> new DatosPrueba(new double[][]{
                {345, 65, 23}, {168, 18, 18}, {94, 0, 0},
                {187, 185, 98}, {621, 87, 10}, {255, 0, 0}
            }, new double[]{31.4, 14.6, 6.4, 28.3, 42.1, 15.3}, new double[]{185, 150, 45});
            case 2 -> new DatosPrueba(new double[][]{
                {1142, 1060, 325}, {863, 995, 98}, {1065, 3205, 23},
                {554, 120, 0}, {983, 2896, 120}, {256, 485, 88}
            }, new double[]{201, 98, 162, 54, 138, 61}, new double[]{650, 3000, 155});
            default -> throw new IllegalArgumentException("selecciona una prueba del 1 al 2.");
        };
    }
}
