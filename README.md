# Parking Lot System (Java & Data Structures)

Java console application and Swing simulation for a multi-type parking lot (`MOTORCYCLE`, `CAR`, `TRUCK`).

## Data Structures
- `EnumMap<VehicleType, PriorityQueue<ParkingSlot>>`: Closest free slot (min-heap by slot ID)
- `EnumMap<VehicleType, Queue<Vehicle>>`: Per-type FIFO waiting queues
- `HashMap<String, Ticket>`: O(1) active ticket lookup on exit
- `HashSet<String>`: O(1) duplicate plate check

## Build & Run
```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```
