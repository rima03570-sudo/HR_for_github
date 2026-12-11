package com.company.db;

import com.company.exception.DatabaseException;
import com.company.exception.InvalidDataException;
import com.company.model.Cable;
import com.company.model.Camera;
import com.company.model.Equipment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access object for {@link Equipment}.
 * Cameras and cables share one table; the {@code category} column tells them apart.
 */
public class EquipmentDao implements Dao<Equipment> {

    /**
     * Saves a camera or a cable.
     *
     * @param e the equipment to store
     * @throws DatabaseException if the insert fails
     */
    @Override
    public void save(Equipment e) throws DatabaseException {
        String sql = "INSERT INTO equipment(category,name,quantity,price,type,extra) VALUES(?,?,?,?,?,?)";
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, e.getCategory());
            p.setString(2, e.getName());
            p.setInt(3, e.getQuantity());
            p.setDouble(4, e.getPrice());
            p.setString(5, e.getType());
            p.setString(6, e.getExtraInfo());
            p.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseException("Cannot save the equipment", ex);
        }
    }

    /**
     * Loads all equipment as {@link Camera} or {@link Cable} objects.
     *
     * @return the list of equipment
     * @throws DatabaseException if the query fails or a row holds invalid data
     */
    @Override
    public List<Equipment> findAll() throws DatabaseException {
        List<Equipment> list = new ArrayList<>();
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM equipment")) {
            while (r.next()) {
                Equipment e;
                if ("Camera".equals(r.getString("category"))) {
                    e = new Camera(r.getString("name"), r.getInt("quantity"),
                            r.getDouble("price"), r.getString("type"), r.getString("extra"));
                } else {
                    e = new Cable(r.getString("name"), r.getInt("quantity"),
                            r.getDouble("price"), r.getString("type"),
                            Double.parseDouble(r.getString("extra")));
                }
                e.setId(r.getInt("id"));
                list.add(e);
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Cannot load the equipment", ex);
        } catch (InvalidDataException | NumberFormatException ex) {
            throw new DatabaseException("The equipment table contains invalid data", ex);
        }
        return list;
    }

    /**
     * Deletes one equipment row.
     *
     * @param id the equipment id
     * @throws DatabaseException if the delete fails
     */
    @Override
    public void delete(int id) throws DatabaseException {
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement("DELETE FROM equipment WHERE id=?")) {
            p.setInt(1, id);
            p.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseException("Cannot delete the equipment", ex);
        }
    }
}
