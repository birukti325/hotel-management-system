package com.sms.hotelmanagementsystem.model;

public class Room {
    private int roomNumber;
    private String type;
    private double price;
    private boolean isAvailable;
    private int floor;

    public Room(int roomNumber, String type, double price, boolean isAvailable, int floor) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.price = price;
        this.isAvailable = isAvailable;
        this.floor = floor;
    }

    public Room(int roomNumber, String type, double price, boolean isAvailable) {
        this(roomNumber, type, price, isAvailable, 1);
    }

    public int getRoomNumber()    { return roomNumber; }
    public String getType()       { return type; }
    public double getPrice()      { return price; }
    public boolean isAvailable()  { return isAvailable; }
    public int getFloor()         { return floor; }

    public String getStatusText() { return isAvailable ? "Available" : "Occupied"; }

    public void setRoomNumber(int roomNumber)   { this.roomNumber = roomNumber; }
    public void setType(String type)            { this.type = type; }
    public void setPrice(double price)          { this.price = price; }
    public void setAvailable(boolean available) { isAvailable = available; }
    public void setFloor(int floor)             { this.floor = floor; }

    @Override
    public String toString() {
        return "Room{roomNumber=" + roomNumber + ", type='" + type + "', price=" + price + ", floor=" + floor + ", isAvailable=" + isAvailable + '}';
    }
}