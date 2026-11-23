package com.example;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;

public class ThreadWorker extends Thread {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public ThreadWorker(Socket s) {
        socket = s;
    }

    File cartella = new File("documenti");

    @Override
    public void run() {

        try {

            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

            this.in = in;
            this.out = out;

            out.println("Sei formidabile!");

            String richiesta = in.readLine();

            if (!richiesta.equals(null)) {
                if (!richiesta.trim().isEmpty()) {

                    String[] parti = richiesta.trim().split("\\s+");

                    if (parti[0].equals("LEGGI")) {

                        if (parti.length == 2) {

                            String nomeFile = parti[1];
                            File file = new File(cartella, nomeFile);

                            if (file.isFile()) {

                                out.println("OK FILE");
                                out.println();

                                try (BufferedReader lettoreFile = new BufferedReader(
                                        new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

                                    String riga;
                                                
                                    while ((riga = lettoreFile.readLine()) != null) {
                                        out.println(riga);
                                    }   
                                    
                                    out.println();
                                    out.println("DONE, BYEE");
                                    socket.close();

                                } catch (IOException e) {
                                    System.err.println("Errore durante la lettura di " + file.getName());
                                    e.printStackTrace();
                                }
                            } else {
                                out.println("ERR FILE NOT FOUND");
                            }

                        } else {
                            out.println("ERR CMD NOT ENOUGH");
                        }
                    } else {
                        out.println("ERR UNKNOWNCMD");
                    }
                } else {
                    out.println("ERR EMPTY REQUEST");
                }
            } else {
                out.println("ERR NULL REQUEST");
            }

            socket.close();

        } catch (Exception e) {
            out.println("ERR");
            System.out.println(e.getMessage());
        }
    }
}
