package net.zailenz.ctwPlugin.models;

import org.bukkit.Location;

public class CaptureLocation {

    private final String capturingTeam;
    private final String woolTeam;
    private final String world;
    private final int x;
    private final int y;
    private final int z;
    private boolean captured;

    public CaptureLocation(String capturingTeam, String woolTeam, String world, int x, int y, int z) {
        this.capturingTeam = capturingTeam;
        this.woolTeam = woolTeam;
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.captured = false;
    }

    public String getCapturingTeam() { return capturingTeam; }
    public String getWoolTeam()      { return woolTeam; }
    public String getWorld()         { return world; }
    public int getX()                { return x; }
    public int getY()                { return y; }
    public int getZ()                { return z; }
    public boolean isCaptured()      { return captured; }

    public void setCaptured(boolean captured) { this.captured = captured; }


    public boolean matches(Location loc) {
        return loc.getWorld() != null
                && loc.getWorld().getName().equals(world)
                && loc.getBlockX() == x
                && loc.getBlockY() == y
                && loc.getBlockZ() == z;
    }

    @Override
    public String toString() {
        return "CaptureLocation{capturingTeam='" + capturingTeam + "', woolTeam='" + woolTeam
                + "', world='" + world + "', x=" + x + ", y=" + y + ", z=" + z
                + ", captured=" + captured + "}";
    }
}
