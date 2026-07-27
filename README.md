# Floodlight Link-State Routing

A custom **Link-State Routing** module developed for the Floodlight SDN Controller. This project implements **Dijkstra's Shortest Path Algorithm** to compute the least-cost route between switches in a Mininet network and automatically installs OpenFlow forwarding rules.

---

## Features

- Discovers network topology using Floodlight's Link Discovery service
- Builds a graph representation of the network
- Implements Dijkstra's Shortest Path Algorithm
- Computes the least-cost route between hosts
- Installs OpenFlow forwarding rules along the selected path
- Displays network topology and routing information in the Floodlight console

---

# Project Demonstration

## Floodlight Console Output

The routing module discovers the topology, detects new flows, computes the shortest path, and installs the route.

![Floodlight Console](images/full-floodlight-console-output.png)

---

## Mininet Topology

The project was tested using a custom Mininet topology consisting of four switches and four hosts.

![Mininet Topology](images/mininet-topology.png)

---

# Dijkstra Implementation

The routing logic is implemented entirely in Java within `MyRouting.java`.

## Algorithm Initialization

Initializes the graph, source node, destination node, and data structures required by Dijkstra's algorithm.

![Main Algorithm](images/main-algorithm.png)

---

## Core Dijkstra Algorithm

Selects the node with the minimum tentative distance and relaxes neighboring nodes until the destination is reached.

![Core Dijkstra](images/core-of-dijkstra.png)

---

## Path Reconstruction

Reconstructs the shortest path by following predecessor nodes from the destination back to the source.

![Path Reconstruction](images/path-reconstruction.png)

---

# How It Works

1. A packet arrives at the Floodlight controller.
2. The controller identifies the source and destination hosts.
3. The network topology is converted into a graph.
4. Dijkstra's algorithm computes the shortest path.
5. The path is translated into a sequence of `NodePortTuple` objects.
6. OpenFlow flow entries are installed on each switch.
7. Future packets follow the computed route without contacting the controller.

---

# Technologies Used

- Java
- Floodlight SDN Controller
- OpenFlow
- Mininet
- Eclipse IDE
- Git & GitHub

---

# Repository Structure

```
floodlight-link-state-routing/
│
├── MyRouting.java
├── README.md
│
└── images/
    ├── full-floodlight-console-output.png
    ├── mininet-topology.png
    ├── main-algorithm.png
    ├── core-of-dijkstra.png
    └── path-reconstruction.png
```

---

# Skills Demonstrated

- Software Defined Networking (SDN)
- OpenFlow Controller Development
- Graph Algorithms
- Dijkstra's Shortest Path Algorithm
- Java Programming
- Network Routing
- Mininet Simulation
- Object-Oriented Design

---

# Future Improvements

- Dynamic link cost calculation based on bandwidth
- Link failure detection and automatic rerouting
- Equal-Cost Multi-Path (ECMP) routing
- Route visualization dashboard
- Performance benchmarking on larger topologies

---

# Author

**Stewart Smith Jr.**

Computer Science Student

Florida International University
