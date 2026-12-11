package com.company.ui;

import com.company.db.ProjectDao;
import com.company.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

/**
 * Form for managing projects: a project table on one side and, for the selected
 * project, its tasks and a progress bar on the other side.
 */
public class ProjectsView extends HBox {

    private final ProjectDao dao = new ProjectDao();
    private final ObservableList<Project> projects = FXCollections.observableArrayList();
    private final ObservableList<Task> tasks = FXCollections.observableArrayList();
    private final TableView<Project> projectTable = new TableView<>();
    private final TableView<Task> taskTable = new TableView<>();
    private final ProgressBar bar = new ProgressBar(0);
    private final Label percentLabel = new Label("0%");

    /** Builds the projects form and loads the data from the database. */
    public ProjectsView() {
        setSpacing(12);
        setPadding(new Insets(12));

        // ===== الجهة الأولى: المشاريع =====
        projectTable.getColumns().add(col("المشروع", "name"));
        projectTable.getColumns().add(col("الموقع", "location"));
        projectTable.getColumns().add(col("الإنجاز", "progressText"));
        projectTable.setItems(projects);

        TextField pName = new TextField();  pName.setPromptText("اسم المشروع");
        TextField pLoc = new TextField();   pLoc.setPromptText("الموقع");
        Button addProject = new Button("إضافة مشروع");
        Button delProject = new Button("حذف المشروع");

        addProject.setOnAction(e -> {
            if (pName.getText().isBlank()) { error("اكتب اسم المشروع"); return; }
            try {
                dao.save(new Project(pName.getText(), pLoc.getText()));
                pName.clear(); pLoc.clear();
                reload();
            } catch (Exception ex) { error(ex.getMessage()); }
        });

        delProject.setOnAction(e -> {
            Project sel = projectTable.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            try { dao.delete(sel.getId()); reload(); }
            catch (Exception ex) { error(ex.getMessage()); }
        });

        VBox left = new VBox(8, projectTable,
                new HBox(8, pName, pLoc), new HBox(8, addProject, delProject));
        left.setPrefWidth(450);

        // ===== الجهة الثانية: المهام ونسبة الإنجاز =====
        bar.setPrefWidth(400);
        Label title = new Label("نسبة إنجاز المشروع المحدد:");

        taskTable.getColumns().add(col("المهمة", "description"));
        taskTable.getColumns().add(col("الفني", "technician"));
        taskTable.getColumns().add(col("النسبة %", "percent"));
        taskTable.setItems(tasks);

        TextField tDesc = new TextField();  tDesc.setPromptText("وصف المهمة");
        TextField tTech = new TextField();  tTech.setPromptText("الفني");
        TextField tPercent = new TextField(); tPercent.setPromptText("النسبة 0-100");
        Button addTask = new Button("إضافة مهمة");
        Button updTask = new Button("تحديث نسبة المهمة المحددة");
        Button delTask = new Button("حذف المهمة");

        addTask.setOnAction(e -> {
            Project p = projectTable.getSelectionModel().getSelectedItem();
            if (p == null) { error("اختر مشروعاً أولاً"); return; }
            if (tDesc.getText().isBlank()) { error("اكتب وصف المهمة"); return; }
            Integer pc = readPercent(tPercent.getText().isBlank() ? "0" : tPercent.getText());
            if (pc == null) return;
            try {
                dao.addTask(p.getId(), new Task(tDesc.getText(), tTech.getText(), pc));
                tDesc.clear(); tTech.clear(); tPercent.clear();
                reload();
            } catch (Exception ex) { error(ex.getMessage()); }
        });

        updTask.setOnAction(e -> {
            Task t = taskTable.getSelectionModel().getSelectedItem();
            if (t == null) { error("اختر مهمة من الجدول"); return; }
            Integer pc = readPercent(tPercent.getText());
            if (pc == null) return;
            try { dao.updateTaskPercent(t.getId(), pc); tPercent.clear(); reload(); }
            catch (Exception ex) { error(ex.getMessage()); }
        });

        delTask.setOnAction(e -> {
            Task t = taskTable.getSelectionModel().getSelectedItem();
            if (t == null) return;
            try { dao.deleteTask(t.getId()); reload(); }
            catch (Exception ex) { error(ex.getMessage()); }
        });

        VBox right = new VBox(8, title, new HBox(8, bar, percentLabel), taskTable,
                new HBox(8, tDesc, tTech, tPercent),
                new HBox(8, addTask, updTask, delTask));
        HBox.setHgrow(right, Priority.ALWAYS);

        getChildren().addAll(left, right);

        projectTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldV, newV) -> showTasks(newV));

        reload();
    }

    private void showTasks(Project p) {
        if (p == null) {
            tasks.clear();
            bar.setProgress(0);
            percentLabel.setText("0%");
        } else {
            tasks.setAll(p.getTasks());
            bar.setProgress(p.getProgress() / 100.0);
            percentLabel.setText(p.getProgressText());
        }
    }

    private void reload() {
        Project sel = projectTable.getSelectionModel().getSelectedItem();
        int selId = (sel == null) ? -1 : sel.getId();
        try { projects.setAll(dao.findAll()); }
        catch (Exception e) { error(e.getMessage()); }
        for (Project p : projects) {
            if (p.getId() == selId) { projectTable.getSelectionModel().select(p); break; }
        }
        showTasks(projectTable.getSelectionModel().getSelectedItem());
    }

    private Integer readPercent(String text) {
        try {
            int v = Integer.parseInt(text.trim());
            if (v < 0 || v > 100) throw new NumberFormatException();
            return v;
        } catch (Exception e) {
            error("اكتب رقماً من 0 إلى 100");
            return null;
        }
    }

    private void error(String msg) {
        new Alert(Alert.AlertType.ERROR, msg).show();
    }

    private <T> TableColumn<T, Object> col(String title, String prop) {
        TableColumn<T, Object> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        return c;
    }
}