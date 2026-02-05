import java.sql.*;
import java.util.Scanner;

public class Main {

    private static final String url = "jdbc:mysql://localhost:3306/hotel_db";
    private static final String username = "root";
    private static final String password = "Sahid123@";

    public static void main(String[] args) {

        try (Connection connection = DriverManager.getConnection(url, username, password);
             Scanner scanner = new Scanner(System.in)) {

            Class.forName("com.mysql.cj.jdbc.Driver");

            while (true) {
                System.out.println("\n===== HOTEL MANAGEMENT SYSTEM =====");
                System.out.println("1. Reserve a Room");
                System.out.println("2. View Reservations");
                System.out.println("3. Get Room Number");
                System.out.println("4. Update Reservation");
                System.out.println("5. Delete Reservation");
                System.out.println("0. Exit");
                System.out.print("Choose an option: ");

                int choice = scanner.nextInt();
                scanner.nextLine();  // Fix nextLine issue

                switch (choice) {
                    case 1:
                        reserveRoom(connection, scanner);
                        break;
                    case 2:
                        viewReservations(connection);
                        break;
                    case 3:
                        getRoomNumber(connection, scanner);
                        break;
                    case 4:
                        updateReservation(connection, scanner);
                        break;
                    case 5:
                        deleteReservation(connection, scanner);
                        break;
                    case 0:
                        exit();
                        return;
                    default:
                        System.out.println("Invalid choice! Try again.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ========================= RESERVE ROOM ===========================
    private static void reserveRoom(Connection connection, Scanner scanner) {
        try {
            System.out.print("Enter guest name: ");
            String guestName = scanner.nextLine();

            System.out.print("Enter room number: ");
            int roomNumber = scanner.nextInt();
            scanner.nextLine();

            System.out.print("Enter contact number: ");
            String contactNumber = scanner.nextLine();

            String sql = "INSERT INTO reservations (guest_name, room_number, contact_number) VALUES (?, ?, ?)";

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, guestName);
                ps.setInt(2, roomNumber);
                ps.setString(3, contactNumber);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println("Room reserved successfully!");
                } else {
                    System.out.println("Reservation failed.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ======================== VIEW RESERVATIONS ========================
    private static void viewReservations(Connection connection) throws SQLException {

        String sql = "SELECT reservation_id, guest_name, room_number, contact_number, reservation_date FROM reservations";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n------------------- CURRENT RESERVATIONS -------------------");
            System.out.printf("%-15s %-20s %-15s %-20s %-20s\n",
                    "Reservation ID", "Guest Name", "Room Number", "Contact Number", "Reservation Date");
            System.out.println("-------------------------------------------------------------");

            while (rs.next()) {
                System.out.printf("%-15d %-20s %-15d %-20s %-20s\n",
                        rs.getInt("reservation_id"),
                        rs.getString("guest_name"),
                        rs.getInt("room_number"),
                        rs.getString("contact_number"),
                        rs.getString("reservation_date"));
            }
        }
    }

    // ========================== GET ROOM NUMBER ========================
    private static void getRoomNumber(Connection connection, Scanner scanner) throws SQLException {

        System.out.print("Enter reservation ID: ");
        int reservationId = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter guest name: ");
        String guestName = scanner.nextLine();

        String sql = "SELECT room_number FROM reservations WHERE reservation_id = ? AND guest_name = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            ps.setString(2, guestName);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Room Number: " + rs.getInt("room_number"));
            } else {
                System.out.println("No reservation found.");
            }
        }
    }

    // ========================== UPDATE RESERVATION ======================
    private static void updateReservation(Connection connection, Scanner scanner) throws SQLException {

        System.out.print("Enter reservation ID to update: ");
        int reservationId = scanner.nextInt();
        scanner.nextLine();

        if (!reservationExists(connection, reservationId)) {
            System.out.println("Reservation not found.");
            return;
        }

        System.out.print("Enter new guest name: ");
        String guestName = scanner.nextLine();

        System.out.print("Enter new room number: ");
        int roomNumber = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter new contact number: ");
        String contactNumber = scanner.nextLine();

        String sql = "UPDATE reservations SET guest_name = ?, room_number = ?, contact_number = ? WHERE reservation_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, guestName);
            ps.setInt(2, roomNumber);
            ps.setString(3, contactNumber);
            ps.setInt(4, reservationId);

            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println("Reservation updated successfully!");
            else
                System.out.println("Update failed.");
        }
    }

    // ========================== DELETE RESERVATION ======================
    private static void deleteReservation(Connection connection, Scanner scanner) throws SQLException {

        System.out.print("Enter reservation ID to delete: ");
        int reservationId = scanner.nextInt();

        if (!reservationExists(connection, reservationId)) {
            System.out.println("Reservation not found.");
            return;
        }

        String sql = "DELETE FROM reservations WHERE reservation_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, reservationId);

            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println("Reservation deleted successfully!");
            else
                System.out.println("Delete failed.");
        }
    }

    // ========================== CHECK RESERVATION EXISTS =================
    private static boolean reservationExists(Connection connection, int reservationId) throws SQLException {

        String sql = "SELECT reservation_id FROM reservations WHERE reservation_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }

    // =========================== EXIT METHOD =============================
    public static void exit() throws InterruptedException {
        System.out.println("\nExiting System...");
        for (int i = 5; i > 0; i--) {
            System.out.print(".");
            Thread.sleep(400);
        }
        System.out.println("\nThank you for using Hotel Reservation System!");
    }
}
