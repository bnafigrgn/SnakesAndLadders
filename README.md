# Multiplayer Snakes and Ladders Game

A Java-based, two-player multiplayer implementation of the classic **Snakes and Ladders** board game. The application uses a client-server architecture, JavaFX for its graphical user interface, and Java sockets for communication between players. The server is designed to run on an AWS EC2 instance so that clients can connect over the network.

## Overview

The project was developed for the **Computer Network and Design** course. Its main goals are to:

- Demonstrate core computer networking concepts.
- Build an interactive desktop interface with JavaFX.
- Support real-time multiplayer communication using sockets.
- Run the game server on AWS EC2 and allow clients to connect through its public IP address.
- Organize the game using object-oriented programming principles.
- Allow players to return to the start screen and play again without restarting the application.

## Features

- Two-player matches.
- Client-server communication over TCP sockets.
- Player matching through a server-side waiting queue.
- Turn management controlled by the server.
- Dice rolls from 1 to 6.
- Synchronized player movement.
- Win and surrender handling.
- Notifications when an opponent disconnects.
- Start and end screens, including an option to return to the start screen.

## Technology

| Technology | Purpose |
|---|---|
| Java | Application and game logic |
| JavaFX | Graphical user interface |
| Java Sockets | Network communication between clients and server |
| AWS EC2 | Hosting the game server |

## Architecture

The application is divided into client-side and server-side responsibilities.

### Client

`SnakeLadder.java` is the main game screen and client-side controller. It:

- Builds and displays the game board and controls.
- Connects to the server using a `Socket`.
- Uses `BufferedReader` to receive messages and `PrintWriter` to send messages.
- Listens for server messages on a separate thread.
- Sends player actions such as rolling the dice, surrendering, and quitting.
- Updates the interface in response to server messages.

### Server

`ServerManager.java` is the server entry point. It:

- Opens a `ServerSocket` on port `12345`.
- Accepts incoming client connections.
- Places waiting clients in a queue.
- Pairs two clients in a `GameRoom`.
- Assigns player IDs and player colors.
- Uses a separate `ClientHandler` thread for each connected client.
- Coordinates turns and forwards game events to the players.
- Handles player disconnections.

### Game flow

1. The server is started.
2. A client connects to the server.
3. Connected clients wait in the server's queue until two players are available.
4. The server pairs the players and sends each client its player ID.
5. The server sends turn information to control which player can roll.
6. A player rolls the dice; the move is communicated to the server and synchronized with the opponent.
7. The game ends when a player wins or surrenders, or when the opponent disconnects.

## Project Structure

The following files are described in the project documentation:

| File | Responsibility |
|---|---|
| `SnakeLadder.java` | Main game screen, client connection, user actions, and server-message handling |
| `ServerManager.java` | Server socket, client matching, game rooms, and multiplayer synchronization |
| `StartPanel.java` | Initial welcome screen and game launch button |
| `EndPanel.java` | Game-over screen, winner message, and return-to-start option |
| `Board.java` | Creates the 100 board tiles and provides tile lookup |
| `Tile.java` | Represents a board square and its coordinates |
| `Player.java` | Represents a player token and its position; provides movement functionality |
| `Dice.java` | Generates a random dice result from 1 to 6 |

## Network Message Flow

The client and server communicate using text messages. The documented message types include:

| Message | Meaning |
|---|---|
| `WAITING` | The client is waiting for another player |
| `START:1` / `START:2` | The game starts and the client receives its player ID |
| `TURN:1` / `TURN:2` | Indicates which player's turn it is |
| `MOVE:<id>:<roll>` | Communicates a player's dice roll and move |
| `WIN:<id>` | Indicates the winning player |
| `SURRENDER:<id>` | Indicates that a player has surrendered |
| `PLAYER_LEFT:<id>` | Notifies the client that the opponent has disconnected |

The client sends player actions to the server, and the server coordinates the match and distributes relevant updates to both clients.

## Running the Server

The project documentation describes running the server on an AWS EC2 instance with:

```bash
java ServerManager.java
```

The server listens on port `12345`. Start the server before launching clients.

Make sure that the EC2 instance's network/security configuration allows inbound traffic on the server port, and that clients use the instance's reachable public IP address.

## Client Connection Configuration

The documented client configuration uses:

```java
private static String SERVER_IP = "3.10.223.64";
private static int SERVER_PORT = 12345;
```

Update `SERVER_IP` to the public IP address or hostname of the server you are using. The server and client must use the same port.

> **Deployment note:** For a public repository, avoid committing a live server address if it is not intended to be public. Consider moving the address and port into a configuration file or environment variables.

## Running the Client

The client is a JavaFX application. Launch it using the project's configured Java/JavaFX environment after the server is running.

The supplied project documentation does not specify a build tool, Java version, JavaFX version, or exact client launch command. Those details should be added once confirmed from the source code and repository configuration.

## User Interface

- **Start screen (`StartPanel.java`):** Displays a welcome message and a Start button.
- **Game screen (`SnakeLadder.java`):** Displays the board, player controls, and game status.
- **End screen (`EndPanel.java`):** Displays the winner and provides a button to return to the start screen.

The game screen includes controls for starting, rolling the dice, surrendering, and exiting.

## Notes and Limitations

This README is based on the supplied project document. The document does not specify dependency installation steps, a build configuration, automated tests, or detailed AWS provisioning instructions. Add those sections when the corresponding repository details are available.

## Author

**Burak Nafi Girgin**

## Course

**Computer Network and Design**  
Fatih Sultan Mehmet Vakıf University  
Submission date: May 22, 2025
