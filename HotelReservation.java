import java.sql.*;
import java.util.Scanner;


public class HotelReservation {

            private static final String url = "";
            private static final String username = "";
            private static final String password = "";

            public static void main() throws ClassNotFoundException, SQLException {

                try {
                    Class.forName("com.mysql.cj.jdbc.Driver");
                    System.out.println("connection established ");
                } catch (ClassNotFoundException e) {
                    System.out.println(" failed " + e.getMessage());
                }

                try {
                    Connection con = DriverManager.getConnection(url, username, password);
                    while (true) {
                        System.out.println();
                        System.out.println("Hotel Management System ");
                        Scanner scanner = new Scanner(System.in);
                        System.out.println("1. Reserve a room");
                        System.out.println("2. View Reservations");
                        System.out.println("3. Get Room Number");
                        System.out.println("4. Update Reservations");
                        System.out.println("5. Delete Reservations");
                        System.out.println("0. Exit");
                        System.out.print("Choose an option: ");
                        int choice = scanner.nextInt();
                        switch (choice) {
                            case 1:
                                reserveRoom(con, scanner);
                                break;
                            case 2:
                                viewReservations(con);
                                break;
                            case 3:
                                getRoomNumber(con, scanner);
                                break;
                            case 4:
                                updateReservations(con, scanner);
                                break;
                            case 5:
                                deleteReservation(con, scanner);
                                break;
                            case 0:
                                exit();
                                scanner.close();
                                return;
                            default:
                                System.out.println("Invlaid choice , try again");

                        }

                    }
                } catch (SQLException e) {
                    System.out.println(e.getMessage());
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }

            private static void reserveRoom(Connection con, Scanner scanner) {
                try {
                    scanner.nextLine();
                    System.out.println("Enter Guest Name : ");
                    String guestName = scanner.nextLine();




                    System.out.println("Enter Contact Number : ");
                    String contactNumber = scanner.next();

                    int roomNumber;
                    roomNumber = generateRoomNumber(con);

                    if (roomNumber == -1) {
                        System.out.println("No rooms available!");
                        return;
                    }

                    String sql = "INSERT INTO reservations " +
                            "(guest_name, room_number, contact_number) VALUES (?, ?, ?)";

                    try (PreparedStatement ps = con.prepareStatement(
                            sql, Statement.RETURN_GENERATED_KEYS)) {

                        ps.setString(1, guestName);
                        ps.setInt(2, roomNumber);
                        ps.setString(3, contactNumber);

                        int rows = ps.executeUpdate();

                        if (rows > 0) {

                            ResultSet rs = ps.getGeneratedKeys();

                            if (rs.next()) {
                                int reservationId = rs.getInt(1);

                                System.out.println("\nReservation Successful!");
                                System.out.println("Reservation ID: " + reservationId);
                                System.out.println("Guest Name: " + guestName);
                                System.out.println("Room Number: " + roomNumber);
                            }
                        }
                    }

                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }



            private static void viewReservations(Connection connection) throws SQLException {
                String sql = "SELECT reservation_id, guest_name, room_number, contact_number, reservation_date FROM reservations";

                try (Statement statement = connection.createStatement();
                     ResultSet resultSet = statement.executeQuery(sql)) {

                    System.out.println("Current Reservations:");
                    System.out.println("+----------------+-----------------+---------------+----------------------+-------------------------+");
                    System.out.println("| Reservation ID | Guest           | Room Number   | Contact Number      | Reservation Date        |");
                    System.out.println("+----------------+-----------------+---------------+----------------------+-------------------------+");

                    while (resultSet.next()) {
                        int reservationId = resultSet.getInt("reservation_id");
                        String guestName = resultSet.getString("guest_name");
                        int roomNumber = resultSet.getInt("room_number");
                        String contactNumber = resultSet.getString("contact_number");
                        String reservationDate = resultSet.getTimestamp("reservation_date").toString();

                        // Format and display the reservation data in a table-like format
//                        System.out.printf("| %-14d | %-15s | %-13d | %-20s | %-19s   |\n",
//                                reservationId, guestName, roomNumber, contactNumber, reservationDate);
                    }

                    System.out.println("+----------------+-----------------+---------------+----------------------+-------------------------+");
                }
            }

            private static void getRoomNumber(Connection connection, Scanner scanner) {
                try {
                    System.out.print("Enter reservation ID: ");
                    int reservationId = scanner.nextInt();
                    System.out.print("Enter guest name: ");
                    String guestName = scanner.next();

                    String sql = "SELECT room_number FROM reservations " +
                            "WHERE reservation_id = " + reservationId +
                            " AND guest_name = '" + guestName + "'";

                    try (Statement statement = connection.createStatement();
                         ResultSet resultSet = statement.executeQuery(sql)) {

                        if (resultSet.next()) {
                            int roomNumber = resultSet.getInt("room_number");
                            System.out.println("Room number for Reservation ID " + reservationId +
                                    " and Guest " + guestName + " is: " + roomNumber);
                        } else {
                            System.out.println("Reservation not found for the given ID and guest name.");
                        }
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }




            private static void updateReservations(Connection connection, Scanner scanner) {
                try {
                    System.out.print("Enter reservation ID to update: ");
                    int reservationId = scanner.nextInt();
                    scanner.nextLine(); // Consume the newline character

                    if (!reservationExists(connection, reservationId)) {
                        System.out.println("Reservation not found for the given ID.");
                        return;
                    }

                    System.out.print("Enter new guest name: ");
                    String newGuestName = scanner.nextLine();
                    System.out.print("Enter new room number: ");
                    int newRoomNumber = scanner.nextInt();
                    System.out.print("Enter new contact number: ");
                    String newContactNumber = scanner.next();

                    String sql = "UPDATE reservations SET guest_name = '" + newGuestName + "', " +
                            "room_number = " + newRoomNumber + ", " +
                            "contact_number = '" + newContactNumber + "' " +
                            "WHERE reservation_id = " + reservationId;

                    try (Statement statement = connection.createStatement()) {
                        int affectedRows = statement.executeUpdate(sql);

                        if (affectedRows > 0) {
                            System.out.println("Reservation updated successfully!");
                        } else {
                            System.out.println("Reservation update failed.");
                        }
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

            private static void deleteReservation(Connection connection, Scanner scanner) {
                try {
                    System.out.print("Enter reservation ID to delete: ");
                    int reservationId = scanner.nextInt();

                    if (!reservationExists(connection, reservationId)) {
                        System.out.println("Reservation not found for the given ID.");
                        return;
                    }

                    String sql = "DELETE FROM reservations WHERE reservation_id = " + reservationId;

                    try (Statement statement = connection.createStatement()) {
                        int affectedRows = statement.executeUpdate(sql);

                        if (affectedRows > 0) {
                            System.out.println("Reservation deleted successfully!");
                        } else {
                            System.out.println("Reservation deletion failed.");
                        }
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

            private static boolean reservationExists(Connection connection, int reservationId) {
                try {
                    String sql = "SELECT reservation_id FROM reservations WHERE reservation_id = " + reservationId;

                    try (Statement statement = connection.createStatement();
                         ResultSet resultSet = statement.executeQuery(sql)) {

                        return resultSet.next(); // If there's a result, the reservation exists
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                    return false; // Handle database errors as needed
                }
            }

            private static int generateRoomNumber(Connection con)
                    throws SQLException {

                for (int room = 101; room <= 110; room++) {

                    String sql = "SELECT COUNT(*) FROM reservations WHERE room_number = ?";

                    try (PreparedStatement ps = con.prepareStatement(sql)) {

                        ps.setInt(1, room);

                        ResultSet rs = ps.executeQuery();

                        rs.next();

                        if (rs.getInt(1) == 0) {
                            return room;
                        }
                    }
                }

                return -1;
            }


            public static void exit() throws InterruptedException {
                System.out.print("Exiting System");
                int i = 5;
                while(i!=0){
                    System.out.print(".");
                    Thread.sleep(1000);
                    i--;
                }
                System.out.println();
                System.out.println("ThankYou For Using Hotel Reservation System!!!");
            }
        }


