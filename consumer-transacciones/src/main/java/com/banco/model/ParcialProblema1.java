package com.banco.model;

public class ParcialProblema1 {
	
	/*
     * Complejidad temporal: O(n)
     * Complejidad espacial: O(1)
     *
     * Justificación:
     * Se recorre el arreglo una sola vez.
     * Solo se usa una variable acumuladora, por lo que el espacio es constante.
     */

    public static int score(int[] numbers) {
        int total = 0;

        for (int n : numbers) {
            if (n == 5) {
                total += 5;
            } else if (n % 2 == 0) {
                total += 1;
            } else {
                total += 3;
            }
        }

        return total;
    }

    public static int[] secondMinMax(int[] numbers) {
        if (numbers == null || numbers.length < 2) {
            throw new IllegalArgumentException("El arreglo debe tener al menos 2 elementos.");
        }

        Integer menor1 = null;
        Integer menor2 = null;
        Integer mayor1 = null;
        Integer mayor2 = null;

        for (int n : numbers) {
            if (menor1 == null || n < menor1) {
                menor2 = menor1;
                menor1 = n;
            } else if (n != menor1 && (menor2 == null || n < menor2)) {
                menor2 = n;
            }

            if (mayor1 == null || n > mayor1) {
                mayor2 = mayor1;
                mayor1 = n;
            } else if (n != mayor1 && (mayor2 == null || n > mayor2)) {
                mayor2 = n;
            }
        }

        if (menor2 == null || mayor2 == null) {
            throw new IllegalArgumentException("No hay suficientes valores distintos en el arreglo.");
        }

        return new int[] { menor2, mayor2 };
    }
}