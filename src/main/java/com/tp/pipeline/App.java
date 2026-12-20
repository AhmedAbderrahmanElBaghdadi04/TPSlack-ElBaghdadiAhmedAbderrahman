package com.tp.pipeline;

/**
 * Point d'entrée de l'application.
 */
public class App {

    public static void main(String[] args) {
        Calculatrice calc = new Calculatrice();
        System.out.println("=== TP Jenkins - Integration Slack ===");
        System.out.println("10 + 5 = " + calc.additionner(10, 5));
        System.out.println("10 - 5 = " + calc.soustraire(10, 5));
        System.out.println("10 * 5 = " + calc.multiplier(10, 5));
        System.out.println("10 / 5 = " + calc.diviser(10, 5));
    }
}
