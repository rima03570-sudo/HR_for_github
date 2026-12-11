package com.company.ui;

import com.company.db.TechnicianDao;
import com.company.model.Technician;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

/**
 * Form for managing technicians: add, list and delete.
 */
public class TechniciansView extends VBox {

    private final TechnicianDao dao = new TechnicianDao();
    private final ObservableList<Technician> data = FXCollections.observableArrayList();
    private final TableView<Technician> table = new TableView<>();

    /** Builds the technicians form and loads the data from the database. */
    public TechniciansView() {
        setSpacing(12);

        table.getColumns().add(col("الاسم", "name"));
        table.getColumns().add(col("الهاتف", "phone"));
        table.getColumns().add(col("التخصص", "specialty"));
        table.setItems(data);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        TextField name = new TextField();      name.setPromptText("اسم الفني");
        TextField phone = new TextField();     phone.setPromptText("رقم الهاتف");
        TextField specialty = new TextField(); specialty.setPromptText("التخصص (كاميرات / كوابل / شبكات)");
        HBox.setHgrow(name, Priority.ALWAYS);
        HBox.setHgrow(phone, Priority.ALWAYS);
        HBox.setHgrow(specialty, Priority.ALWAYS);

        Button add = new Button("إضافة فني");
        Button del = new Button("حذف المحدد");
        del.getStyleClass().add("button-outline");

        add.setOnAction(e -> {
            try {
                dao.save(new Technician(name.getText().trim(), phone.getText().trim(),
                        specialty.getText().trim()));
                name.clear(); phone.clear(); specialty.clear();
                reload();
            } catch (Exception ex) { error(ex.getMessage()); }
        });

        del.setOnAction(e -> {
            Technician sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { error("اختر فنياً من الجدول"); return; }
            try { dao.delete(sel.getId()); reload(); }
            catch (Exception ex) { error(ex.getMessage()); }
        });

        getChildren().addAll(new HBox(10, name, phone, specialty),
                new HBox(10, add, del), table);
        reload();
    }

    private void reload() {
        try { data.setAll(dao.findAll()); }
        catch (Exception e) { error(e.getMessage()); }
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
