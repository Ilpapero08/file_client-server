package com.example;

import java.net.Socket;

public class ThreadWorker extends Thread{

    private Socket socket;

    public ThreadWorker(Socket s){
        socket = s;
    }

    @Override
    public void run(){
        
    }

}
