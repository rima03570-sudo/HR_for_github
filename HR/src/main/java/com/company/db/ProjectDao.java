package com.company.db;

import com.company.exception.DatabaseException;
import com.company.exception.InvalidDataException;
import com.company.model.Project;
import com.company.model.Task;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access object for {@link Project} and its {@link Task}s.
 */
public class ProjectDao implements Dao<Project> {

    /**
     * Saves a project (its tasks are added separately with {@link #addTask(int, Task)}).
     *
     * @param p the project to store
     * @throws DatabaseException if the insert fails
     */
    @Override
    public void save(Project p) throws DatabaseException {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO projects(name, location) VALUES(?,?)")) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getLocation());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Cannot save the project", e);
        }
    }

    /**
     * Loads all projects together with their tasks.
     *
     * @return the list of projects
     * @throws DatabaseException if the query fails or a row holds invalid data
     */
    @Override
    public List<Project> findAll() throws DatabaseException {
        List<Project> list = new ArrayList<>();
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM projects")) {
            while (r.next()) {
                Project p = new Project(r.getString("name"), r.getString("location"));
                p.setId(r.getInt("id"));
                list.add(p);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Cannot load the projects", e);
        } catch (InvalidDataException e) {
            throw new DatabaseException("The projects table contains invalid data", e);
        }
        for (Project p : list) loadTasks(p);
        return list;
    }

    private void loadTasks(Project p) throws DatabaseException {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM tasks WHERE project_id=?")) {
            ps.setInt(1, p.getId());
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    Task t = new Task(r.getString("description"),
                            r.getString("technician"), r.getInt("percent"));
                    t.setId(r.getInt("id"));
                    p.addTask(t);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Cannot load the tasks", e);
        } catch (InvalidDataException e) {
            throw new DatabaseException("The tasks table contains invalid data", e);
        }
    }

    /**
     * Adds a task to a project.
     *
     * @param projectId the id of the owning project
     * @param t         the task to store
     * @throws DatabaseException if the insert fails (for example the project does not exist)
     */
    public void addTask(int projectId, Task t) throws DatabaseException {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO tasks(project_id, description, technician, percent) VALUES(?,?,?,?)")) {
            ps.setInt(1, projectId);
            ps.setString(2, t.getDescription());
            ps.setString(3, t.getTechnician());
            ps.setInt(4, t.getPercent());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Cannot save the task", e);
        }
    }

    /**
     * Updates the completion percentage of a task.
     *
     * @param taskId  the task id
     * @param percent the new percentage (0-100)
     * @throws InvalidDataException if the percentage is out of range
     * @throws DatabaseException    if the update fails
     */
    public void updateTaskPercent(int taskId, int percent) throws DatabaseException {
        if (percent < 0 || percent > 100) {
            throw new InvalidDataException("Percent must be between 0 and 100");
        }
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE tasks SET percent=? WHERE id=?")) {
            ps.setInt(1, percent);
            ps.setInt(2, taskId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Cannot update the task", e);
        }
    }

    /**
     * Deletes one task.
     *
     * @param taskId the task id
     * @throws DatabaseException if the delete fails
     */
    public void deleteTask(int taskId) throws DatabaseException {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tasks WHERE id=?")) {
            ps.setInt(1, taskId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Cannot delete the task", e);
        }
    }

    /**
     * Deletes a project and all its tasks in one transaction.
     *
     * @param projectId the project id
     * @throws DatabaseException if the delete fails (nothing is deleted in that case)
     */
    @Override
    public void delete(int projectId) throws DatabaseException {
        try (Connection c = Database.connect()) {
            c.setAutoCommit(false);
            try (PreparedStatement t = c.prepareStatement("DELETE FROM tasks WHERE project_id=?");
                 PreparedStatement p = c.prepareStatement("DELETE FROM projects WHERE id=?")) {
                t.setInt(1, projectId);
                t.executeUpdate();
                p.setInt(1, projectId);
                p.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Cannot delete the project", e);
        }
    }
}
