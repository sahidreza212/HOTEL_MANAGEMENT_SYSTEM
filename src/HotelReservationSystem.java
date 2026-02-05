import java.sql.SQLException;
import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.Scanner;


public class HotelReservationSystem {
    private static final String url = "jdbc:mysql://localhost:3306/hotel_db";
    private static final String username ="root";
    private static final String password = "Sahid123@";

    public static void main(String[] args)throws ClassNotFoundException,SQLException {
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }

        try{
            Connection connection = DriverManager.getConnection(url,username,password);
            while (true){
                System.out.println();
                System.out.println("HOTEL MANAGEMENT SYSTEM ");
                Scanner scanner = new Scanner(System.in);
                System.out.println("1.Reserved a Room");
                System.out.println("2.View Reservations");
                System.out.println("3.Get Room Number");
                System.out.println("4.Update Reservations");
                System.out.println("5.Delete Reservations");
                System.out.println("0.Exit");
                System.out.print("Choose an option: ");
                int choice =scanner.nextInt();
                switch (choice){
                    case 1:
                        reserveRoom(connection,scanner);
                        break;
                    case 2:
                        viewReservations(connection);
                        break;
                    case 3:
                        getRoomNUmber(connection,scanner);
                        break;
                    case 4:
                        updateReservation(connection,scanner);
                        break;
                    case 5:
                        deleteReservation(connection,scanner);
                        break;
                    case 0:
                        exit();
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid Choice. Try again..");
                }
            }
        }catch (SQLException e){
            System.out.println(e.getMessage());
        }catch (InterruptedException e){
            throw new RuntimeException(e);
        }

    }
    private static void reserveRoom(Connection connection,Scanner scanner) throws SQLException{
        try{
            System.out.print("Enter guest name: ");
            String guestName = scanner.next();
           // System.out.println();
            System.out.print("Enter Room number: ");
            int roomNumber = scanner.nextInt();
            scanner.nextLine();

            //   System.out.println();
            System.out.print("Enter contact number: ");
            String contactNumber = scanner.nextLine();

            String sql = "Insert into reservations(guest_name,room_number,contact_number)"+"values(' "+ guestName + " ' ,"+ roomNumber +",' " + contactNumber+ " ')";
            try {
                Statement statement = connection.createStatement();
                {
                    int affectedRows = statement.executeUpdate(sql);
                    if (affectedRows > 0) {
                        System.out.println("Reservation Successful!!!");
                    }else {
                        System.out.println("Reservation Failed!!!");
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }catch (RuntimeException e){
            e.printStackTrace();
        }

    }
    private static void viewReservations(Connection connection)throws SQLException{
        String sql = "Select reservation_id,guest_name,room_number,contact_number,reservation_date From Reservations";
        try(Statement statement = connection.createStatement();
        ResultSet resultSet = statement.executeQuery(sql)){
            System.out.println("Current Reservation: ");

            System.out.println("--------------------+--------------------+--------------------+--------------------+---------------------------+");
            System.out.println("|   Reservation_Id  |     Guest_Name     |     Room_Number    |   Contact_Number   |      Reservation_Time     |" );
            System.out.println("--------------------+--------------------+--------------------+--------------------+---------------------------+");

            while (resultSet.next()){
                int reservationId = resultSet.getInt("reservation_id");
                String guestName = resultSet.getString("guest_name");
                int roomNumber = resultSet.getInt("room_number");
                String contactNumber = resultSet.getString("contact_number");
                String reservationDate = resultSet.getString("reservation_date");

                System.out.printf("| %-14s | %-17s | %-13s | %-20s | %-19s |\n",reservationId,guestName,roomNumber,contactNumber,reservationDate);
            }
            System.out.println("--------------------+--------------------+--------------------+--------------------+---------------------------+");
        }

    }
    private static void getRoomNUmber(Connection connection,Scanner scanner) throws SQLException{
        try{
            System.out.print("Enter reservation Id: ");
            int reservationId = scanner.nextInt();
            scanner.nextLine();
            System.out.print("Enter guest name: ");
            String guestName = scanner.nextLine();

            String sql = "Select room_number From reservations " +" Where reservation_id = "+reservationId+" AND guest_name =' "+guestName+"'";

            try(Statement statement  = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)){
                if(resultSet.next()){
                    int roomNumber = resultSet.getInt("room_number");
                    System.out.println("RoomNumber for ReservationID "+ reservationId + " and Guest "+guestName+ " is "+roomNumber);
                }else {
                    System.out.println("Reservation not found for this given Id and Guest ");
                }
            }catch (SQLException e){
                e.printStackTrace();
            }
        }catch (RuntimeException e ){
            e.printStackTrace();
        }
    }
    private static void updateReservation (Connection connection ,Scanner scanner){
        try{
            System.out.println("Enter reservationId to update : ");
            int reservationId = scanner.nextInt();
            if(!reservationExists (connection,reservationId)){
                System.out.print("Reservation not found for this given Id: ");
                return;
            }
            System.out.print("Enter the guest name : ");
            String newGuestName = scanner.next();
            System.out.print("Enter the room number : ");
            int newRoomNumber = scanner.nextInt();
            scanner.nextLine();
            System.out.print("Enter the contact number : ");
            String newContactNumber = scanner.nextLine();

            String sql = "UPDATE reservation SET guest_name = ' "+ newGuestName+ " ' ," + " room_number = "+ newRoomNumber+ ","+ "contact_number = ' " + newContactNumber+ ", "+ " WHERE reservation_id = "+reservationId;

            try(Statement statement = connection.createStatement()){
                int affectedRows = statement.executeUpdate(sql);
                if(affectedRows > 0){
                    System.out.println("Reservation update successfully!!!");
                }else {
                    System.out.println("Reservation failed!!!");
                }
            }
        }catch (SQLException e ){
            e.printStackTrace();
        }
    }
    private static void deleteReservation ( Connection connection,Scanner scanner){
        try{
            System.out.println("Enter reservation Id to delete : ");
            int reservationId = scanner.nextInt();
            if(!reservationExists(connection,reservationId)){
                System.out.println("Reservation not found for this given Id ");
                return;
            }
            String sql = "Delete from reservations WHERE reservation_id = "+ reservationId;

            try(Statement statement = connection.createStatement()){
                int affectedRows = statement.executeUpdate(sql);
                if(affectedRows > 0){
                    System.out.println("Reservation delete successfully!!!");
                }else {
                    System.out.println("Reservation delete failed!!!");
                }
            }

        }catch (SQLException e ){
            e.printStackTrace();
        }
    }
    private static  boolean reservationExists(Connection connection,int reservationId ){
        try{
            String sql = " SELECT reservation_id FROM reservations WHERE reservation_id = "+reservationId;
            try(Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)){
                return resultSet.next();
            }
        }catch (SQLException e ){
            e.printStackTrace();
            return false;
        }
    }
    public static void exit() throws InterruptedException{
        System.out.print("Exiting System ");
        int I = 5;
        while (I!=0){
            System.out.print(".");
            Thread.sleep(450);
            I--;
        }
        System.out.println();
        System.out.println("Thank you for using Hotel Reservation System !!!");
    }

}
