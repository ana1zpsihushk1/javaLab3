package main.model;

import java.time.Instant;

public final class Request {
    private final RequestType type;
    private final int fromFloor;
    private final int toFloor;
    private final Direction direction;
    private final Instant createdAt;

    public Request(RequestType type, int fromFloor, int toFloor) {
        if (fromFloor == toFloor) {
            throw new IllegalArgumentException("fromFloor must differ from toFloor");
        }
        this.type = type;
        this.fromFloor = fromFloor;
        this.toFloor = toFloor;
        this.direction = toFloor > fromFloor ? Direction.UP : Direction.DOWN;
        this.createdAt = Instant.now();
    }

    public RequestType getType() {
        return type;
    }

    public int getFromFloor() {
        return fromFloor;
    }

    public int getToFloor() {
        return toFloor;
    }

    public Direction getDirection() {
        return direction;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "Request{" +
                "type=" + type +
                ", from=" + fromFloor +
                ", to=" + toFloor +
                ", dir=" + direction +
                ", createdAt=" + createdAt +
                '}';
    }
}
