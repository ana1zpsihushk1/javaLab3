package main;

import main.Dispatcher;
import main.elevator.Elevator;
import main.PassengerGenerator;

import java.util.ArrayList;
import java.util.List;

public class Simulation {
    private final int floors;
    private final int elevatorCount;

    private final List<Elevator> elevators = new ArrayList<>();
    private final Dispatcher dispatcher;

    public Simulation(int floors, int elevatorCount) {
        this.floors = floors;
        this.elevatorCount = elevatorCount;

        for (int i = 0; i < elevatorCount; i++) {
            elevators.add(new Elevator(i + 1, 1, floors));
        }
        this.dispatcher = new Dispatcher(elevators);
    }

    public void start() {
        Thread dispatcherThread = new Thread(dispatcher, "Dispatcher");
        dispatcherThread.start();

        for (Elevator e : elevators) {
            Thread t = new Thread(e, "Elevator-" + e.getId());
            t.start();
        }

        PassengerGenerator generator = new PassengerGenerator(floors, dispatcher.getIncomingQueue());
        Thread genThread = new Thread(generator, "PassengerGenerator");
        genThread.start();
    }
}
