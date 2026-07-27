# Floodlight Link-State Routing

A custom Link-State routing module for the Floodlight Software-Defined Networking (SDN) controller.

This project implements Dijkstra's shortest path algorithm inside Floodlight to dynamically compute routes between hosts in a Mininet network and install OpenFlow forwarding rules on each switch.

---

## Features

- Discovers the network topology from Floodlight's Link Discovery service
- Builds an adjacency graph of switches and links
- Computes shortest paths using Dijkstra's Algorithm
- Prints:
  - Network topology
  - Neighbor relationships
  - Source and destination IP addresses
  - Calculated routing path
- Generates OpenFlow routes using `NodePortTuple`
- Installs forwarding rules on switches using Floodlight's Flow Pusher

---

## Technologies

- Java
- Floodlight SDN Controller
- OpenFlow
- Mininet
- Eclipse IDE

---

## Network Topology

The project was tested using the Mininet topology supplied with the assignment.

```
        S1
       /  \
     S2----S3
       \  /
        S4

H1  H2  H3  H4
```

Each link is assigned a cost based on the connected switch IDs:

| Link Type | Cost |
|-----------|-----:|
| Odd ↔ Odd | 1 |
| Odd ↔ Even | 10 |
| Even ↔ Even | 100 |

This weighting is used by Dijkstra's algorithm to determine the least-cost route. :contentReference[oaicite:1]{index=1}

---

## Example Output

### Topology Discovery

```text
*** Print topology

Switch 1 Neighbors: 2, 3
Switch 2 Neighbors: 1, 3, 4
Switch 3 Neighbors: 1, 2, 4
Switch 4 Neighbors: 2, 3
```

### Route Calculation

```text
*** New flow packet

srcIP: 10.0.1.1
dstIP: 10.0.2.2

Route:
Switch 1 -> Switch 2
```

---

## Project Structure

```
src/
└── MyRouting.java
```

Main components:

- Custom Floodlight module
- Topology discovery
- Node representation
- Dijkstra implementation
- Route generation
- Flow rule installation

---

## How It Works

1. Floodlight receives a Packet-In message from a switch.
2. The module extracts the source and destination host information.
3. The network topology is built from discovered links.
4. Dijkstra's algorithm computes the least-cost path.
5. The resulting path is converted into OpenFlow routes.
6. Flow entries are installed on each switch along the path.

---

## Skills Demonstrated

- Software Defined Networking (SDN)
- OpenFlow Controller Development
- Graph Algorithms
- Dijkstra's Algorithm
- Java Programming
- Network Routing
- Mininet Network Simulation

---

## Assignment Goals

This implementation satisfies the primary objectives of the project:

- Print discovered switches
- Print discovered links
- Print source and destination IP addresses
- Compute the correct shortest path
- Install forwarding rules so traffic follows the calculated route :contentReference[oaicite:2]{index=2}

---

## Future Improvements

- Dynamic link-cost calculation based on bandwidth
- Automatic topology updates
- Equal-cost multipath routing (ECMP)
- Route visualization
- Link failure detection and rerouting

---

## Author

**Stewart Smith Jr.**

Computer Science Student

Florida International University
