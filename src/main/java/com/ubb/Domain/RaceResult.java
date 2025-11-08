package com.ubb.Domain;

public class RaceResult {
    private final Duck duck;
    private final double time;
    private final int lane;

    public RaceResult(Duck duck, double time, int lane) {
        this.duck = duck;
        this.time = time;
        this.lane = lane;
    }

    public Duck getDuck() { return duck; }
    public double getTime() { return time; }
    public int getLane() { return lane; }

    @Override
    public String toString() {
        // Format similar cu cel din PDF
        return String.format("Duck %d (Lane %d): t=%.3fs", duck.getId(), lane, time);
    }
}