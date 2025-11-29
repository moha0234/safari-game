package model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class ChargerModel {
    private static List<ChargerModel> chargers = new ArrayList<>();
    private int x;
    private int y;
    private boolean isOccupied;
    private boolean isCharging;
    private static final int CHARGING_RANGE = 2;

    public ChargerModel(int x, int y) {
        this.x = x;
        this.y = y;
        this.isOccupied = false;
        this.isCharging = false;
        chargers.add(this);
    }

    public static boolean hasChargers() {
        return !chargers.isEmpty();
    }

    public static List<ChargerModel> getChargers() {
        return new ArrayList<>(chargers);
    }

    public void remove() {
        chargers.remove(this);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean isOccupied() {
        return isOccupied;
    }

    public void setOccupied(boolean occupied) {
        isOccupied = occupied;
    }

    public boolean isCharging() {
        return isCharging;
    }

    public void setCharging(boolean charging) {
        isCharging = charging;
    }

    public boolean isInRange(Point point) {
        int dx = Math.abs(point.x - x);
        int dy = Math.abs(point.y - y);
        return dx <= CHARGING_RANGE && dy <= CHARGING_RANGE;
    }
} 