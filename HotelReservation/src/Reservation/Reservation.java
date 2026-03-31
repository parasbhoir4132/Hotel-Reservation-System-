package Reservation;

import java.sql.Connection;


import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Reservation {
	
	
	
private static final String url ="jdbc:mysql://localhost:3306/hotel_db";
	
	private static final  String username = "root";
	
	private static final  String password="Root@123";
	
	public static void main (String[] arg)  throws ClassNotFoundException, SQLException, InterruptedException{
		
		
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
//			System.out.println("Driver connection successfully...");
		}
		catch(ClassNotFoundException e) {
		  System.out.println(e.getMessage());
		}
		
		try {
		Connection connection = DriverManager.getConnection(url , username , password);
//		System.out.println("Mysql connection successfully..");
		
		while(true) {
			System.out.println();
			System.out.println("HOTEL MANAGEMENT SYSTEM");
			Scanner scanner = new Scanner(System.in);
			System.out.println("1. Reserve a room");
			System.out.println("2. View Reservation");
			System.out.println("3. Get Room Number");
			System.out.println("4. Update Reservation");
			System.out.println("5. Delete Reservation");
			System.out.println("0. Exit");
			System.out.println("Choose an Option: ");
			
			int choice = scanner.nextInt();
			
		    switch(choice) {
		    case 1 :
		    	reserveRoom(connection , scanner);
		        break;
		    case 2 :
                viewReservations(connection);
		    	break;
		    case 3:
		        getRoomNumber(connection , scanner);
		        break;
		    case 4 :
		    	updateReservation(connection , scanner);
		    	break;
		    case 5 :
		    	deleteReservation(connection, scanner);
		    	break;
		    case 0 :
		    exit();
		   scanner.close();
		   return;
		   default:
			   System.out.println("Invalid choice . try again");
		    }
		   
		    
		}
		
		}
		catch(SQLException e) {
			System.out.println(e.getMessage());
		}
			
	}
	
	
	private static void reserveRoom(Connection connection , Scanner scanner) {
		
		try {
			System.out.println("Enter Guest name:" );
			String guestName = scanner.next();
			scanner.nextLine();
			System.out.println("Enter Room Number:");
			int roomNumber = scanner.nextInt();
			System.out.println("Enter Contact Number:");
			String contactNumber = scanner.next();
			
			String sql = "INSERT INTO reservations(guest_name ,room_number , contact_number) " + "VALUES('" + guestName + "' , " + roomNumber + ", '" + contactNumber + "')";
			
			try(Statement statement = connection.createStatement()){
				int affectedRows = statement.executeUpdate(sql);
				
				if(affectedRows > 0 ) {
					System.out.println("Reservation Successful !");
				}else {
					System.out.println("Reservation Failed");
				}
			}
			catch(SQLException e) {
				e.printStackTrace();
			}
			
		}catch(Exception e) {
			System.out.println(e.getMessage());
		}
	}
	
	private static void viewReservations(Connection connection) {
		
		String sql = "SELECT reservation_id , guest_name , room_number , contact_number , reservation_date FROM reservations";
		
		try(Statement statement = connection.createStatement();
			ResultSet resultSet = statement.executeQuery(sql)){
			
			System.out.println("Current Reseravtions:");
			System.out.println("+----------------+-----------------+---------------+----------------------+-------------------------+");
			System.out.println("| Reservation ID | Guest           | Room Number   | Contact Number      | Reservation Date        |");
			System.out.println("+----------------+-----------------+---------------+----------------------+-------------------------+");
			
			while(resultSet.next()) {
				int reservationId = resultSet.getInt("reservation_id");
				String guestName = resultSet.getString("guest_name");
				int roomNumber = resultSet.getInt("room_number");
				String contactNumber = resultSet.getString("contact_number");
				String reservationDate = resultSet.getTimestamp("reservation_date").toString();
				
				System.out.printf("| %-14d | %-15s | %-13d | %-20s | %-19s   |\n",
						reservationId , guestName , roomNumber , contactNumber , reservationDate );
			}
			 System.out.println("+----------------+-----------------+---------------+----------------------+-------------------------+");
		}
		catch(Exception e) {
			System.out.println(e.getMessage());
		}
		
	}
	
	private static void getRoomNumber(Connection connection , Scanner scanner) {
		
		try {
			System.out.println("Enter Reservation ID:");
			int reservationId = scanner.nextInt();
			System.out.println("Enter Guest name :");
			String guestName = scanner.next();
			
			
			String sql = "SELECT room_number FROM reservations " +
		              "WHERE reservation_id = " + reservationId +
		              " AND guest_name = '" + guestName + "'";
			
			try (Statement statement = connection.createStatement();
				ResultSet resultset = statement.executeQuery(sql)){
			
				if(resultset.next()) {
					int roomNumber = resultset.getInt("room_number");
					System.out.println("Room number for reservation Id"
							+ ": "+ reservationId + " and guest :" + guestName + "is :" + roomNumber);
				}
				
			}
		}
		
		catch(SQLException e) {
			e.printStackTrace();
		}
	}
	
	
	private static void updateReservation(Connection connection , Scanner scanner) {
		
		try {
			System.out.println("Enter reservation Id to update:");
			int reservationId  = scanner.nextInt();
			scanner.nextLine();
			
			if(!reservationExists(connection , reservationId)) {
				System.out.println("Reservation Not found for the giver id:");
				return;
			}
			
			
			
			System.out.println("Enter New Guest name :");
			String newGuestName = scanner.nextLine();
			System.out.println("Enter New room number:");
			int newRoomNumber = scanner.nextInt();
			System.out.println("Enter new contact number");
			String newContactNumber = scanner.next();
			
			String sql = "UPDATE reservations SET guest_name = '" + newGuestName + "' , " + 
			              "room_number = " + newRoomNumber + ", " + 
					      "contact_number = '" + newContactNumber + "' " +
			              "WHERE reservation_id = " + reservationId;
			
			try(Statement statement = connection.createStatement()){
				int affectedRows = statement.executeUpdate(sql);
				
				if(affectedRows > 0) {
					System.out.println("Reservation Upated successfully..");
				}else {
					System.out.println("Reservation Failed");
				}
			}
			catch(SQLException e) {
				e.printStackTrace();
			}
		
			
		}
		catch(Exception e) {
		}
	}
	
	
	private static void deleteReservation(Connection connection , Scanner scanner) {
		
		
		try {
			System.out.println("Enter Reservation ID to delete:");
			int reservationId = scanner.nextInt();
			
			
			if(!reservationExists(connection, reservationId)) {
				System.out.println("Reservation not found for the given ID.");
				return;
			}
			
			String sql = "DELETE FROM reservations WHERE reservation_id = " + reservationId;
			
			try(Statement statement = connection.createStatement()){
				int affectedRows = statement.executeUpdate(sql);
				
				
				if(affectedRows > 0) {
					System.out.println("Reservation Deleted successfully");
				}else {
					System.out.println("Reservation Deletion failed");
				}
				
			}
			
			
		}catch(SQLException e) {
			e.printStackTrace();
		}
		
		
	}
	
	
	private static boolean reservationExists (Connection connection , int reservationId) {
		try {
		     String sql ="SELECT reservation_id FROM reservations WHERE reservation_id = " + reservationId;
		     
		     try(Statement statement = connection.createStatement();
		    		 ResultSet resultset = statement.executeQuery(sql);){
		          
		    	    return resultset.next();
		     }
		     
		     }  
		catch(SQLException e) {
	    	 e.printStackTrace();
	    	 return false;
		}
		
	}
	
	
	
	private static void exit() throws InterruptedException{
		System.err.println("Exiting System");
		int i = 5;
		while(i!=0) {
			System.out.println(".");
			Thread.sleep(1000);
			i--;
		}
		System.out.println();
		System.out.println("Thank you for using hotel reservation system..!!1");
	}
}
