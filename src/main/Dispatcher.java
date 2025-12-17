package main;

import main.elevator.Elevator;
import main.model.Direction;
import main.model.Request;
import main.util.Log;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.logging.Logger;

public class Dispatcher implements Runnable {
    private final Logger log = Log.get("ДИСПЕТЧЕР");

    private final BlockingQueue<Request> incomingQueue = new LinkedBlockingQueue<>();
    private final List<Elevator> elevators;

    public Dispatcher(List<Elevator> elevators) {
        this.elevators = elevators;
    }

    public BlockingQueue<Request> getIncomingQueue() {
        return incomingQueue;
    }

    @Override
    public void run() {
        while (true) {
            try {
                Request req = incomingQueue.take();
                log.info(() ->
                        "Получен вызов: этаж " + req.getFromFloor() +
                                ", направление " + req.getDirection()
                );

                Elevator chosen = chooseElevator(req);
                log.info(() -> "Назначен лифт#" + chosen.getId() + " с этажа " +
                        req.getFromFloor() + " на этаж " + req.getToFloor());

                chosen.addTarget(req.getFromFloor());
                chosen.addTarget(req.getToFloor());

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private Elevator chooseElevator(Request req) {
        Elevator best = null;
        int bestScore = Integer.MAX_VALUE;

        for (Elevator e : elevators) {
            int score = scoreElevator(e, req);
            if (score < bestScore) {
                bestScore = score;
                best = e;
            }
        }

        if (best == null) {
            best = elevators.get(0);
        }
        return best;
    }

    private int scoreElevator(Elevator e, Request req) {
        int cf = e.getCurrentFloorSnapshot();
        Direction dir = e.getDirectionSnapshot();

        int distanceToCall = Math.abs(cf - req.getFromFloor());
        int penalty = 0;
        if (dir != Direction.IDLE && dir != req.getDirection()) {
            penalty += 6;
        }

        if (e.isIdleSnapshot()) {
            penalty -= 2;
        }

        return distanceToCall + penalty;
    }
}

