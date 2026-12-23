/* 
 *  Author: Ronaldo Walker, Zeon Goodall
 *  Course: CNT4504 
 *  Project #: 2
 *  Title  :  Concurrent Socket Project
 *  Due Date:  04/21/2023
 *  
 *  Creates a multi-threaded client capable of spawning numerous client sessions that connect to the server
 */
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.regex.Pattern; // imported to aid with format of IP address input
/** 
 * Creates a multi-threaded client that is capable for spawning up to 100 requests
 */ 
public class Client {
	
	/** 
	 * Prints out the menu options (1-7) to the console.
	 * 
	 *  
	 * 
	 */
    public static void menu() {
        System.out.println("**********************");
        System.out.println("*       Menu:        *");
        System.out.println("* 1: Host Date/Time  *");
        System.out.println("* 2: Host Uptime     *");
        System.out.println("* 3: Host Memory Use *");
        System.out.println("* 4: Host NetStat    *");
        System.out.println("* 5: Current Users   *");
        System.out.println("* 6: Running Process *");
        System.out.println("* 7: Exit            *");
        System.out.println("**********************");
    }
    
    /** 
	 * Checks that the input of the IP Address is in the correct format 
	 * @return ipAdressVal: a true/false answer on whether the IP Address is in the correct format.
	 */
    public static boolean isValidIpAddress(String ipAddress) {
        Pattern ipAddressPattern = Pattern.compile("^(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$");
        boolean ipAdressVal = ipAddressPattern.matcher(ipAddress).matches();
        return ipAdressVal;
    }

    public static void main(String[] args) {
        Scanner scnr = new Scanner(System.in);
        String address;
        int port;
        
     // loop continuously iterates if the user inputs the IP Address in the incorrect format / breaks if they enter it in the correct format
        while (true) {
            System.out.print("Enter IP address (XXX.XX.XXX.XXX): ");
            address = scnr.nextLine();

            if (isValidIpAddress(address)) {
                break;
            } else {
                System.out.println("Error: Invalid IP address format. Please enter IP address in the format XXX.XX.XXX.XXX ");
            }
        }

     // loop iterates if the user inputs the port # in the incorrect range or format / breaks if they enter it in the correct format
        while (true) {
            System.out.print("Enter port number (1024-49151): ");
            try {
                port = Integer.parseInt(scnr.nextLine());

                if (port >= 1024 && port <= 49151) {
                    break;
                } else {
                    System.out.println("Error: Invalid port number. Please enter a port number between 1024 and 49151.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Invalid input. Please enter a valid port number between 1024 and 49151.");
            }
        }

        List<Integer> validClientCounts = Arrays.asList(1, 5, 10, 15, 20, 25, 100); // keeps track of the valid # of clients that can be requested
        
        // main loop of the program that only breaks when the client enters the exit command (which is 7)
        while (true) {
            menu();

            System.out.print("Enter your command (1-7): ");
            String command = scnr.nextLine();

            if ("7".equals(command)) {
                break;
            }
            
         // client must enter one of the valid request numbers or else program with continue to ask that they provide a valid number
            if (!Arrays.asList("1", "2", "3", "4", "5", "6").contains(command)) {
                System.out.println("Error: Invalid command. Please enter a valid menu option.");
                continue;
            }

            int clients = 0;
            
            // loop that asks for valid # of clients input
            while (!validClientCounts.contains(clients)) {
                try {
                    System.out.print("Enter the number of clients (1, 5, 10, 15, 20, 25, 100): ");
                    clients = scnr.nextInt();
                    scnr.nextLine();
                } catch (InputMismatchException e) {
                    System.err.println("Error: Invalid input. Please enter a number either: 1, 5, 10, 15, 20, 25, 100.");
                    scnr.nextLine();
                }
                }
            List<Thread> threads = new ArrayList<>();
            List<ClientThread> clientThreads = new ArrayList<>();
            
            // CREATES THE THREADS
            for (int i = 0; i < clients; i++) {
                ClientThread clientThread = new ClientThread(address, port, command);
                Thread thread = new Thread(clientThread);
                clientThreads.add(clientThread);
                threads.add(thread);
                thread.start();
            }
            
            // calculation of time
            long totalTime = 0;
            for (int i = 0; i < threads.size(); i++) {
                try {
                    threads.get(i).join();
                    totalTime += clientThreads.get(i).getDuration();
                } catch (InterruptedException e) {
                    System.err.println("Error in task execution: " + e.getMessage());
                }
            }

            long averageTurnAroundTime = totalTime / clients;

            System.out.printf("Total turn-around time: %d ms%n", totalTime);
            System.out.printf("Average turn-around time: %d ms%n", averageTurnAroundTime);
        }

        System.out.println("*****************************************");
        System.out.println("*                                       *");
        System.out.println("*    Program exiting, thank you for     *");
        System.out.println("*          using our application!       *");
        System.out.println("*                                       *");
        System.out.println("*****************************************");
    }
}

class ClientThread implements Runnable {
private String address;
private int port;
private String command;
private long duration;
public ClientThread(String address, int port, String command) {
    this.address = address;
    this.port = port;
    this.command = command;
}

public long getDuration() {
    return duration;
}

@Override
public void run() {
    try {
        Socket socket = new Socket(address, port);
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        out.println(command); // sends to server

        long startTime = System.currentTimeMillis();

        String response;
        while ((response = in.readLine()) != null) {
            System.out.println(response);
        }

        long endTime = System.currentTimeMillis();
        duration = endTime - startTime;

        socket.close();
        out.close();
        in.close();
    } catch (IOException e) {
        System.err.println("Error in client thread: " + e.getMessage());
    }
}
}
