package bankserver;

import java.io.*;
import java.net.*;

public class ClientB {
    public static void main(String[] args) throws IOException {

        // Set up the socket, in and out variables

        Socket BankClientSocket = null;
        PrintWriter out = null;
        BufferedReader in = null;
        int BankSocketNumber = 4646;
        String BankServerName = "localhost";
        String BankClientID = "ClientB";

        try {
            BankClientSocket = new Socket(BankServerName, BankSocketNumber);
            out = new PrintWriter(BankClientSocket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(BankClientSocket.getInputStream()));
        } catch (UnknownHostException e) {
            System.err.println("Don't know about host: localhost ");
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Couldn't get I/O for the connection to: "+ BankSocketNumber);
            System.exit(1);
        }

        BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in));
        String fromServer;
        String fromUser;

        System.out.println("Initialised " + BankClientID + " client and IO connections");
        
        // Tell the server which client this is, so it knows which account we own

        out.println(BankClientID);

        // This is modified as it's the client that speaks first

        while (true) {
            
            fromUser = stdIn.readLine();
            if (fromUser != null) {
                System.out.println(BankClientID + " sending " + fromUser + " to BankServer");
                out.println(fromUser);
            }
            fromServer = in.readLine();
            System.out.println(BankClientID + " received " + fromServer + " from BankServer");
        }
            
        
       // Tidy up - not really needed due to true condition in while loop
      //  out.close();
       // in.close();
       // stdIn.close();
       // BankClientSocket.close();
    }
}
