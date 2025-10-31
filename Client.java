package tp3DAR.ACTIVITE_B;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    private static final String SERVEUR_IP = "localhost"; // ou "192.168.1.15"
    private static final int PORT = 1234;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        try {
            Socket socket = new Socket(SERVEUR_IP, PORT);
            System.out.println("Connecté au serveur!");
            
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            
            // Lire message de bienvenue
            String bienvenue = (String) in.readObject();
            System.out.println(bienvenue);
            
            // Démarrer thread pour écouter les réponses
            new Thread(() -> {
                try {
                    while (true) {
                        Object reponse = in.readObject();
                        
                        if (reponse instanceof String) {
                            System.out.println("Serveur: " + reponse);
                        }
                        else if (reponse instanceof Operation) {
                            Operation op = (Operation) reponse;
                            System.out.println("Résultat: " + op);
                        }
                    }
                } catch (Exception e) {
                    System.out.println("Déconnecté du serveur");
                }
            }).start();
            
            // Boucle principale
            while (true) {
                System.out.print("Opération (ex: 5 + 3) ou 'quit': ");
                String input = scanner.nextLine();
                
                if (input.equalsIgnoreCase("quit")) {
                    out.writeObject("quit");
                    break;
                }
                
                // Convertir l'entrée en opération
                String[] parties = input.split(" ");
                if (parties.length == 3) {
                    try {
                        double n1 = Double.parseDouble(parties[0]);
                        char operateur = parties[1].charAt(0);
                        double n2 = Double.parseDouble(parties[2]);
                        
                        Operation op = new Operation(n1, n2, operateur, 0);
                        out.writeObject(op);
                        
                    } catch (NumberFormatException e) {
                        System.out.println("Erreur: nombres invalides");
                    }
                } else {
                    System.out.println("Format: nombre opérateur nombre");
                }
            }
            
            scanner.close();
            socket.close();
            
        } catch (Exception e) {
            System.out.println("Erreur: " + e.getMessage());
        }
    }
}