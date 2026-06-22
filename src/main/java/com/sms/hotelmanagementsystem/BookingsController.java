package com.sms.hotelmanagementsystem;

import com.sms.hotelmanagementsystem.database.BookingDAO;
import com.sms.hotelmanagementsystem.database.GuestDAO;
import com.sms.hotelmanagementsystem.database.RoomDAO;
import com.sms.hotelmanagementsystem.model.Booking;
import com.sms.hotelmanagementsystem.model.Guest;
import com.sms.hotelmanagementsystem.model.Room;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class BookingsController {

    @FXML private TableView<Booking> bookingsTable;
    @FXML private TableColumn<Booking, Integer>   colId;
    @FXML private TableColumn<Booking, String>    colGuest;
    @FXML private TableColumn<Booking, Integer>   colRoom;
    @FXML private TableColumn<Booking, String>    colRoomType;
    @FXML private TableColumn<Booking, LocalDate> colCheckIn;
    @FXML private TableColumn<Booking, LocalDate> colCheckOut;
    @FXML private TableColumn<Booking, Double>    colTotal;
    @FXML private TableColumn<Booking, String>    colStatus;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterStatus;
    @FXML private Label bookingCountLabel;

    @FXML private Label panelTitle;
    @FXML private ComboBox<Guest> fieldGuest;
    @FXML private ComboBox<String> fieldRoom;
    @FXML private DatePicker fieldCheckIn;
    @FXML private DatePicker fieldCheckOut;
    @FXML private ComboBox<String> fieldStatus;
    @FXML private Label totalPriceLabel;
    @FXML private Label nightsLabel;
    @FXML private Label validationLabel;

    private ObservableList<Booking> allBookings = FXCollections.observableArrayList();
    private List<Room> availableRooms;
    private double selectedRoomPrice = 0;

    @FXML
    public void initialize() {
        setupTable();
        setupDropdowns();
        loadFromDatabase();
        setupTableSelection();
    }

    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colGuest.setCellValueFactory(new PropertyValueFactory<>("guestName"));
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colRoomType.setCellValueFactory(new PropertyValueFactory<>("roomType"));
        colCheckIn.setCellValueFactory(new PropertyValueFactory<>("checkIn"));
        colCheckOut.setCellValueFactory(new PropertyValueFactory<>("checkOut"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        colTotal.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                setText(empty || price == null ? null : String.format("$%.2f", price));
            }
        });

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null); setStyle("");
                } else {
                    setText(status);
                    setStyle(status.equals("Active")
                            ? "-fx-text-fill: #00ff88; -fx-font-weight: bold;"
                            : "-fx-text-fill: #e94560; -fx-font-weight: bold;");
                }
            }
        });

        bookingsTable.setItems(allBookings);
    }

    private void setupDropdowns() {
        List<Guest> guests = GuestDAO.getAllGuests();
        fieldGuest.setItems(FXCollections.observableArrayList(guests));
        availableRooms = RoomDAO.getAllRooms().stream()
                .filter(Room::isAvailable).toList();
        ObservableList<String> roomOptions = FXCollections.observableArrayList(
                availableRooms.stream()
                        .map(r -> "Room " + r.getRoomNumber() + " - " + r.getType() + " ($" + r.getPrice() + "/night)")
                        .toList()
        );
        fieldRoom.setItems(roomOptions);
        fieldStatus.setItems(FXCollections.observableArrayList("Active", "Cancelled", "Completed"));
        fieldStatus.setValue("Active");
        filterStatus.setItems(FXCollections.observableArrayList("All Status", "Active", "Cancelled", "Completed"));
        filterStatus.setValue("All Status");
        fieldCheckIn.setValue(LocalDate.now());
        fieldCheckOut.setValue(LocalDate.now().plusDays(1));
    }

    private void loadFromDatabase() {
        allBookings.clear();
        allBookings.addAll(BookingDAO.getAllBookings());
        updateBookingCount(allBookings.size());
    }

    private void setupTableSelection() {
        bookingsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                panelTitle.setText("Edit Booking #" + newVal.getId());
                fieldGuest.getItems().stream()
                        .filter(g -> g.getId() == newVal.getGuestId())
                        .findFirst().ifPresent(fieldGuest::setValue);
                fieldRoom.getItems().stream()
                        .filter(r -> r.startsWith("Room " + newVal.getRoomNumber()))
                        .findFirst().ifPresent(fieldRoom::setValue);

                fieldCheckIn.setValue(newVal.getCheckIn());
                fieldCheckOut.setValue(newVal.getCheckOut());
                fieldStatus.setValue(newVal.getStatus());
                totalPriceLabel.setText(String.format("$%.2f", newVal.getTotalPrice()));
                validationLabel.setText("");
            }
        });
    }

    @FXML
    protected void onRoomSelected() {
        int index = fieldRoom.getSelectionModel().getSelectedIndex();
        if (index >= 0 && index < availableRooms.size()) {
            selectedRoomPrice = availableRooms.get(index).getPrice();
            calculateTotal();
        }
    }

    @FXML
    protected void onDateChanged() {
        calculateTotal();
    }

    private void calculateTotal() {
        LocalDate checkIn  = fieldCheckIn.getValue();
        LocalDate checkOut = fieldCheckOut.getValue();
        if (checkIn != null && checkOut != null && checkOut.isAfter(checkIn) && selectedRoomPrice > 0) {
            long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
            double total = nights * selectedRoomPrice;
            totalPriceLabel.setText(String.format("$%.2f", total));
            nightsLabel.setText(nights + " night" + (nights != 1 ? "s" : "") + " x $" + selectedRoomPrice);
        } else {
            totalPriceLabel.setText("$0.00");
            nightsLabel.setText("0 nights");
        }
    }

    @FXML protected void onSearchClick()  { applyFilters(); }
    @FXML protected void onFilterChange() { applyFilters(); }

    @FXML
    protected void onClearSearch() {
        searchField.clear();
        filterStatus.setValue("All Status");
        bookingsTable.setItems(allBookings);
        updateBookingCount(allBookings.size());
    }

    private void applyFilters() {
        String search = searchField.getText().toLowerCase().trim();
        String status = filterStatus.getValue();

        ObservableList<Booking> filtered = allBookings.filtered(b -> {
            boolean matchSearch = search.isEmpty()
                    || b.getGuestName().toLowerCase().contains(search)
                    || String.valueOf(b.getRoomNumber()).contains(search);
            boolean matchStatus = status == null || status.equals("All Status") || b.getStatus().equals(status);
            return matchSearch && matchStatus;
        });

        bookingsTable.setItems(filtered);
        updateBookingCount(filtered.size());
    }

    @FXML
    protected void onAddBooking() {
        if (!validateForm()) return;

        int index = fieldRoom.getSelectionModel().getSelectedIndex();
        Room selectedRoom = availableRooms.get(index);
        Guest selectedGuest = fieldGuest.getValue();
        LocalDate checkIn  = fieldCheckIn.getValue();
        LocalDate checkOut = fieldCheckOut.getValue();
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double total = nights * selectedRoom.getPrice();

        if (BookingDAO.isRoomBooked(selectedRoom.getRoomNumber())) {
            validationLabel.setStyle("-fx-text-fill: #e94560;");
            validationLabel.setText("❌ Room is already booked!");
            return;
        }

        Booking booking = new Booking(0, selectedRoom.getRoomNumber(), selectedGuest.getId(),
                selectedGuest.getFullName(), selectedRoom.getType(),
                checkIn, checkOut, total, fieldStatus.getValue());

        if (BookingDAO.addBooking(booking)) {
            allBookings.add(booking);
            updateBookingCount(allBookings.size());
            validationLabel.setStyle("-fx-text-fill: #00ff88;");
            validationLabel.setText("✅ Booking created successfully!");
            onClearForm();
        } else {
            validationLabel.setStyle("-fx-text-fill: #e94560;");
            validationLabel.setText("❌ Failed to create booking.");
        }
    }

    @FXML
    protected void onSaveBooking() {
        Booking selected = bookingsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            validationLabel.setStyle("-fx-text-fill: #e94560;");
            validationLabel.setText("❌ Select a booking to edit first.");
            return;
        }
        if (!validateForm()) return;

        Guest selectedGuest = fieldGuest.getValue();
        int index = fieldRoom.getSelectionModel().getSelectedIndex();
        Room selectedRoom = index >= 0 ? availableRooms.get(index) : null;
        LocalDate checkIn  = fieldCheckIn.getValue();
        LocalDate checkOut = fieldCheckOut.getValue();
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);

        selected.setGuestId(selectedGuest.getId());
        selected.setGuestName(selectedGuest.getFullName());
        if (selectedRoom != null) {
            selected.setRoomNumber(selectedRoom.getRoomNumber());
            selected.setRoomType(selectedRoom.getType());
            selected.setTotalPrice(nights * selectedRoom.getPrice());
        }
        selected.setCheckIn(checkIn);
        selected.setCheckOut(checkOut);
        selected.setStatus(fieldStatus.getValue());

        if (BookingDAO.updateBooking(selected)) {
            bookingsTable.refresh();
            validationLabel.setStyle("-fx-text-fill: #00ff88;");
            validationLabel.setText("✅ Booking updated successfully!");
        } else {
            validationLabel.setStyle("-fx-text-fill: #e94560;");
            validationLabel.setText("❌ Failed to update booking.");
        }
    }

    @FXML
    protected void onDeleteBooking() {
        Booking selected = bookingsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            validationLabel.setStyle("-fx-text-fill: #e94560;");
            validationLabel.setText("❌ Select a booking to cancel first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Cancel Booking");
        confirm.setHeaderText("Cancel Booking #" + selected.getId() + "?");
        confirm.setContentText("This will mark the room as available again.");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (BookingDAO.deleteBooking(selected.getId(), selected.getRoomNumber())) {
                    allBookings.remove(selected);
                    onClearForm();
                    updateBookingCount(allBookings.size());
                    validationLabel.setStyle("-fx-text-fill: #00ff88;");
                    validationLabel.setText("✅ Booking cancelled.");
                } else {
                    validationLabel.setStyle("-fx-text-fill: #e94560;");
                    validationLabel.setText("❌ Failed to cancel booking.");
                }
            }
        });
    }

    @FXML
    protected void onClearForm() {
        panelTitle.setText("New Booking");
        fieldGuest.setValue(null);
        fieldRoom.setValue(null);
        fieldCheckIn.setValue(LocalDate.now());
        fieldCheckOut.setValue(LocalDate.now().plusDays(1));
        fieldStatus.setValue("Active");
        totalPriceLabel.setText("$0.00");
        nightsLabel.setText("0 nights");
        validationLabel.setText("");
        selectedRoomPrice = 0;
        bookingsTable.getSelectionModel().clearSelection();
    }

    private boolean validateForm() {
        validationLabel.setStyle("-fx-text-fill: #e94560;");
        if (fieldGuest.getValue() == null) { validationLabel.setText("❌ Please select a guest."); return false; }
        if (fieldRoom.getValue() == null)  { validationLabel.setText("❌ Please select a room.");  return false; }
        if (fieldCheckIn.getValue() == null)  { validationLabel.setText("❌ Check-in date is required.");  return false; }
        if (fieldCheckOut.getValue() == null) { validationLabel.setText("❌ Check-out date is required."); return false; }
        if (!fieldCheckOut.getValue().isAfter(fieldCheckIn.getValue())) {
            validationLabel.setText("❌ Check-out must be after check-in."); return false;
        }
        return true;
    }

    private void updateBookingCount(int count) {
        bookingCountLabel.setText("Showing " + count + " booking" + (count != 1 ? "s" : ""));
    }
}