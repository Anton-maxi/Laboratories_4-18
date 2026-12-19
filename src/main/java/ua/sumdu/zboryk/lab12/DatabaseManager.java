package ua.sumdu.zboryk.lab12;

import java.io.FileReader;
import java.io.IOException;
import java.sql.*;
import java.util.Objects;
import java.util.Properties;

public class DatabaseManager {
    private final String url;
    private final String user;
    private final String password;
    private static final String INSERT_SQL = "INSERT INTO clothes (type, name, material, brand, size, gender, price, has_hood, sleeve_length, length) VALUES (?,?,?,?,?,?,?,?,?,?)";

    public DatabaseManager(String configPath) throws IOException {
        Properties settings = new Properties();
        try (FileReader reader = new FileReader(configPath)) {
            settings.load(reader);
        }
        this.url = settings.getProperty("db.url");
        this.user = settings.getProperty("db.user");
        this.password = settings.getProperty("db.password");
        if (Objects.isNull(url)) {
            throw new IOException("У файлі " + configPath + " немає параметра db.url");
        }
        if (Objects.isNull(user)) {
            throw new IOException("У файлі " + configPath + " немає параметра db.user");
        }
        if (Objects.isNull(password)) {
            throw new IOException("У файлі " + configPath + " немає параметра db.password");
        }
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public void checkConnection() throws SQLException {
        try (Connection c = openConnection()) {
            System.out.println("Підключено до " + c.getCatalog());
        }
    }

    public void insertClothes(Clothes item) throws SQLException{
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(INSERT_SQL)) {
            ps.setString(1, item.getClass().getSimpleName());
            ps.setString(2, item.getName());
            ps.setString(3, item.getMaterial());
            ps.setString(4, item.getBrand());
            ps.setString(5, item.getSize().name());
            ps.setString(6, item.getSexType().name());
            ps.setDouble(7, item.getPrice());
            ps.setNull(8, Types.BOOLEAN);
            ps.setNull(9, Types.INTEGER);
            ps.setNull(10, Types.NUMERIC);
            if(item instanceof Jacket){
                ps.setBoolean(8, ((Jacket) item).isHasHood());
            }
            if(item instanceof Shirts){
                ps.setInt(9, ((Shirts) item).getSleeveLength());
            }
            if(item instanceof Pants){
                ps.setDouble(10, ((Pants) item).getLength());
            }
            if(item instanceof Dress){
                ps.setInt(10, ((Dress) item).getLength());
            }
            ps.executeUpdate();
        }
    }

}
