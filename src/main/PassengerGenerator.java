package main;

import main.model.Request;
import main.model.RequestType;
import main.util.Log;

import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.logging.Logger;

public class PassengerGenerator implements Runnable {
    private final Logger log = Log.get("ПАССАЖИРЫ");

    private final int floors;
    private final BlockingQueue<Request> queue;
    private final Random rnd = new Random();

    public PassengerGenerator(int floors, BlockingQueue<Request> queue) {
        this.floors = floors;
        this.queue = queue;
    }

    @Override
    public void run() {
        while (true) {
            int from = 1 + rnd.nextInt(floors);
            int to;
            do {
                to = 1 + rnd.nextInt(floors);
            } while (to == from);

            Request req = new Request(RequestType.HALL_CALL, from, to);

            try {
                queue.put(req);
                log.info(() ->
                        "Вызов лифта: этаж " + req.getFromFloor() +
                                ", направление " + req.getDirection()
                );
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            sleep(900);
        }
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}

