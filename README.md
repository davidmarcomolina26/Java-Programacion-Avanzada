# Java Concurrent & Distributed Simulation

A concurrent and distributed Java application inspired by the *Stranger Things* universe, developed as part of an Advanced Programming university project.

The application simulates an environment divided into two dimensions — Hawkins and the Upside Down — where different entities interact with zones, portals and shared resources. The system combines multithreading, synchronization mechanisms, graphical interfaces and distributed communication.

## Overview

The project explores advanced Java programming concepts through the development of a simulation involving multiple concurrent entities and shared resources.

Its architecture combines local execution with remote communication, allowing the system to manage different simulation components and interact with them through graphical interfaces.

## Key Features

- **Concurrent execution:** independent threads manage the behavior of simulation entities.
- **Entity management:** simulation of children and Demogorgons interacting within the environment.
- **Shared resources:** management of zones, portals and common system resources.
- **Thread synchronization:** coordination between concurrent processes to maintain consistent system behavior.
- **Graphical interface:** user interaction and simulation visualization using Java Swing.
- **Distributed communication:** remote interaction with the system through Java RMI.
- **Event management:** coordination of events affecting the simulation environment.

## Technologies

| Technology | Purpose |
|---|---|
| Java | Core application development |
| Java Swing | Graphical user interface |
| Java RMI | Distributed communication |
| Multithreading | Concurrent entity execution |
| Synchronization | Shared resource coordination |
| Maven | Project and dependency management |

## Project Architecture

The source code is organized into five main packages:

| Package | Description |
|---|---|
| `Main` | Application entry point and overall system coordination. |
| `Acciones` | Behavior and execution logic for simulation entities. |
| `RecursosCompartidos` | Shared resources, zones, portals and logging. |
| `InterfacesP1` | Graphical interface for the simulation. |
| `RMI` | Remote interfaces, server implementation and client communication. |

### Main Components

- `Sistema`: central coordination of the simulation.
- `Nino` and `Demogorgon`: entities participating in the simulation.
- `Zona` and `Portal`: representation of the different environments and connections.
- `Logger`: system event logging.
- `SistemaRemoto` and `SistemaRemotoImpl`: remote communication components.

## Getting Started

### Requirements

- Java JDK compatible with the version specified in `pom.xml`.
- Apache Maven.
- An IDE such as Apache NetBeans or IntelliJ IDEA.

### Installation

Clone the repository:

```bash
git clone https://github.com/davidmarcomolina26/Java-Programacion-Avanzada.git
```

Move into the project directory:

```bash
cd Java-Programacion-Avanzada
```

Compile the application using Maven:

```bash
mvn clean package
```

Open the project in your preferred Java IDE and run the main application class.

> Note: The exact execution configuration may depend on the IDE and the project's RMI setup.

## Project Structure

```text
Java-Programacion-Avanzada/
│
├── src/
│   └── ...
│
├── hawkins.txt
├── pom.xml
├── .gitignore
└── README.md
```

## Learning Objectives

This project provides practical experience with:

- Concurrent programming and multithreading in Java.
- Thread synchronization and shared resource management.
- Client-server communication using Java RMI.
- Graphical application development with Swing.
- Software organization and modular architecture.
- Maven-based project management.

## Project Context

Developed in the context of the Advanced Programming course, academic year 2025–2026.

This repository presents the project code and its technical implementation. Contributions should be understood in the context of the original academic collaboration.

---

**Language:** Java  
**Project type:** Concurrent and distributed simulation  
**Academic context:** Advanced Programming — 2025/2026
