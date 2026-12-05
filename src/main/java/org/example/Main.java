package org.example;

import org.example.combat.EnemyPolicy;
import org.example.content.ProvisionalCombatDefinitions;
import org.example.presentation.ConsoleApplication;

import java.io.InputStreamReader;
import java.io.PrintWriter;

/** Wires the interactive console session to the prototype battle factory. */
public class Main {
    public static void main(String[] args) {
        new ConsoleApplication(new InputStreamReader(System.in), new PrintWriter(System.out),
                ProvisionalCombatDefinitions::newBattle, new EnemyPolicy()).run();

    }
}
