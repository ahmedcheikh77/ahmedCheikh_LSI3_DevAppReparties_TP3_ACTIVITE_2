package tp3DAR.ACTIVITE_B;

import java.io.*;
import java.net.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Serveur {
    private static final int PORT = 1234;
    private static AtomicInteger compteurClients = new AtomicInteger(0);
    private static AtomicInteger compteurOperations = new AtomicInteger(0);

    public static void main(String[] args) {
        try {
            ServerSocket server = new ServerSocket(PORT);
            System.out.println("Serveur calculatrice démarré sur le port " + PORT);
            
            while (true) {
                Socket socket = server.accept();
                int idClient = compteurClients.incrementAndGet();
                System.out.println("Nouveau client #" + idClient + " connecté");
                
                new Thread(new ClientHandler(socket, idClient)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    static class ClientHandler implements Runnable {
        private Socket socket;
        private int idClient;
        
        public ClientHandler(Socket s, int id) {
            this.socket = s;
            this.idClient = id;
        }
        
        public void run() {
            try {
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
                
                out.writeObject("Bienvenue client #" + idClient + "! Tapez 'quit' pour quitter.");
                
                while (true) {
                    Object obj = in.readObject();
                    
                    if (obj instanceof String) {
                        String message = (String) obj;
                        if (message.equalsIgnoreCase("quit")) {
                            out.writeObject("Au revoir!");
                            break;
                        }
                    }
                    else if (obj instanceof Operation) {
                        Operation op = (Operation) obj;
                        op.idClient = this.idClient;
                        
                        // Calculer le résultat
                        calculerOperation(op);
                        
                        // Envoyer le résultat au client
                        out.writeObject(op);
                    }
                }
                
                socket.close();
                System.out.println("Client #" + idClient + " déconnecté");
                
            } catch (Exception e) {
                System.out.println("Erreur avec client #" + idClient);
            }
        }
        
        private void calculerOperation(Operation op) {
            double resultat = 0;
            
            switch (op.operateur) {
                case '+': resultat = op.nombre1 + op.nombre2; break;
                case '-': resultat = op.nombre1 - op.nombre2; break;
                case '*': resultat = op.nombre1 * op.nombre2; break;
                case '/': 
                    if (op.nombre2 != 0) resultat = op.nombre1 / op.nombre2;
                    else resultat = Double.NaN;
                    break;
                default: resultat = Double.NaN;
            }
            
            op.resultat = resultat;
            
            // Compter l'opération
            int numOp = compteurOperations.incrementAndGet();
            op.idOperation = numOp;
            
            System.out.println("Opération #" + numOp + ": " + op.nombre1 + " " + op.operateur + " " + op.nombre2 + " = " + resultat);
            System.out.println(">>> Total opérations: " + compteurOperations.get());
        }
    }
}