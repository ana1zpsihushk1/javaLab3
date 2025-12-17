package main;

public class Main {
    public static void main(String[] args) {
        int floors = 12;
        int elevators = 3;

        Simulation simulation = new Simulation(floors, elevators);
        simulation.start();
    }
}
