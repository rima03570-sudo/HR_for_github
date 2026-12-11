package com.company.ui;

import com.company.db.Database;
import com.company.db.EquipmentDao;
import com.company.db.ProjectDao;
import com.company.db.TechnicianDao;
import com.company.exception.DatabaseException;
import com.company.exception.InvalidDataException;
import com.company.model.Equipment;
import com.company.model.Camera;
import com.company.model.Cable;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.NodeOrientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.input.KeyCode;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;

/**
 * Entry point of the application. Builds the main window (header, sidebar,
 * dashboard and equipment form) and opens the other forms from the sidebar.
 */
public class MainApp extends Application {
    private final EquipmentDao equipmentDao = new EquipmentDao();
    private final ProjectDao projectDao = new ProjectDao();
    private final TechnicianDao technicianDao = new TechnicianDao();
    private final ObservableList<Equipment> equipmentData = FXCollections.observableArrayList();
    private final TableView<Equipment> equipmentTable = new TableView<>();
    private final BorderPane root = new BorderPane();
    private VBox sidebar;
    private Button activeButton;

    @Override
    public void start(Stage stage) throws Exception {
        Database.init();
        root.getStyleClass().add("app-root");
        root.setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);
        root.setTop(createHeader());
        root.setRight(createSidebar());
        root.setCenter(createDashboard());

        Scene scene = new Scene(root, 1280, 720);
        var css = getClass().getResource("/styles.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());

        stage.setTitle("HR-Camera | نظام إدارة الشركة");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.setMaximized(true); // يملأ الشاشة ولا يخرج عنها

        // زر Esc يغلق البرنامج بعد تأكيد
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                Alert a = new Alert(Alert.AlertType.CONFIRMATION, "هل تريد إغلاق البرنامج؟");
                a.showAndWait().ifPresent(r -> { if (r == ButtonType.OK) stage.close(); });
            }
        });
        stage.show();
    }

    private Node createHeader() {
        HBox header = new HBox(18);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("top-header");
        header.setPadding(new Insets(14, 24, 14, 24));

        TextField search = new TextField();
        search.setPromptText("ابحث عن مشروع، معدات، فني...");
        search.getStyleClass().add("search-field");
        search.setPrefWidth(390);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label welcome = new Label("مرحباً بك في نظام إدارة شركة HR-Camera");
        welcome.getStyleClass().add("welcome-text");
        Label user = new Label("مدير النظام  ●");
        user.getStyleClass().add("user-chip");
        header.getChildren().addAll(search, spacer, welcome, user);
        return header;
    }

    private Node createSidebar() {
        sidebar = new VBox(9);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(24, 14, 18, 14));
        sidebar.setPrefWidth(235);

        Text hr = new Text("HR");
        hr.getStyleClass().add("brand-hr");
        Text rest = new Text("-Camera");
        rest.getStyleClass().add("brand-rest");
        TextFlow brand = new TextFlow(hr, rest);
        brand.setNodeOrientation(NodeOrientation.LEFT_TO_RIGHT);
        Label subtitle = new Label("نظام إدارة الشركة");
        subtitle.getStyleClass().add("brand-subtitle");
        VBox brandBox = new VBox(3, brand, subtitle);
        brandBox.setPadding(new Insets(0, 8, 24, 8));

        Button home = navButton("⌂", "الرئيسية", this::showDashboard);
        Button equipment = navButton("▣", "المعدات", this::showEquipment);
        Button projects = navButton("▦", "المشاريع", this::showProjects);
        Button technicians = navButton("♟", "الفنيون", this::showTechnicians);
        Button tasks = navButton("✓", "المهام", this::showTasks);
        Button reports = navButton("▤", "التقارير", this::showReports);
        markActive(home);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Button exit = navButton("↪", "تسجيل الخروج", () -> ((Stage) root.getScene().getWindow()).close());
        sidebar.getChildren().addAll(brandBox, home, equipment, projects, technicians, tasks, reports, spacer, exit);
        return sidebar;
    }

    private Button navButton(String icon, String text, Runnable action) {
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("nav-icon");
        Label textLabel = new Label(text);
        textLabel.getStyleClass().add("nav-text");
        HBox content = new HBox(12, iconLabel, textLabel);
        content.setAlignment(Pos.CENTER_RIGHT);
        Button button = new Button();
        button.setGraphic(content);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_RIGHT);
        button.getStyleClass().add("nav-button");
        button.setOnAction(e -> { markActive(button); action.run(); });
        return button;
    }

    private void markActive(Button button) {
        if (activeButton != null) activeButton.getStyleClass().remove("nav-button-active");
        activeButton = button;
        if (!activeButton.getStyleClass().contains("nav-button-active")) activeButton.getStyleClass().add("nav-button-active");
    }

    private Node pageShell(String title, Node content) {
        VBox page = new VBox(18);
        page.setPadding(new Insets(24));
        Label heading = new Label(title);
        heading.getStyleClass().add("page-title");
        page.getChildren().addAll(heading, content);
        VBox.setVgrow(content, Priority.ALWAYS);
        return page;
    }

    private Node createDashboard() {
        VBox page = new VBox(18);
        page.setPadding(new Insets(22));

        HBox stats = new HBox(14,
                statCard("▣", "إجمالي المعدات", safeEquipmentCount(), "stat-orange"),
                statCard("▦", "عدد المشاريع", safeProjectCount(), "stat-blue"),
                statCard("♟", "عدد الفنيين", safeTechnicianCount(), "stat-purple"),
                statCard("✓", "المهام الحالية", safeTaskCount(), "stat-green"));
        for (Node n : stats.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        HBox middle = new HBox(16);
        VBox banner = new VBox(10);
        banner.getStyleClass().add("hero-banner");
        banner.setPadding(new Insets(28));
        Label bannerEyebrow = new Label("HR-CAMERA  |  SECURITY SOLUTIONS");
        bannerEyebrow.getStyleClass().add("hero-eyebrow");
        Label bannerTitle = new Label("حلول أمنية متكاملة");
        bannerTitle.getStyleClass().add("hero-title");
        Label bannerText = new Label("إدارة المعدات والمشاريع والفنيين من مكان واحد");
        bannerText.getStyleClass().add("hero-text");
        Label bannerBadge = new Label("إدارة أكثر سهولة وتنظيماً");
        bannerBadge.getStyleClass().add("hero-badge");
        banner.getChildren().addAll(bannerEyebrow, bannerTitle, bannerText, bannerBadge);
        banner.setPrefWidth(620);
        HBox.setHgrow(banner, Priority.ALWAYS);

        VBox progressCard = card("ملخص المخزون");
        Label stockText = new Label("عدد سجلات المعدات المسجلة");
        stockText.getStyleClass().add("muted-text");
        Label stockNumber = new Label(safeEquipmentCount());
        stockNumber.getStyleClass().add("big-number");
        ProgressBar stockBar = new ProgressBar(1);
        stockBar.getStyleClass().add("orange-progress");
        stockBar.setMaxWidth(Double.MAX_VALUE);
        Label stockNote = new Label("يمكنك إدارة الكميات والأسعار من صفحة المعدات");
        stockNote.getStyleClass().add("muted-text");
        stockNote.setWrapText(true);
        progressCard.getChildren().addAll(stockText, stockNumber, stockBar, stockNote);
        progressCard.setPrefWidth(380);
        HBox.setHgrow(progressCard, Priority.ALWAYS);
        middle.getChildren().addAll(banner, progressCard);

        VBox recent = card("المشاريع والمعدات");
        Label hint = new Label("استخدم القائمة الجانبية للانتقال إلى إدارة المعدات والمشاريع والفنيين والمهام والتقارير. تُعرض الأعداد الحالية من قاعدة البيانات.");
        hint.setWrapText(true);
        hint.getStyleClass().add("muted-text");
        HBox quickActions = new HBox(10);
        Button goEquipment = new Button("إدارة المعدات");
        goEquipment.setOnAction(e -> { setActiveByText("المعدات"); showEquipment(); });
        Button goProjects = new Button("إدارة المشاريع");
        goProjects.getStyleClass().add("button-outline");
        goProjects.setOnAction(e -> { setActiveByText("المشاريع"); showProjects(); });
        quickActions.getChildren().addAll(goEquipment, goProjects);
        recent.getChildren().addAll(hint, quickActions);

        page.getChildren().addAll(stats, middle, recent);
        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("page-scroll");
        return scroll;
    }

    private VBox statCard(String icon, String title, String value, String colorClass) {
        VBox card = new VBox(12);
        card.getStyleClass().add("stat-card");
        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_RIGHT);
        Label iconBox = new Label(icon);
        iconBox.getStyleClass().addAll("stat-icon", colorClass);
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("stat-title");
        top.getChildren().addAll(iconBox, titleLabel);
        Label number = new Label(value);
        number.getStyleClass().add("stat-number");
        card.getChildren().addAll(top, number);
        return card;
    }

    private VBox card(String title) {
        VBox box = new VBox(14);
        box.getStyleClass().add("content-card");
        Label label = new Label(title);
        label.getStyleClass().add("section-title");
        box.getChildren().add(label);
        return box;
    }

    private String safeEquipmentCount() {
        try { return String.valueOf(equipmentDao.findAll().size()); }
        catch (Exception e) { return "0"; }
    }

    private String safeProjectCount() {
        try { return String.valueOf(projectDao.findAll().size()); }
        catch (Exception e) { return "0"; }
    }

    private String safeTechnicianCount() {
        try { return String.valueOf(technicianDao.findAll().size()); }
        catch (Exception e) { return "0"; }
    }

    private String safeTaskCount() {
        try {
            int n = 0;
            for (var p : projectDao.findAll()) n += p.getTasks().size();
            return String.valueOf(n);
        } catch (Exception e) { return "0"; }
    }

    private Node createEquipmentView() {
        equipmentTable.getColumns().clear();
        equipmentTable.getColumns().add(col("الفئة", "category"));
        equipmentTable.getColumns().add(col("الاسم", "name"));
        equipmentTable.getColumns().add(col("الكمية", "quantity"));
        equipmentTable.getColumns().add(col("السعر", "price"));
        equipmentTable.setItems(equipmentData);
        equipmentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        ComboBox<String> category = new ComboBox<>(FXCollections.observableArrayList("Camera", "Cable"));
        category.setValue("Camera");
        TextField name = new TextField(); name.setPromptText("اسم المعدات");
        TextField qty = new TextField(); qty.setPromptText("الكمية");
        TextField price = new TextField(); price.setPromptText("السعر");
        TextField type = new TextField(); type.setPromptText("النوع (Dome / Cat6)");
        TextField extra = new TextField(); extra.setPromptText("الدقة أو الطول بالمتر");
        Button add = new Button("إضافة معدات");
        Button del = new Button("حذف المحدد");
        del.getStyleClass().add("button-outline");

        add.setOnAction(ev -> {
            try {
                Equipment item = category.getValue().equals("Camera")
                        ? new Camera(name.getText(), Integer.parseInt(qty.getText()), Double.parseDouble(price.getText()), type.getText(), extra.getText())
                        : new Cable(name.getText(), Integer.parseInt(qty.getText()), Double.parseDouble(price.getText()), type.getText(), Double.parseDouble(extra.getText()));
                equipmentDao.save(item);
                refreshEquipment();
                name.clear(); qty.clear(); price.clear(); type.clear(); extra.clear();
            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "تأكد من إدخال الأرقام بصورة صحيحة").showAndWait();
            } catch (InvalidDataException | DatabaseException ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
            }
        });
        del.setOnAction(ev -> {
            Equipment selected = equipmentTable.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            try { equipmentDao.delete(selected.getId()); refreshEquipment(); }
            catch (DatabaseException ex) { new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait(); }
        });

        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(10);
        form.add(category, 0, 0); form.add(name, 1, 0); form.add(qty, 2, 0);
        form.add(price, 0, 1); form.add(type, 1, 1); form.add(extra, 2, 1);
        for (Node node : form.getChildren()) if (node instanceof javafx.scene.control.Control c) c.setMaxWidth(Double.MAX_VALUE);
        ColumnConstraints c1 = new ColumnConstraints(); c1.setPercentWidth(33.33);
        ColumnConstraints c2 = new ColumnConstraints(); c2.setPercentWidth(33.33);
        ColumnConstraints c3 = new ColumnConstraints(); c3.setPercentWidth(33.34);
        form.getColumnConstraints().addAll(c1, c2, c3);

        VBox content = card("إدارة المعدات");
        HBox actions = new HBox(10, add, del);
        content.getChildren().addAll(form, actions, equipmentTable);
        VBox.setVgrow(equipmentTable, Priority.ALWAYS);
        refreshEquipment();
        return pageShell("إدارة المعدات", content);
    }

    private TableColumn<Equipment, Object> col(String title, String prop) {
        TableColumn<Equipment, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(prop));
        return column;
    }

    private void refreshEquipment() {
        try { equipmentData.setAll(equipmentDao.findAll()); }
        catch (DatabaseException e) { new Alert(Alert.AlertType.ERROR, e.getMessage()).show(); }
    }

    private void showDashboard() { root.setCenter(createDashboard()); }
    private void showEquipment() { root.setCenter(createEquipmentView()); }
    private void showProjects() { root.setCenter(pageShell("إدارة المشاريع", new ProjectsView())); }
    private void showTechnicians() { root.setCenter(pageShell("إدارة الفنيين", new TechniciansView())); }
    private void showTasks() { root.setCenter(pageShell("إدارة المهام", new TasksView())); }
    private void showReports() { root.setCenter(pageShell("التقارير", new ReportsView())); }

    private void setActiveByText(String text) {
        for (Node node : sidebar.getChildren()) {
            if (node instanceof Button button && button.getGraphic() instanceof HBox box) {
                for (Node child : box.getChildren()) {
                    if (child instanceof Label label && label.getText().equals(text)) { markActive(button); return; }
                }
            }
        }
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) { launch(args); }
}
