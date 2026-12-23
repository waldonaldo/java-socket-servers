import java.io.*;
import java.net.*;

/** 
 * Creates an iterative (single-threaded) server that accepts requests from clients,
 */ 
public class Server {
    public static void main(String[] args) {
    	
    	if (args.length != 1) {
            System.err.println("Usage: java Server <port>");
            System.exit(1);
        }
        int port = Integer.parseInt(args[0]); // gets input of port

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("*****************************************");
            System.out.println("* Server is listening on port " + port + " *");
            System.out.println("*****************************************");

            while (true) {
                try (Socket client = serverSocket.accept()) {
                    System.out.println("New client connected with " +  client.getInetAddress().getHostAddress() + " on port " + port);
                    InputStream input = client.getInputStream();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(input));
                    String command = reader.readLine();
                    System.out.println("Command received: " + command);

                    OutputStream output = client.getOutputStream();
                    PrintWriter writer = new PrintWriter(output, true);

                    switch (command) {
                    
                        case "1":
                        	 Process currentDate = Runtime.getRuntime().exec("date");
                             BufferedReader dateReader = new BufferedReader(new InputStreamReader(currentDate.getInputStream()));
                             String currentDateLine;
                             while ((currentDateLine = dateReader.readLine()) != null) {
                                 writer.println(currentDateLine);
                             }
                            break;
                        case "2":
                        	Process uptimeProcess = Runtime.getRuntime().exec("uptime");
                            BufferedReader uptimeReader = new BufferedReader(new InputStreamReader(uptimeProcess.getInputStream()));
                            String theUptime;
                            while ((theUptime = uptimeReader.readLine()) != null) {
                                writer.println(theUptime);
                            }
                            break;
                        case "3":
                        	 Process memoryUse = Runtime.getRuntime().exec("cat /proc/meminfo");
                             BufferedReader memoryReader = new BufferedReader(new InputStreamReader(memoryUse.getInputStream()));
                             String memUseLine;
                             while ((memUseLine = memoryReader.readLine()) != null) {
                                 writer.println(memUseLine);
                             }
                            break;
                        case "4":
                            Process netstatProcess = Runtime.getRuntime().exec("netstat");
                            BufferedReader netstatReader = new BufferedReader(new InputStreamReader(netstatProcess.getInputStream()));
                            String netstatLine;
                            while ((netstatLine = netstatReader.readLine()) != null) {
                                writer.println(netstatLine);
                            }
                            break;
                        case "5":
                            Process usersProcess = Runtime.getRuntime().exec("w");
                            BufferedReader usersReader = new BufferedReader(new InputStreamReader(usersProcess.getInputStream()));
                            String usersLine;
                            while ((usersLine = usersReader.readLine()) != null) {
                                writer.println(usersLine);
                            }
                            break;
                        case "6":
                            Process psProcess = Runtime.getRuntime().exec("ps -A");
                            BufferedReader psReader = new BufferedReader(new InputStreamReader(psProcess.getInputStream()));
                            String psLine;
                            while ((psLine = psReader.readLine()) != null) {
                                writer.println(psLine);
                            }
                            break;
                        case "7":
                            writer.println("Exit");
                            break;
                        default:
                            writer.println("Invalid command.");
                    }
                } catch (IOException e) {
                    System.out.println("Error in client connection: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Error in server: " + e.getMessage());
        }
    }
}
