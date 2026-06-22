package com.sms.hotelmanagementsystem;

import com.sms.hotelmanagementsystem.database.RoomDAO;
import com.sms.hotelmanagementsystem.model.Room;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class RoomsController {

    @FXML private TableView<Room> roomsTable;
    @FXML private TableColumn<Room, Integer> colNumber;
    @FXML private TableColumn<Room, String>  colType;
    @FXML private TableColumn<Room, Double>  colPrice;
    @FXML private TableColumn<Room, String>  colStatus;
    @FXML private TableColumn<Room, Integer> colFloor;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterType;
    @FXML private ComboBox<String> filterStatus;
    @FXML private Label roomCountLabel;

    @FXML private Label panelTitle;
    @FXML private TextField fieldRoomNumber;
    @FXML private ComboBox<String> fieldType;
    @FXML private TextField fieldFloor;
    @FXML private TextField fieldPrice;
    @FXML private ComboBox<String> fieldStatus;
    @FXML private Label validationLabel;

    private ObservableList<Room> allRooms = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTable();
        setupDropdowns();
        loadFromDatabase();
        setupTableSelection();
    }

    private void setupTable() {
        colNumber.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colFloor.setCellValueFactory(new PropertyValueFactory<>("floor"));

        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colPrice.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                setText(empty || price == null ? null : String.format("$%.2f", price));
            }
        });

        colStatus.setCellValueFactory(new PropertyValueFactory<>("statusText"));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    setStyle(status.equals("Available")
                            ? "-fx-text-fill: #00ff88; -fx-font-weight: bold;"
                            : "-fx-text-fill: #e94560; -fx-font-weight: bold;");
                }
            }
        });

        roomsTable.setItems(allRooms);
    }

    private void setupDropdowns() {
        ObservableList<String> types = FXCollections.observableArrayList(
                "Single", "Double", "Twin", "Suite", "Deluxe", "Penthouse");
        fieldType.setItems(types);
        filterType.setItems(FXCollections.observableArrayList("All Types", "Single", "Double", "Twin", "Suite", "Deluxe", "Penthouse"));
        filterType.setValue("All Types");

        fieldStatus.setItems(FXCollections.observableArrayList("Available", "Occupied"));
        filterStatus.setItems(FXCollections.observableArrayList("All Status", "Available", "Occupied"));
        filterStatus.setValue("All Status");
    }

    private void loadFromDatabase() {
        allRooms.clear();
        allRooms.addAll(RoomDAO.getAllRooms());
        updateRoomCount(allRooms.size());
    }

    private void setupTableSelection() {
        roomsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                panelTitle.setText("Edit Room " + newVal.getRoomNumber());
                fieldRoomNumber.setText(String.valueOf(newVal.getRoomNumber()));
                fieldType.setValue(newVal.getType());
                fieldFloor.setText(String.valueOf(newVal.getFloor()));
                fieldPrice.setText(String.valueOf(newVal.getPrice()));
                fieldStatus.setValue(newVal.isAvailable() ? "Available" : "Occupied");
                validationLabel.setText("");
            }
        });
    }

    @FXML protected void onSearchClick() { applyFilters(); }

    @FXML
    protected void onClearSearch() {
        searchField.clear();
        filterType.setValue("All Types");
        filterStatus.setValue("All Status");
        roomsTable.setItems(allRooms);
        updateRoomCount(allRooms.size());
    }

    @FXML protected void onFilterChange() { applyFilters(); }

    private void applyFilters() {
        String search = searchField.getText().toLowerCase().trim();
        String type = filterType.getValue();
        String status = filterStatus.getValue();

        ObservableList<Room> filtered = allRooms.filtered(room -> {
            boolean matchSearch = search.isEmpty()
                    || String.valueOf(room.getRoomNumber()).contains(search)
                    || room.getType().toLowerCase().contains(search);
            boolean matchType   = type == null || type.equals("All Types") || room.getType().equals(type);
            boolean matchStatus = status == null || status.equals("All Status")
                    || (status.equals("Available") && room.isAvailable())
                    || (status.equals("Occupied") && !room.isAvailable());
            return matchSearch && matchType && matchStatus;
        });

        roomsTable.setItems(filtered);
        updateRoomCount(filtered.size());
    }

    @FXML
    protected void onAddRoom() {
        if (!validateForm()) return;
        int number = Integer.parseInt(fieldRoomNumber.getText().trim());

        if (RoomDAO.roomExists(number)) {
            validationLabel.setText("❌ Room number already exists!");
            return;
        }

        Room newRoom = new Room(number, fieldType.getValue(),
                Double.parseDouble(fieldPrice.getText().trim()),
                fieldStatus.getValue().equals("Available"),
                Integer.parseInt(fieldFloor.getText().trim()));

        if (RoomDAO.addRoom(newRoom)) {
            allRooms.add(newRoom);
            roomsTable.getSelectionModel().select(newRoom);
            updateRoomCount(allRooms.size());
            validationLabel.setStyle("-fx-text-fill: #00ff88;");
            validationLabel.setText("✅ Room added successfully!");
        } else {
            validationLabel.setStyle("-fx-text-fill: #e94560;");
            validationLabel.setText("❌ Failed to save room to database.");
        }
    }

    @FXML
    protected void onSaveRoom() {
        Room selected = roomsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            validationLabel.setStyle("-fx-text-fill: #e94560;");
            validationLabel.setText("❌ Select a room to edit first.");
            return;
        }
        if (!validateForm()) return;

        selected.setRoomNumber(Integer.parseInt(fieldRoomNumber.getText().trim()));
        selected.setType(fieldType.getValue());
        selected.setFloor(Integer.parseInt(fieldFloor.getText().trim()));
        selected.setPrice(Double.parseDouble(fieldPrice.getText().trim()));
        selected.setAvailable(fieldStatus.getValue().equals("Available"));

        if (RoomDAO.updateRoom(selected)) {
            roomsTable.refresh();
            validationLabel.setStyle("-fx-text-fill: #00ff88;");
            validationLabel.setText("✅ Room updated successfully!");
        } else {
            validationLabel.setStyle("-fx-text-fill: #e94560;");
            validationLabel.setText("❌ Failed to update room in database.");
        }
    }

    @FXML
    protected void onDeleteRoom() {
        Room selected = roomsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            validationLabel.setStyle("-fx-text-fill: #e94560;");
            validationLabel.setText("❌ Select a room to delete first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Room");
        confirm.setHeaderText("Delete Room " + selected.getRoomNumber() + "?");
        confirm.setContentText("This action cannot be undone.");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (RoomDAO.deleteRoom(selected.getRoomNumber())) {
                    allRooms.remove(selected);
                    onClearForm();
                    updateRoomCount(allRooms.size());
                    validationLabel.setStyle("-fx-text-fill: #00ff88;");
                    validationLabel.setText("✅ Room deleted.");
                } else {
                    validationLabel.setStyle("-fx-text-fill: #e94560;");
                    validationLabel.setText("❌ Failed to delete room from database.");
                }
            }
        });
    }

    @FXML
    protected void onClearForm() {
        panelTitle.setText("Room Details");
        fieldRoomNumber.clear();
        fieldType.setValue(null);
        fieldFloor.clear();
        fieldPrice.clear();
        fieldStatus.setValue(null);
        validationLabel.setText("");
        roomsTable.getSelectionModel().clearSelection();
    }

    private boolean validateForm() {
        validationLabel.setStyle("-fx-text-fill: #e94560;");
        if (fieldRoomNumber.getText().trim().isEmpty()) { validationLabel.setText("❌ Room number is required."); return false; }
        try { Integer.parseInt(fieldRoomNumber.getText().trim()); } catch (NumberFormatException e) { validationLabel.setText("❌ Room number must be a number."); return false; }
        if (fieldType.getValue() == null) { validationLabel.setText("❌ Please select a room type."); return false; }
        if (fieldFloor.getText().trim().isEmpty()) { validationLabel.setText("❌ Floor is required."); return false; }
        try { Integer.parseInt(fieldFloor.getText().trim()); } catch (NumberFormatException e) { validationLabel.setText("❌ Floor must be a number."); return false; }
        if (fieldPrice.getText().trim().isEmpty()) { validationLabel.setText("❌ Price is required."); return false; }
        try { Double.parseDouble(fieldPrice.getText().trim()); } catch (NumberFormatException e) { validationLabel.setText("❌ Price must be a valid number."); return false; }
        if (fieldStatus.getValue() == null) { validationLabel.setText("❌ Please select a status."); return false; }
        return true;
    }

    private void updateRoomCount(int count) {
        roomCountLabel.setText("Showing " + count + " room" + (count != 1 ? "s" : ""));
    }
}