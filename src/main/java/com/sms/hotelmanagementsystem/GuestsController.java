package com.sms.hotelmanagementsystem;

import com.sms.hotelmanagementsystem.database.GuestDAO;
import com.sms.hotelmanagementsystem.model.Guest;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class GuestsController {

    @FXML private TableView<Guest> guestsTable;
    @FXML private TableColumn<Guest, Integer> colId;
    @FXML private TableColumn<Guest, String>  colFirstName;
    @FXML private TableColumn<Guest, String>  colLastName;
    @FXML private TableColumn<Guest, String>  colEmail;
    @FXML private TableColumn<Guest, String>  colPhone;
    @FXML private TableColumn<Guest, String>  colNationalId;

    @FXML private TextField searchField;
    @FXML private Label guestCountLabel;

    @FXML private Label panelTitle;
    @FXML private TextField fieldFirstName;
    @FXML private TextField fieldLastName;
    @FXML private TextField fieldEmail;
    @FXML private TextField fieldPhone;
    @FXML private TextField fieldNationalId;
    @FXML private Label validationLabel;

    private ObservableList<Guest> allGuests = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTable();
        loadFromDatabase();
        setupTableSelection();
    }

    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colNationalId.setCellValueFactory(new PropertyValueFactory<>("nationalId"));
        guestsTable.setItems(allGuests);
    }

    private void loadFromDatabase() {
        allGuests.clear();
        allGuests.addAll(GuestDAO.getAllGuests());
        updateGuestCount(allGuests.size());
    }

    private void setupTableSelection() {
        guestsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                panelTitle.setText("Edit Guest #" + newVal.getId());
                fieldFirstName.setText(newVal.getFirstName());
                fieldLastName.setText(newVal.getLastName());
                fieldEmail.setText(newVal.getEmail());
                fieldPhone.setText(newVal.getPhone());
                fieldNationalId.setText(newVal.getNationalId());
                validationLabel.setText("");
            }
        });
    }

    @FXML protected void onSearchClick() { applySearch(); }

    @FXML
    protected void onClearSearch() {
        searchField.clear();
        guestsTable.setItems(allGuests);
        updateGuestCount(allGuests.size());
    }

    private void applySearch() {
        String search = searchField.getText().toLowerCase().trim();
        ObservableList<Guest> filtered = allGuests.filtered(g ->
                search.isEmpty()
                        || g.getFirstName().toLowerCase().contains(search)
                        || g.getLastName().toLowerCase().contains(search)
                        || g.getEmail().toLowerCase().contains(search)
                        || g.getPhone().contains(search)
                        || g.getNationalId().toLowerCase().contains(search)
        );
        guestsTable.setItems(filtered);
        updateGuestCount(filtered.size());
    }

    @FXML
    protected void onAddGuest() {
        if (!validateForm()) return;

        if (GuestDAO.emailExists(fieldEmail.getText().trim(), 0)) {
            validationLabel.setStyle("-fx-text-fill: #e94560;");
            validationLabel.setText("❌ Email already exists!");
            return;
        }

        Guest guest = new Guest(
                fieldFirstName.getText().trim(),
                fieldLastName.getText().trim(),
                fieldEmail.getText().trim(),
                fieldPhone.getText().trim(),
                fieldNationalId.getText().trim()
        );

        if (GuestDAO.addGuest(guest)) {
            allGuests.add(guest);
            guestsTable.getSelectionModel().select(guest);
            updateGuestCount(allGuests.size());
            validationLabel.setStyle("-fx-text-fill: #00ff88;");
            validationLabel.setText("✅ Guest added successfully!");
        } else {
            validationLabel.setStyle("-fx-text-fill: #e94560;");
            validationLabel.setText("❌ Failed to save guest to database.");
        }
    }

    @FXML
    protected void onSaveGuest() {
        Guest selected = guestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            validationLabel.setStyle("-fx-text-fill: #e94560;");
            validationLabel.setText("❌ Select a guest to edit first.");
            return;
        }
        if (!validateForm()) return;

        if (GuestDAO.emailExists(fieldEmail.getText().trim(), selected.getId())) {
            validationLabel.setStyle("-fx-text-fill: #e94560;");
            validationLabel.setText("❌ Email already used by another guest!");
            return;
        }

        selected.setFirstName(fieldFirstName.getText().trim());
        selected.setLastName(fieldLastName.getText().trim());
        selected.setEmail(fieldEmail.getText().trim());
        selected.setPhone(fieldPhone.getText().trim());
        selected.setNationalId(fieldNationalId.getText().trim());

        if (GuestDAO.updateGuest(selected)) {
            guestsTable.refresh();
            validationLabel.setStyle("-fx-text-fill: #00ff88;");
            validationLabel.setText("✅ Guest updated successfully!");
        } else {
            validationLabel.setStyle("-fx-text-fill: #e94560;");
            validationLabel.setText("❌ Failed to update guest.");
        }
    }

    @FXML
    protected void onDeleteGuest() {
        Guest selected = guestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            validationLabel.setStyle("-fx-text-fill: #e94560;");
            validationLabel.setText("❌ Select a guest to delete first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Guest");
        confirm.setHeaderText("Delete " + selected.getFullName() + "?");
        confirm.setContentText("This will also delete all their bookings.");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (GuestDAO.deleteGuest(selected.getId())) {
                    allGuests.remove(selected);
                    onClearForm();
                    updateGuestCount(allGuests.size());
                    validationLabel.setStyle("-fx-text-fill: #00ff88;");
                    validationLabel.setText("✅ Guest deleted.");
                } else {
                    validationLabel.setStyle("-fx-text-fill: #e94560;");
                    validationLabel.setText("❌ Failed to delete guest.");
                }
            }
        });
    }

    @FXML
    protected void onClearForm() {
        panelTitle.setText("Guest Details");
        fieldFirstName.clear();
        fieldLastName.clear();
        fieldEmail.clear();
        fieldPhone.clear();
        fieldNationalId.clear();
        validationLabel.setText("");
        guestsTable.getSelectionModel().clearSelection();
    }

    private boolean validateForm() {
        validationLabel.setStyle("-fx-text-fill: #e94560;");

        String firstName  = fieldFirstName.getText().trim();
        String lastName   = fieldLastName.getText().trim();
        String email      = fieldEmail.getText().trim();
        String phone      = fieldPhone.getText().trim();
        String nationalId = fieldNationalId.getText().trim();

        if (firstName.isEmpty())  { validationLabel.setText("❌ First name is required."); return false; }
        if (lastName.isEmpty())   { validationLabel.setText("❌ Last name is required.");  return false; }
        if (email.isEmpty())      { validationLabel.setText("❌ Email is required.");      return false; }
        if (phone.isEmpty())      { validationLabel.setText("❌ Phone number is required.");return false; }
        if (nationalId.isEmpty()) { validationLabel.setText("❌ National ID is required."); return false; }


        String namePattern = "^[a-zA-Z\\s-]+$";
        if (!firstName.matches(namePattern)) {
            validationLabel.setText("❌ First name can only contain letters.");
            return false;
        }
        if (!lastName.matches(namePattern)) {
            validationLabel.setText("❌ Last name can only contain letters.");
            return false;
        }

        String emailPattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$";
        if (!email.matches(emailPattern)) {
            validationLabel.setText("❌ Please enter a valid email address.");
            return false;
        }

        String phonePattern = "^\\+?[0-9\\s-]{7,15}$";
        if (!phone.matches(phonePattern)) {
            validationLabel.setText("❌ Invalid phone number. Use digits, spaces, or dashes.");
            return false;
        }

        String idPattern = "^[a-zA-Z0-9\\s-]+$";
        if (!nationalId.matches(idPattern)) {
            validationLabel.setText("❌ National ID can only contain letters and numbers.");
            return false;
        }

        return true;
    }

    private void updateGuestCount(int count) {
        guestCountLabel.setText("Showing " + count + " guest" + (count != 1 ? "s" : ""));
    }
}