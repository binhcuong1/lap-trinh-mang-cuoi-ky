/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package demo04;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class demo2Server {

    private static final int PORT = 5000;
    private static final String LOG_FILE = "demo2_log.txt";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        File logFile = new File(LOG_FILE);
        System.out.println("=== DEMO2 TCP SERVER ===");
        System.out.println("Dang lang nghe tai cong: " + PORT);
        System.out.println("File log: " + logFile.getAbsolutePath());

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                String clientInfo = clientSocket.getInetAddress().getHostAddress() + ":" + clientSocket.getPort();
                System.out.println("Client ket noi: " + clientInfo);

                try (
                    BufferedReader in = new BufferedReader(
                        new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8)
                    );
                    PrintWriter out = new PrintWriter(
                        new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8)),
                        true
                    );
                    PrintWriter fileOut = new PrintWriter(
                        new BufferedWriter(new FileWriter(logFile, true)),
                        true
                    )
                ) {
                    String line;
                    while ((line = in.readLine()) != null) {
                        if ("EXIT".equalsIgnoreCase(line.trim())) {
                            out.println("SERVER: Da nhan EXIT, dong ket noi.");
                            break;
                        }
                        String entry = "[" + LocalDateTime.now().format(FMT) + "] [" + clientInfo + "] " + line;
                        fileOut.println(entry);
                        System.out.println("Da ghi: " + entry);
                        out.println("SERVER: Da luu vao " + LOG_FILE);
                    }
                } catch (IOException e) {
                    System.err.println("Loi xu ly client: " + e.getMessage());
                } finally {
                    clientSocket.close();
                }
            }
        } catch (IOException e) {
            System.err.println("Loi Server (co the trung cong " + PORT + "): " + e.getMessage());
        }
    }
}