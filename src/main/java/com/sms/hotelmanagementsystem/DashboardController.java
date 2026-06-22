package com.sms.hotelmanagementsystem;

import com.sms.hotelmanagementsystem.database.GuestDAO;
import com.sms.hotelmanagementsystem.database.RoomDAO;
import com.sms.hotelmanagementsystem.model.Room;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardController {

    @FXML private Label statusLabel;
    @FXML private Label pageTitle;
    @FXML private Label dateLabel;
    @FXML private Label totalRoomsLabel;
    @FXML private Label availableRoomsLabel;
    @FXML private Label occupiedRoomsLabel;
    @FXML private Label totalGuestsLabel;
    @FXML private Label activityLabel;
    @FXML private BorderPane rootPane;

    // 1. ADD THIS LINE to capture the full dashboard wrapper
    @FXML private VBox dashboardContent;

    // 2. KEEP THIS LINE so activity text updates don't break
    @FXML private VBox contentArea;

    @FXML
    public void initialize() {
        dateLabel.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d yyyy")));
        refreshDashboard();
    }

    private void refreshDashboard() {
        List<Room> rooms = RoomDAO.getAllRooms();
        long available = rooms.stream().filter(Room::isAvailable).count();
        long occupied  = rooms.stream().filter(r -> !r.isAvailable()).count();
        long totalGuests = GuestDAO.getAllGuests().size();

        totalRoomsLabel.setText(String.valueOf(rooms.size()));
        availableRoomsLabel.setText(String.valueOf(available));
        occupiedRoomsLabel.setText(String.valueOf(occupied));
        totalGuestsLabel.setText(String.valueOf(totalGuests));
    }

    @FXML
    protected void onDashboardClick() {
        pageTitle.setText("Dashboard Overview");
        statusLabel.setText("● Dashboard");
        activityLabel.setText("Showing dashboard summary.");

        // FIX: Put the entire dashboard content back into the center, not just the activity box
        rootPane.setCenter(dashboardContent);
        refreshDashboard();
    }

    @FXML
    protected void onRoomsClick() {
        statusLabel.setText("● Rooms");
        try {
            FXMLLoader loader = new FXMLLoader(HotelApp.class.getResource("rooms-view.fxml"));
            rootPane.setCenter(loader.load());
        } catch (IOException e) {
            activityLabel.setText("Error loading Rooms view: " + e.getMessage());
            rootPane.setCenter(dashboardContent);
        }
    }

    @FXML
    protected void onGuestsClick() {
        statusLabel.setText("● Guests");
        try {
            FXMLLoader loader = new FXMLLoader(HotelApp.class.getResource("guests-view.fxml"));
            rootPane.setCenter(loader.load());
        } catch (IOException e) {
            activityLabel.setText("Error loading Guests view: " + e.getMessage());
            rootPane.setCenter(dashboardContent);
        }
    }

    @FXML
    protected void onBookingsClick() {
        statusLabel.setText("● Bookings");
        try {
            FXMLLoader loader = new FXMLLoader(HotelApp.class.getResource("bookings-view.fxml"));
            rootPane.setCenter(loader.load());
        } catch (IOException e) {
            activityLabel.setText("Error loading Bookings view: " + e.getMessage());
            rootPane.setCenter(dashboardContent);
        }
    }
}