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

import javax.swing.text.StyledEditorKit.BoldAction;

public class ThreadWorker extends Thread {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public ThreadWorker(Socket s) {
        socket = s;
    }

    File cartella = new File("documenti");
    // String[] estenzioni_ammesse = {"txt","md","csv"};

    String[][] TIPI = {
        {"txt", "text/plain; charset=utf-8"},
        {"md",  "text/markdown; charset=utf-8"},
        {"csv", "text/csv; charset=utf-8"},
    };
    
    @Override
    public void run() {

        try {

            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

            this.in = in;
            this.out = out;

            File file = null;

            out.println("Sei formidabile!");

            String richiesta = in.readLine();

            if (!richiesta.equals(null)) {
                if (!richiesta.trim().isEmpty()) {

                    String[] parti = richiesta.trim().split("\\s+");

                    if (parti[0].equals("LEGGI")) {

                        Boolean fileExist = false;
                        
                        
                        if (parti.length == 2) {
                            
                            String nomeFile = parti[1];

                            if (nomeFile.contains(".")) {
                                out.println("ERR SYNTAX");
                                socket.close();
                            }

                            
                            String provaFile;
                            String estensione = null;
                            String intestazione = null;
                           
                            for(int i=0; i<TIPI.length; i++){

                                estensione = TIPI[i][0];
                                intestazione = TIPI[i][1];
                                provaFile = nomeFile + "." + estensione;

                                file = new File(cartella, provaFile);

                                if(file.isFile()){
                                    fileExist = true;
                                    break;
                                } 

                            }

                            if (fileExist) {

                                out.println("OK FILE");
                                out.println("Content-Type: " + intestazione);
                                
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
                                out.println("ERR NOTFOUND");
                            }

                        } else {
                            out.println("ERR SYNTAX");
                        }
                    } else {
                        out.println("ERR UNKNOWNCMD");
                    }
                } else {
                    out.println("ERR SYNTAX");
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
