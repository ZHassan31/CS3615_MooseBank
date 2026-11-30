package bankserver;

import java.net.*;
import java.io.*;


public class BankServer {
  public static void main(String[] args) throws IOException {

	ServerSocket BankServerSocket = null;
    boolean listening = true;
    String BankServerName = "BankServer";
    int BankServerNumber = 4646;

    double AccountA = 1000;
    double AccountB = 1000;
    double AccountC = 1000;

    //Create the shared object in the global scope...

    SharedBankState ourSharedBankStateObject = new SharedBankState(AccountA, AccountB, AccountC);

    // Make the server socket

    try {
      BankServerSocket = new ServerSocket(BankServerNumber);
    } catch (IOException e) {
      System.err.println("Could not start " + BankServerName + " specified port.");
      System.exit(-1);
    }
    System.out.println(BankServerName + " started");

    //Got to do this in the correct order with only three clients!  Can automate this...

    while (listening){
      new BankServerThread(BankServerSocket.accept(), "BankServerThread1", ourSharedBankStateObject).start();
      new BankServerThread(BankServerSocket.accept(), "BankServerThread2", ourSharedBankStateObject).start();
      new BankServerThread(BankServerSocket.accept(), "BankServerThread3", ourSharedBankStateObject).start();
      System.out.println("New " + BankServerName + " thread started.");
    }
    BankServerSocket.close();
  }
}
