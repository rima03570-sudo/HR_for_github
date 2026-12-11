package com.company.ui;

import com.company.db.EquipmentDao;
import com.company.db.ProjectDao;
import com.company.db.TechnicianDao;
import com.company.model.Equipment;
import com.company.model.Project;
import com.company.model.Task;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Read-only form that shows summary reports about equipment, projects and technicians.
 */
public class ReportsView extends VBox {

    /** Builds the reports form from the current database contents. */
    public ReportsView() {
        setSpacing(16);

        // ===== بيانات المخزون =====
        int equipmentRecords = 0;
        int totalQty = 0;
        double totalValue = 0;
        try {
            for (Equipment e : new EquipmentDao().findAll()) {
                equipmentRecords++;
                totalQty += e.getQuantity();
                totalValue += e.getTotalValue();
            }
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).show();
        }

        // ===== بيانات المشاريع والمهام =====
        List<Project> projects = new ArrayList<>();
        try { projects = new ProjectDao().findAll(); }
        catch (Exception ex) { new Alert(Alert.AlertType.ERROR, ex.getMessage()).show(); }

        int completedProjects = 0;
        double progressSum = 0;
        int taskCount = 0;
        int completedTasks = 0;
        for (Project p : projects) {
            progressSum += p.getProgress();
            if (!p.getTasks().isEmpty() && p.getProgress() >= 100) completedProjects++;
            for (Task t : p.getTasks()) {
                taskCount++;
                if (t.getPercent() >= 100) completedTasks++;
            }
        }
        long avgProgress = projects.isEmpty() ? 0 : Math.round(progressSum / projects.size());

        int techCount = 0;
        try { techCount = new TechnicianDao().findAll().size(); }
        catch (Exception ex) { new Alert(Alert.AlertType.ERROR, ex.getMessage()).show(); }

        // ===== بطاقات التقارير =====
        Node inventory = section("تقرير المخزون",
                "عدد سجلات المعدات: " + equipmentRecords,
                "إجمالي الكميات المتوفرة: " + totalQty,
                "القيمة الإجمالية للمخزون: " + String.format(Locale.US, "%,.2f", totalValue));

        Node work = section("تقرير المشاريع والمهام",
                "عدد المشاريع: " + projects.size(),
                "المشاريع المكتملة: " + completedProjects,
                "متوسط إنجاز المشاريع: " + avgProgress + "%",
                "عدد المهام: " + taskCount + "  (المكتملة: " + completedTasks + ")",
                "عدد الفنيين: " + techCount);

        HBox cards = new HBox(16, inventory, work);
        HBox.setHgrow(inventory, Priority.ALWAYS);
        HBox.setHgrow(work, Priority.ALWAYS);

        // ===== جدول تقدم المشاريع =====
        TableView<Project> table = new TableView<>();
        table.getColumns().add(col("المشروع", "name"));
        table.getColumns().add(col("الموقع", "location"));
        table.getColumns().add(col("نسبة الإنجاز", "progressText"));
        table.setItems(FXCollections.observableArrayList(projects));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        Label tableTitle = new Label("تقدم المشاريع");
        tableTitle.getStyleClass().add("section-title");

        getChildren().addAll(cards, tableTitle, table);
    }

    private Node section(String title, String... lines) {
        VBox box = new VBox(10);
        box.getStyleClass().add("content-card");
        Label heading = new Label(title);
        heading.getStyleClass().add("section-title");
        box.getChildren().add(heading);
        for (String line : lines) {
            Label l = new Label(line);
            l.setWrapText(true);
            box.getChildren().add(l);
        }
        return box;
    }

    private <T> TableColumn<T, Object> col(String title, String prop) {
        TableColumn<T, Object> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        return c;
    }
}
