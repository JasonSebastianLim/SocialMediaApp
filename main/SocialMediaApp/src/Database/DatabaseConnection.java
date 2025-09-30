package Database;

import java.sql.*;

public class DatabaseConnection{
	private static final String URL = "jdbc:mysql://localhost:3306/socialmediaapp";
	private static final String USER = "root";
	private static final String PASSWORD = "";
	
	public static Connection getConnection() {
		Connection connection = null;
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			connection = DriverManager.getConnection(URL, USER, PASSWORD);
			System.out.println("Connected to the database!");
		} catch (SQLException e) {
			System.out.println("Database connection failed");
			e.printStackTrace();
		} catch (ClassNotFoundException e) {
			System.out.println("JBDC Driver not found.");
			e.printStackTrace();
		}
		
		return connection;
	}

}