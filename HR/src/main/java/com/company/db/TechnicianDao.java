package com.company.db;

import com.company.exception.DatabaseException;
import com.company.exception.InvalidDataException;
import com.company.model.Technician;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access object for {@link Technician}.
 * The {@code technicians} table is created by {@link Database#init()}.
 */
public class TechnicianDao implements Dao<Technician> {

    /**
     * Saves a technician.
     *
     * @param t the technician to store
     * @throws DatabaseException if the insert fails
     */
    @Override
    public void save(Technician t) throws DatabaseException {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO technicians(name, phone, specialty) VALUES(?,?,?)")) {
            ps.setString(1, t.getName());
            ps.setString(2, t.getPhone());
            ps.setString(3, t.getSpecialty());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Cannot save the technician", e);
        }
    }

    /**
     * Loads all technicians.
     *
     * @return the list of technicians
     * @throws DatabaseException if the query fails or a row holds invalid data
     */
    @Override
    public List<Technician> findAll() throws DatabaseException {
        List<Technician> list = new ArrayList<>();
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM technicians")) {
            while (r.next()) {
                Technician t = new Technician(r.getString("name"),
                        r.getString("phone"), r.getString("specialty"));
                t.setId(r.getInt("id"));
                list.add(t);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Cannot load the technicians", e);
        } catch (InvalidDataException e) {
            throw new DatabaseException("The technicians table contains invalid data", e);
        }
        return list;
    }

    /**
     * Deletes one technician.
     *
     * @param id the technician id
     * @throws DatabaseException if the delete fails
     */
    @Override
    public void delete(int id) throws DatabaseException {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM technicians WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Cannot delete the technician", e);
        }
    }
}
