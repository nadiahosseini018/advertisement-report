package com.company.advertisementreport.dao.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseManager {

	private static DatabaseManager instance;
	private Connection connection;
	private Properties properties;

	private DatabaseManager() {
		initialize();
	}

	public static DatabaseManager getInstance() {
		if (instance == null) {
			synchronized (DatabaseManager.class) {
				if (instance == null) {
					instance = new DatabaseManager();
				}
			}
		}
		return instance;
	}

	private void initialize() {
		try {
			loadProperties();
			registerDriver();
		} catch (Exception e) {
			throw new RuntimeException("Failed to initialize DatabaseManager", e);
		}
	}

	private void loadProperties() {
		properties = new Properties();
		try (InputStream input = getClass().getClassLoader().getResourceAsStream("database.properties")) {

			if (input == null) {
				throw new RuntimeException("database.properties file not found in classpath");
			}

			properties.load(input);

		} catch (IOException e) {
			throw new RuntimeException("Error loading database properties", e);
		}
	}

	private void registerDriver() {
		try {
			Class.forName(properties.getProperty("db.driver"));
		} catch (ClassNotFoundException e) {
			throw new RuntimeException("Database driver not found", e);
		}
	}

	public Connection getConnection() throws SQLException {
		if (connection == null || connection.isClosed()) {
			String url = properties.getProperty("db.url");
			String username = properties.getProperty("db.username");
			String password = properties.getProperty("db.password");

			connection = DriverManager.getConnection(url, username, password);

			connection.setAutoCommit(true);
		}
		return connection;
	}

	public Connection createNewConnection() throws SQLException {
		String url = properties.getProperty("db.url");
		String username = properties.getProperty("db.username");
		String password = properties.getProperty("db.password");

		return DriverManager.getConnection(url, username, password);
	}

	public void closeConnection() {
		if (connection != null) {
			try {
				if (!connection.isClosed()) {
					connection.close();
				}
			} catch (SQLException e) {
				System.err.println("Error closing database connection: " + e.getMessage());
			} finally {
				connection = null;
			}
		}
	}

	public Properties getProperties() {
		return new Properties(properties);
	}

	public String getProperty(String key) {
		return properties.getProperty(key);
	}

	public String getProperty(String key, String defaultValue) {
		return properties.getProperty(key, defaultValue);
	}

	public boolean testConnection() {
		try (Connection conn = getConnection()) {
			return conn != null && !conn.isClosed();
		} catch (SQLException e) {
			return false;
		}
	}
}