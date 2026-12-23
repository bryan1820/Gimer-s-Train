package com.gimer.gimerstrains.rails;

public enum TrackKind {
    STANDARD(0.28F, 1.0F, false),
    STATION(0.12F, 1.0F, true),
    BRAKE(0.10F, 1.0F, false),
    BOOSTER(0.36F, 1.35F, false);

    private final float speedLimit;
    private final float accelerationScale;
    private final boolean stationStop;

    TrackKind(float speedLimit, float accelerationScale, boolean stationStop) {
        this.speedLimit = speedLimit;
        this.accelerationScale = accelerationScale;
        this.stationStop = stationStop;
    }

    public float speedLimit() {
        return this.speedLimit;
    }

    public float accelerationScale() {
        return this.accelerationScale;
    }

    public boolean stationStop() {
        return this.stationStop;
    }

    public boolean brakes() {
        return this == BRAKE;
    }
}
