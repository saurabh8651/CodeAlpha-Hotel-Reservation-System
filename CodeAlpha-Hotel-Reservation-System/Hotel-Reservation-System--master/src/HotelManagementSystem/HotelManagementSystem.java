package HotelManagementSystem;

import java.sql.*;
import java.util.Scanner;

public class HotelManagementSystem {

    public static final String url = "jdbc:postgresql://localhost:5432/Hotel_Db";

    public static final String username = "postgres";

    public static final String password = "8651";

    public static void main(String[] args) throws ClassNotFoundException,SQLException{
        try{
            Class.forName("com.postgresql.cj.jdbc.Driver");
        }catch(ClassNotFoundException e){
            System.out.println(e.getMessage());
        }
        try{
            Connection connection = DriverManager.getConnection(url,username,password);
            while(true){
                Scanner scanner = new Scanner(System.in);
                System.out.println();
                System.out.println("HOTEL MANAGEMENT SYSTEM");
                System.out.println("1. Reserve a room");
                System.out.println("2. View Reservation");
                System.out.println("3. Get Room Number");
                System.out.println("4. Update Reservations");
                System.out.println("5. Delete Reservations");
                System.out.println("6. Exit");
                System.out.print("Enter Your Choice :");
                int Choice = scanner.nextInt();
                switch (Choice){
                    case 1:
                        reserveRoom(connection,scanner);
                        break;
                    case 2:
                        viewReservations(connection);
                        break;
                    case 3:
                        getRoomNumber(connection,scanner);
                        break;
                    case 4:
                        updateReservation(connection,scanner);
                        break;
                    case 5:
                        deleteReservation(connection,scanner);
                        break;
                    case 6:
                        exit();
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid Choice. Try Again");
                }
            }
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
        catch(InterruptedException e){
            throw new RuntimeException(e);
        }

    }
    private static void reserveRoom(Connection connection,Scanner scanner){
        try{
            System.out.print("Enter guest name :");
            String guestName = scanner.next();
            scanner.nextLine();
            System.out.print("Enter room number :");
            int roomNumber = scanner.nextInt();
            System.out.println("Enter contact number :");
            String contactNumber = scanner.next();

            String query = "insert into reservations(guest_name,room_number,contact_number)" +
                    "values('" + guestName + "'," + roomNumber + ", '" + contactNumber + "')";
            try(Statement statement = connection.createStatement()) {
                int affectedRows = statement.executeUpdate(query);
                if (affectedRows > 0) {
                    System.out.println("Reservation Successfully");
                } else {
                    System.out.println("Reservation Failed.");
                }
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
    }

    private static void viewReservations(Connection connection) throws SQLException{
        String query = "select reservation_id,guest_name,room_number,contact_number,reservation_date from reservations";
        try(Statement statement = connection.createStatement()){
            ResultSet resultSet = statement.executeQuery(query);

            System.out.println("Current Reservations :");
            System.out.println("+----------------+---------------+-------------+--------------------+--------------------+");
            System.out.println("| Reservation ID |    Guest      | Room Number | Conatct Number     | Reservation Date   |");
            System.out.println("+----------------+---------------+-------------+--------------------+--------------------+");

            while(resultSet.next()){
                int  reservationId = resultSet.getInt("reservation_id");
                String guestName = resultSet.getString("guest_name");
                int roomNumber = resultSet.getInt("room_number");
                String contactNumber = resultSet.getString("contact_number");
                String reservationDate = resultSet.getTimestamp("reservation_date").toString();

                System.out.printf("| %16d | %15s | %13d | %20s | %20s |\n,",
                        reservationId,guestName,roomNumber,contactNumber,reservationDate);


            }
            System.out.println("+----------------+---------------+-------------+--------------------+--------------------+");

        }
    }
    private static void getRoomNumber(Connection connection,Scanner scanner){
        try{
            System.out.println("Enter Reservation ID");
            int ID = scanner.nextInt();
            System.out.println("Enter Guest Name");
            String name = scanner.next();

            String query = "select room_number from reservations " + "where reservation_id = " + ID + " and guest_name = '" + name + "' ";

            try(Statement statement = connection.createStatement()){
                ResultSet resultSet = statement.executeQuery(query);

                if (resultSet.next()) {
                    int roomNumber = resultSet.getInt("room_number");
                    System.out.println("Room number for Reservation ID " + ID +
                            "and Guest " + name + " is: " + roomNumber);
                } else {
                    System.out.println(" Reservation not found for the given ID and guest name.");
                    }
                }
            }catch (SQLException e){
                e.printStackTrace();
            }

    }

    private static void updateReservation(Connection connection,Scanner scanner){
        try{
            System.out.print("Enter Reservation ID to update: ");
            int reservationId = scanner.nextInt();
            scanner.nextLine();

            if (!reservationExists(connection, reservationId)) {
                System.out.println("Reservation not found for the given ID. ");
                return;
            }
            System.out.print("Enter new guest name : ");
            String guestName = scanner.nextLine();
            System.out.print("Enter new room number : ");
            int roomNumber = scanner.nextInt();
            System.out.print("Enter new contact number : ");
            String contactNumber = scanner.next();

            String query = "update reservations set guest_name = '" + guestName +
                    "', " + "room_number = " + roomNumber + ", " +
                    "contact_number = '" + contactNumber + "' " +
                    "where reservation_id = " + reservationId;

            try(Statement statement = connection.createStatement()){
                int affectRows = statement.executeUpdate(query);

                if(affectRows > 0){
                    System.out.println("Reservation updated successfully!");

                }else{
                    System.out.println("Reservation update failed.");
                }

            }
        }catch(SQLException e){
            e.printStackTrace();
        }

    }
    private static void deleteReservation(Connection connection,Scanner scanner){
        try{
            System.out.print("Enter reservation ID to delete : ");
            int ID = scanner.nextInt();

            if(!reservationExists(connection,ID)){
                System.out.println("Reservation not found for the given Id.");
                return;
            }

            String query = "delete from reservations where reservation_id = " + ID;

            try(Statement statement = connection.createStatement()){
                int affectRows  = statement.executeUpdate(query);

                if(affectRows > 0){
                    System.out.println("Reservation deletion successfully");
                }else{
                    System.out.println("Reservation deletion failed");
                }
            }
        }catch(SQLException e){
            e.printStackTrace();
        }

    }
    private static boolean reservationExists(Connection connection,int ID){
        try{
            String query = "select reservation_id from reservations where reservation_id = " + ID;

            try(Statement statement = connection.createStatement()){
                ResultSet resultSet = statement.executeQuery(query) ;

                return resultSet.next();
            }
        }catch(SQLException e){
            e.printStackTrace();
            return false;
        }
    }

    public  static void exit() throws InterruptedException{
        System.out.print("Exiting System");
        int i = 5;
        while(i!=0){
            System.out.print(".");
            Thread.sleep(450);
            i--;
        }
        System.out.println();
        System.out.println("ThankYou for using Hotel Reservation System !! ");

    }



}
