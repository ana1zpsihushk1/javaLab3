package main.elevator;

import main.model.Direction;
import main.model.ElevatorStatus;
import main.util.Log;

import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Logger;


public class Elevator implements Runnable {
    private final Logger log;

    private final int id;
    private final int minFloor;
    private final int maxFloor;

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition hasWork = lock.newCondition();

    private int currentFloor;
    private Direction direction = Direction.IDLE;
    private ElevatorStatus status = ElevatorStatus.STOPPED;

    private final NavigableSet<Integer> upTargets = new TreeSet<>();
    private final NavigableSet<Integer> downTargets = new TreeSet<>();

    public Elevator(int id, int startFloor, int maxFloor) {
        this.id = id;
        this.minFloor = 1;
        this.maxFloor = maxFloor;
        this.currentFloor = startFloor;
        this.log = Log.get("ЛИФТ-" + id);
    }

    public int getId() {
        return id;
    }

    public int getCurrentFloorSnapshot() {
        lock.lock();
        try {
            return currentFloor;
        } finally {
            lock.unlock();
        }
    }

    public Direction getDirectionSnapshot() {
        lock.lock();
        try {
            return direction;
        } finally {
            lock.unlock();
        }
    }

    public boolean isIdleSnapshot() {
        lock.lock();
        try {
            return direction == Direction.IDLE && upTargets.isEmpty() && downTargets.isEmpty();
        } finally {
            lock.unlock();
        }
    }

    public void addTarget(int floor) {
        if (floor < minFloor || floor > maxFloor) {
            throw new IllegalArgumentException("Invalid floor " + floor);
        }

        lock.lock();
        try {
            if (floor > currentFloor) upTargets.add(floor);
            else if (floor < currentFloor) downTargets.add(floor);
            else {
                upTargets.add(floor);
            }

            if (direction == Direction.IDLE) {
                direction = chooseDirectionLocked();
            }

            hasWork.signal();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void run() {
        while (true) {
            Integer next = null;

            lock.lock();
            try {
                while (upTargets.isEmpty() && downTargets.isEmpty()) {
                    direction = Direction.IDLE;
                    status = ElevatorStatus.STOPPED;
                    hasWork.awaitUninterruptibly();
                }
                direction = chooseDirectionLocked();
                next = nextTargetLocked();
            } finally {
                lock.unlock();
            }

            if (next == null) {
                continue;
            }

            moveToward(next);
            lock.lock();
            try {
                removeTargetLocked(next);
                status = ElevatorStatus.STOPPED;
                log.info(() -> "Лифт#" + id + " прибыл на этаж " + currentFloor);
            } finally {
                lock.unlock();
            }

            openDoors();
            closeDoors();
        }
    }

    private void moveToward(int target) {
        while (true) {
            int cf;

            lock.lock();
            try {
                cf = currentFloor;
                if (cf == target) return;

                status = ElevatorStatus.MOVING;
                direction = (target > cf) ? Direction.UP : Direction.DOWN;
            } finally {
                lock.unlock();
            }

            sleep(400);

            lock.lock();
            try {
                if (direction == Direction.UP) currentFloor++;
                else if (direction == Direction.DOWN) currentFloor--;

                log.info(() -> "Лифт#" + id + " движется " + direction + " сейчас на этаж " + currentFloor);
            } finally {
                lock.unlock();
            }
        }
    }

    private void openDoors() {
        lock.lock();
        try {
            status = ElevatorStatus.DOORS_OPEN;
            log.info(() -> "Лифт#" + id + " двери ОТРЫВАЮТСЯ на этаже " + currentFloor);
        } finally {
            lock.unlock();
        }
        sleep(500);
    }

    private void closeDoors() {
        sleep(300);
        lock.lock();
        try {
            status = ElevatorStatus.STOPPED;
            log.info(() -> "Лифт#" + id + " двери ЗАКРЫВАЮТСЯ на этаже " + currentFloor);
        } finally {
            lock.unlock();
        }
    }

    private Direction chooseDirectionLocked() {
        if (!upTargets.isEmpty() && !downTargets.isEmpty()) {
            int up = upTargets.first();
            int down = downTargets.last();
            int dUp = Math.abs(up - currentFloor);
            int dDown = Math.abs(currentFloor - down);
            return dUp <= dDown ? Direction.UP : Direction.DOWN;
        }
        if (!upTargets.isEmpty()) return Direction.UP;
        if (!downTargets.isEmpty()) return Direction.DOWN;
        return Direction.IDLE;
    }

    private Integer nextTargetLocked() {
        if (direction == Direction.UP) {
            Integer ceil = upTargets.ceiling(currentFloor);
            return (ceil != null) ? ceil : upTargets.first();
        }
        if (direction == Direction.DOWN) {
            Integer fl = downTargets.floor(currentFloor);
            return (fl != null) ? fl : downTargets.last();
        }

        if (!upTargets.isEmpty()) return upTargets.first();
        if (!downTargets.isEmpty()) return downTargets.last();
        return null;
    }

    private void removeTargetLocked(int floor) {
        upTargets.remove(floor);
        downTargets.remove(floor);
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}

