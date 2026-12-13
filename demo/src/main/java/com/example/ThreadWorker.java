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
import java.nio.file.Files;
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
                        String nomeFile = parti[1];

                        
                        if (parti.length == 3 && !nomeFile.contains(".") && parti[2].startsWith("ARCH/") && parti[1].startsWith("/")) {
                            
                            String[] risorsa_sistemata = parti[1].split("/");
                            nomeFile = risorsa_sistemata[1];

                            if(!parti[2].endsWith("1.0")){
                                risposta(505, "Version Not Supported", "text/plain; charset=utf-8", "Versione non supportata", null);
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
                                try {
                                    byte[] dati = Files.readAllBytes(file.toPath());
                                    String contenuto = new String(dati, StandardCharsets.UTF_8);

                                    risposta(200, "OK", intestazione, contenuto, dati);

                                } catch (Exception e) {
                                    risposta(500, "Internal Server Error", "text/plain; charset=utf-8", "Problema del server", null);
                                }
    
                            } else {
                                risposta(404, "Not Found", "text/plain; charset=utf-8", "La risorsa " + "'"+ parti[1] + "'" + " non esiste", null);
                            }

                        } else {
                            risposta(400, "Bad Request", "text/plain; charset=utf-8", "Richiesta non valida", null);
                        }
                    } else {
                        risposta(501, "Not Implemented", "text/plain; charset=utf-8", "Comando non supportato", null);
                    }
                } else {
                    risposta(400, "Bad Request", "text/plain; charset=utf-8", "Richiesta non valida", null);
                }
            } else {
                risposta(400, "Bad Request", "text/plain; charset=utf-8", "Richiesta non valida", null);
            }
        
        socket.close();

        } catch (Exception e) {
            risposta(500, "Internal Server Error", "text/plain; charset=utf-8", "Problema del server", null);
            System.out.println(e.getMessage());
        }
    }

    private void risposta(Integer codice, String frase, String tipo, String contenuto, byte[] dati){

        out.println(codice + " " + frase);
        out.println("Content-Type: " + tipo);

        if(dati == null){
            byte[] data = contenuto.getBytes(StandardCharsets.UTF_8);
            out.println("Content-Length: " + data.length);

        } else{
            out.println("Content-Length: " + dati.length);
        }

        out.println();
        out.print(contenuto);
        out.println();
        out.print("DONE, BYEE");
        out.flush();
        
    }
}
