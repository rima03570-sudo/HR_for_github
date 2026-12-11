package com.company.ui;

import com.company.db.ProjectDao;
import com.company.model.Project;
import com.company.model.Task;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

/**
 * Form that lists the tasks of all projects, with search, progress update and delete.
 */
public class TasksView extends VBox {

    /** One table row: a task together with the name of its project. */
    public static class Row {
        private final int id;
        private final String project;
        private final String description;
        private final String technician;
        private final int percent;

        public Row(int id, String project, String description, String technician, int percent) {
            this.id = id;
            this.project = project == null ? "" : project;
            this.description = description == null ? "" : description;
            this.technician = technician == null ? "" : technician;
            this.percent = percent;
        }

        public int getId() { return id; }
        public String getProject() { return project; }
        public String getDescription() { return description; }
        public String getTechnician() { return technician; }
        public int getPercent() { return percent; }
        public String getStatus() {
            if (percent >= 100) return "مكتملة";
            if (percent <= 0) return "لم تبدأ";
            return "قيد التنفيذ";
        }
    }

    private final ProjectDao dao = new ProjectDao();
    private final ObservableList<Row> rows = FXCollections.observableArrayList();
    private final FilteredList<Row> filtered = new FilteredList<>(rows, r -> true);
    private final TableView<Row> table = new TableView<>();
    private final Label summary = new Label();

    /** Builds the tasks form and loads the data from the database. */
    public TasksView() {
        setSpacing(12);

        TextField search = new TextField();
        search.setPromptText("ابحث باسم المشروع أو المهمة أو الفني...");
        search.textProperty().addListener((obs, oldV, v) -> filtered.setPredicate(r ->
                v == null || v.isBlank()
                        || r.getProject().contains(v)
                        || r.getDescription().contains(v)
                        || r.getTechnician().contains(v)));

        table.getColumns().add(col("المشروع", "project"));
        table.getColumns().add(col("المهمة", "description"));
        table.getColumns().add(col("الفني", "technician"));
        table.getColumns().add(col("النسبة %", "percent"));
        table.getColumns().add(col("الحالة", "status"));
        table.setItems(filtered);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        TextField percent = new TextField();
        percent.setPromptText("النسبة الجديدة 0-100");
        Button update = new Button("تحديث نسبة المهمة المحددة");
        Button delete = new Button("حذف المهمة");
        delete.getStyleClass().add("button-outline");

        update.setOnAction(e -> {
            Row sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { error("اختر مهمة من الجدول"); return; }
            try {
                int v = Integer.parseInt(percent.getText().trim());
                if (v < 0 || v > 100) throw new NumberFormatException();
                dao.updateTaskPercent(sel.getId(), v);
                percent.clear();
                reload();
            } catch (NumberFormatException ex) {
                error("اكتب رقماً من 0 إلى 100");
            } catch (Exception ex) {
                error(ex.getMessage());
            }
        });

        delete.setOnAction(e -> {
            Row sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { error("اختر مهمة من الجدول"); return; }
            try { dao.deleteTask(sel.getId()); reload(); }
            catch (Exception ex) { error(ex.getMessage()); }
        });

        getChildren().addAll(summary, search, table, new HBox(10, percent, update, delete));
        reload();
    }

    private void reload() {
        rows.clear();
        int sum = 0;
        try {
            for (Project p : dao.findAll()) {
                for (Task t : p.getTasks()) {
                    rows.add(new Row(t.getId(), p.getName(), t.getDescription(),
                            t.getTechnician(), t.getPercent()));
                    sum += t.getPercent();
                }
            }
        } catch (Exception e) {
            error(e.getMessage());
        }
        int avg = rows.isEmpty() ? 0 : Math.round((float) sum / rows.size());
        summary.setText("عدد المهام: " + rows.size() + "   |   متوسط الإنجاز: " + avg + "%");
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
