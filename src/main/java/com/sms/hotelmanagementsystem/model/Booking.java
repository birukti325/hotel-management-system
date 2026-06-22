package com.sms.hotelmanagementsystem.model;

import java.time.LocalDate;

public class Booking {
    private int id;
    private int roomNumber;
    private int guestId;
    private String guestName;
    private String roomType;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private double totalPrice;
    private String status;

    public Booking(int id, int roomNumber, int guestId, String guestName, String roomType,
                   LocalDate checkIn, LocalDate checkOut, double totalPrice, String status) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.guestId = guestId;
        this.guestName = guestName;
        this.roomType = roomType;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalPrice = totalPrice;
        this.status = status;
    }


    public int getId()             { return id; }
    public int getRoomNumber()     { return roomNumber; }
    public int getGuestId()        { return guestId; }
    public String getGuestName()   { return guestName; }
    public String getRoomType()    { return roomType; }
    public LocalDate getCheckIn()  { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public double getTotalPrice()  { return totalPrice; }
    public String getStatus()      { return status; }

    public void setId(int id)                    { this.id = id; }
    public void setRoomNumber(int roomNumber)     { this.roomNumber = roomNumber; }
    public void setGuestId(int guestId)          { this.guestId = guestId; }
    public void setGuestName(String guestName)   { this.guestName = guestName; }
    public void setRoomType(String roomType)      { this.roomType = roomType; }
    public void setCheckIn(LocalDate checkIn)    { this.checkIn = checkIn; }
    public void setCheckOut(LocalDate checkOut)  { this.checkOut = checkOut; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public void setStatus(String status)         { this.status = status; }
}