# Java socket servers: single-threaded and multithreaded

What happens to a server when many people ask it for something at the same moment? This project answers that with two Java servers. One handles a single client at a time, and the other gives every client its own thread. A test client sends both the same requests and times the answers.

Built in spring 2023 for CNT4504: Computer Networks & Distributed Processing at the University of North Florida.

## What's here

| Folder | What it is |
| --- | --- |
| `single-threaded/Server.java` | Answers one client, then accepts the next |
| `multithreaded/Server.java` | Starts a new thread for every client |
| `client/Client.java` | Opens 1 to 100 connections at once and reports the total and average wait |

A client can ask for the date and time, uptime, memory use, network connections, current users or running processes. It sends only a menu number, and the server decides which Linux command that number runs.

## Run it

You need a Java JDK. Run the server on Linux, because it uses commands such as `uptime`, `netstat` and `ps`.

Start one of the servers with a port number:

```bash
cd multithreaded
javac Server.java
java Server 5000
```

Then start the client in another terminal. It asks for the server's IP address, the port, a request and the number of clients:

```bash
cd client
javac Client.java
java Client
```

> The servers have no login or encryption. Run them only on a machine and network you trust.

## Results

Average wait with 25 clients asking at once:

| Request | Single-threaded | Multithreaded |
| --- | --- | --- |
| Network connections | 379 ms | 65 ms |
| Current users | 169 ms | 9 ms |
| Running processes | 76 ms | 46 ms |
| Uptime | 16 ms | 14 ms |

With 100 clients, the multithreaded server kept answering, but listing network connections took 246 ms on average.

**How fair is the comparison?** The final servers don't run exactly the same commands. The single-threaded one uses `netstat` and `w`. The multithreaded one uses `netstat -an`, which skips looking up names, and `who`. Some of the improvement on those two lines may come from that. Uptime and running processes use the same command in both, so they are the fairest comparison.

## Notes

- I worked on this with my classmate Zeon Goodall. I wrote the single-threaded server, Zeon wrote the client, and we made the server multithreaded together.
- This is our class code from 2023, kept as we wrote it.
- To improve it, I would run identical commands in both servers and limit the number of threads. Right now every client gets a new one, with no upper limit.
