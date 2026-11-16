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
import java.util.Arrays;

public class ThreadWorker extends Thread {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public ThreadWorker(Socket s) {
        socket = s;
    }

    File cartella = new File("src/main/resources/documenti");

    File file_vuoto = new File(cartella, "vuoto.txt");
    File file_orario = new File(cartella, "orario.txt");
    File file_saluto = new File(cartella, "saluto.txt");

    @Override
    public void run() {

        try {

            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

            String richiesta = in.readLine();

            if (!richiesta.equals(null)) {
                if (!richiesta.trim().isEmpty()) {

                    String[] parti = richiesta.trim().split("\\s+");

                    if(parti[0] == "LEGGI"){

                        if (parti.length == 2) {
                            File[] listaFile = cartella.listFiles();
                            
                            File file = file_orario; // per metterci qualcosa

                            if(parti[1] == "vuoto.txt"){
                                file = file_vuoto;
                            } else if(parti[1] == "orario.txt"){
                                file = file_orario;
                            } else if(parti[1] == "saluto.txt"){
                                file = file_saluto;
                            } else{
                                out.println("ERR NOTFOUND");
                                socket.close();
                            }

                            if (Arrays.asList(listaFile).contains(file)) {

                                if (file.isFile()) {

                                    out.println("OK FILE");
                                    out.println();

                                    try (BufferedReader lettoreFile = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

                                        String riga;

                                        while ((riga = lettoreFile.readLine()) != null) {
                                            out.println(riga);
                                        }

                                    } catch (IOException e) {
                                        System.err.println("Errore durante la lettura di " + file.getName());
                                        e.printStackTrace();
                                    }
                                }
                            }
                        }
                    } else{
                        out.println("ERR UNKNOWNCMD");
                    }
                }
            }

        } catch (Exception e) {
            out.println("ERR");
        }

    }

}
