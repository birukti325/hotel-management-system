package com.sms.hotelmanagementsystem.database;

import com.sms.hotelmanagementsystem.model.Booking;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    public static List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        String sql = """
                SELECT b.id, b.room_number, b.guest_id,
                       CONCAT(g.first_name, ' ', g.last_name) AS guest_name,
                       r.type AS room_type,
                       b.check_in, b.check_out, b.total_price, b.status
                FROM bookings b
                JOIN guests g ON b.guest_id = g.id
                JOIN rooms r ON b.room_number = r.room_number
                ORDER BY b.check_in DESC
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                bookings.add(new Booking(
                        rs.getInt("id"),
                        rs.getInt("room_number"),
                        rs.getInt("guest_id"),
                        rs.getString("guest_name"),
                        rs.getString("room_type"),
                        rs.getDate("check_in").toLocalDate(),
                        rs.getDate("check_out").toLocalDate(),
                        rs.getDouble("total_price"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    public static boolean addBooking(Booking booking) {
        String sql = "INSERT INTO bookings (room_number, guest_id, check_in, check_out, total_price, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, booking.getRoomNumber());
            stmt.setInt(2, booking.getGuestId());
            stmt.setDate(3, Date.valueOf(booking.getCheckIn()));
            stmt.setDate(4, Date.valueOf(booking.getCheckOut()));
            stmt.setDouble(5, booking.getTotalPrice());
            stmt.setString(6, booking.getStatus());
            stmt.executeUpdate();
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) booking.setId(keys.getInt(1));
            updateRoomStatusFromBooking(booking.getRoomNumber(), booking.getStatus());
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean updateBooking(Booking booking) {
        String sql = "UPDATE bookings SET room_number=?, guest_id=?, check_in=?, check_out=?, total_price=?, status=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, booking.getRoomNumber());
            stmt.setInt(2, booking.getGuestId());
            stmt.setDate(3, Date.valueOf(booking.getCheckIn()));
            stmt.setDate(4, Date.valueOf(booking.getCheckOut()));
            stmt.setDouble(5, booking.getTotalPrice());
            stmt.setString(6, booking.getStatus());
            stmt.setInt(7, booking.getId());
            stmt.executeUpdate();
            updateRoomStatusFromBooking(booking.getRoomNumber(), booking.getStatus());
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteBooking(int id, int roomNumber) {
        String sql = "DELETE FROM bookings WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
            RoomDAO.setRoomAvailability(roomNumber, true);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean isRoomBooked(int roomNumber) {
        String sql = "SELECT id FROM bookings WHERE room_number=? AND status='Active'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, roomNumber);
            return stmt.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    private static void updateRoomStatusFromBooking(int roomNumber, String bookingStatus) {
        boolean isAvailable = !bookingStatus.equals("Active");
        RoomDAO.setRoomAvailability(roomNumber, isAvailable);
    }
}