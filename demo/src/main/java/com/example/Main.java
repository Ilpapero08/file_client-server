package com.example;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {
    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(3000);
        do {
            Socket s = server.accept();
            System.out.println("Qualcuno si e' collegato! IP:" + s.getInetAddress());
            ThreadWorker thread = new ThreadWorker(s);
            thread.start();            
        } while (true);
    }
}