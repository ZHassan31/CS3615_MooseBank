package bankserver;

import java.net.*;
import java.io.*;

public class SharedBankState{
	
	private SharedBankState mySharedObj;
	private String myThreadName;
	private double mySharedVariable;
	private boolean accessing=false; // true a thread has a lock, false otherwise
	private int threadsWaiting=0; // number of waiting writers

	private double AccountA;
	private double AccountB;
	private double AccountC;

// Constructor	
	
	SharedBankState(double AccountA, double AccountB, double AccountC) {
		this.AccountA = AccountA;
		this.AccountB = AccountB;
		this.AccountC = AccountC;
	}

//Attempt to aquire a lock
	
	  public synchronized void acquireLock() throws InterruptedException{
	        Thread me = Thread.currentThread(); // get a ref to the current thread
	        System.out.println(me.getName()+" is attempting to acquire a lock!");	
	        ++threadsWaiting;
		    while (accessing) {  // while someone else is accessing or threadsWaiting > 0
		      System.out.println(me.getName()+" waiting to get a lock as someone else is accessing...");
		      //wait for the lock to be released - see releaseLock() below
		      wait();
		    }
		    // nobody has got a lock so get one
		    --threadsWaiting;
		    accessing = true;
		    System.out.println(me.getName()+" got a lock!"); 
		  }

		  // Releases a lock to when a thread is finished
		  
		  public synchronized void releaseLock() {
			  //release the lock and tell everyone
		      accessing = false;
		      notifyAll();
		      Thread me = Thread.currentThread(); // get a ref to the current thread
		      System.out.println(me.getName()+" released a lock!");
		  }
	
	
    /* The processInput method */

	public synchronized String processInput(String myThreadName, String theInput) {
    		System.out.println(myThreadName + " received "+ theInput);
    		String theOutput = null;

    		// Which account does this client own?
    		String myAccount = "A";
    		if (myThreadName.equals("ClientB")) { myAccount = "B"; }
    		if (myThreadName.equals("ClientC")) { myAccount = "C"; }

    		// Split "Add_money(A, 500)" into "Add_money", "A", "500"
    		String[] parts = theInput.replace("(", ",").replace(")", "").split(",");

    		try {
    			// Check what the client said
    			if (theInput.toLowerCase().startsWith("add_money")) {
    				/*  Add_money(account, value)
    					Add value money to the specified account.
    					A client may only add money to its own account.
    				 */
    				String account = getAccountName(parts, 1);
    				double value = getAmount(parts, 2);
    				if (!account.equals(myAccount)) {
    					theOutput = myThreadName + " may only add money to its own account (Account" + myAccount + ")";
    				}
    				else if (account.equals("A")) {
    					AccountA = AccountA + value;
    					theOutput = "Add_money completed.  AccountA now = " + AccountA;
    				}
    				else if (account.equals("B")) {
    					AccountB = AccountB + value;
    					theOutput = "Add_money completed.  AccountB now = " + AccountB;
    				}
    				else {
    					AccountC = AccountC + value;
    					theOutput = "Add_money completed.  AccountC now = " + AccountC;
    				}
    			}
    			else if (theInput.toLowerCase().startsWith("subtract_money")) {
    				/*	Subtract_money(account, value)
    					Subtract value money from the specified account.
    					A client may only subtract money from its own account.
    					The account is allowed to go below zero.
    				 */
    				String account = getAccountName(parts, 1);
    				double value = getAmount(parts, 2);
    				if (!account.equals(myAccount)) {
    					theOutput = myThreadName + " may only subtract money from its own account (Account" + myAccount + ")";
    				}
    				else if (account.equals("A")) {
    					AccountA = AccountA - value;
    					theOutput = "Subtract_money completed.  AccountA now = " + AccountA;
    				}
    				else if (account.equals("B")) {
    					AccountB = AccountB - value;
    					theOutput = "Subtract_money completed.  AccountB now = " + AccountB;
    				}
    				else {
    					AccountC = AccountC - value;
    					theOutput = "Subtract_money completed.  AccountC now = " + AccountC;
    				}
    			}
    			else if (theInput.toLowerCase().startsWith("transfer_money")) {
    				/*	Transfer_money(account1, account2, value)
    					Transfer value money from account1 to account2.
    					A client may only transfer money out of its own account.
    					Both accounts are changed while the lock is held, so no money is lost.
    				 */
    				String account1 = getAccountName(parts, 1);
    				String account2 = getAccountName(parts, 2);
    				double value = getAmount(parts, 3);
    				if (!account1.equals(myAccount)) {
    					theOutput = myThreadName + " may only transfer money out of its own account (Account" + myAccount + ")";
    				}
    				else {
    					if (account1.equals("A")) { AccountA = AccountA - value; }
    					else if (account1.equals("B")) { AccountB = AccountB - value; }
    					else { AccountC = AccountC - value; }

    					if (account2.equals("A")) { AccountA = AccountA + value; }
    					else if (account2.equals("B")) { AccountB = AccountB + value; }
    					else { AccountC = AccountC + value; }

    					theOutput = "Transfer_money completed.  Account" + account1 + " now = " + getAccount(account1)
    							+ ", Account" + account2 + " now = " + getAccount(account2);
    				}
    			}
    			else { //incorrect request
    				theOutput = myThreadName + " received incorrect request - only understand "
    						+ "\"Add_money(account, value)\", \"Subtract_money(account, value)\" "
    						+ "and \"Transfer_money(account1, account2, value)\"";
    			}
    		}
    		catch (Exception e) {
    			// A bad request must not escape while the lock is held
    			theOutput = myThreadName + " received a bad request - " + e.getMessage();
    		}
 
     		//Return the output message to the ActionServer
    		System.out.println(theOutput);
    		return theOutput;
    	}	

	/*  "Add_money(A, 500)" split into parts is {"Add_money", "A", "500"}.
		getAccountName(parts, 1) gives "A", getAmount(parts, 2) gives 500.
	 */

	private String getAccountName(String[] parts, int position) {
		return parts[position].trim().toUpperCase();
	}

	private double getAmount(String[] parts, int position) {
		return Double.parseDouble(parts[position].trim());
	}

	private double getAccount(String account) {
		if (account.equals("A")) { return AccountA; }
		if (account.equals("B")) { return AccountB; }
		return AccountC;
	}
}
