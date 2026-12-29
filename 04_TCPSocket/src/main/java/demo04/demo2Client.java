/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package demo04;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class demo2Client {

    private static final String HOST = "127.0.0.1";
    private static final int PORT = 5000;

    public static void main(String[] args) {
        System.out.println("=== DEMO2 TCP CLIENT ===");
        try (
            Socket socket = new Socket(HOST, PORT);
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
            );
            PrintWriter out = new PrintWriter(
                new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8)),
                true
            );
            Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)
        ) {
            System.out.println("Da ket noi toi " + HOST + ":" + PORT);
            System.out.println("Nhap log (go EXIT de thoat):");

            while (true) {
                System.out.print("> ");
                if (!scanner.hasNextLine()) break;
                String msg = scanner.nextLine();

                out.println(msg);
                String reply = in.readLine();
                if (reply != null) {
                    System.out.println(reply);
                }
                if ("EXIT".equalsIgnoreCase(msg.trim())) {
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("Loi Client: " + e.getMessage());
        }
    }
}