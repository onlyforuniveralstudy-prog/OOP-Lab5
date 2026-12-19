import javafx.application.Application;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.File;
import java.util.*;

public class ENSTA_SchoolManagement extends Application {

    // ألوان هوية ENSTA المستخرجة من الشعار
    private static final String ENSTA_NAVY     = "#1A0B46";
    private static final String ENSTA_PURPLE   = "#6C115A";
    private static final String ENSTA_RED      = "#D90429";
    private static final String ENSTA_BG_LIGHT = "#F4F3F8";
    private static final String GRADIENT_HEADER =
            "linear-gradient(to right, " + ENSTA_NAVY + ", " + ENSTA_PURPLE + ", " + ENSTA_RED + ")";

    // البيانات
    private final ObservableList<Student> students = FXCollections.observableArrayList();
    private final ObservableList<Teacher> teachers = FXCollections.observableArrayList();
    private final ObservableList<Grade> grades     = FXCollections.observableArrayList();

    // خريطة الفصول والمواد (S1 - S4)
    private final Map<String, List<String>> semesterModules = new LinkedHashMap<>();

    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        initSemesterModules();
        seedData();

        primaryStage.setTitle("ENSTA - School Management System");
        Image icon = loadLogoImage();
        if (icon != null) {
            primaryStage.getIcons().add(icon);
        }
        showLoginScreen();
        primaryStage.show();
    }

    private void initSemesterModules() {
        semesterModules.put("S1", Arrays.asList(
                "ALGO1 - Fundamentals of Data Structures & Algorithms",
                "ARCH1 - Computer Architecture: Fundamentals",
                "ANAL1 - Mathematical Analysis 1",
                "ALGE1 - Abstract Algebra",
                "ELEC1 - General Electronics",
                "ENG1 - Academic Writing and Public Speaking",
                "DAI - Digital & AI Literacy",
                "ECON - Digital Economy"
        ));
        semesterModules.put("S2", Arrays.asList(
                "ALGO2 - Data Structures and Algorithms 2",
                "ARCH2 - Computer Architecture 2",
                "ANAL2 - Mathematical Analysis 2",
                "ALGE2 - Linear Algebra 1",
                "ELEC2 - Analog & Digital Electronics",
                "ENG2 - Technical English & Writing",
                "STAT0 - Introduction to Statistics",
                "ECON2 - Engineering Economics & Law"
        ));
        semesterModules.put("S3", Arrays.asList(
                "OOP - Object Oriented Programming",
                "ARCH2 - Computer Architecture Design",
                "FILES - File Structures and External Data Structures",
                "ANAL3 - Mathematical Analysis 3",
                "ALGE3 - Linear Algebra 2",
                "STATS1 - Probability and Descriptive Statistics",
                "ELEC3 - Data Acquisition and Communication Electronics",
                "COMM - Communication Skills, Media and Information Literacy"
        ));
        semesterModules.put("S4", Arrays.asList(
                "BDD - Database Systems",
                "OS - Operating Systems",
                "NET - Computer Networks",
                "ANAL4 - Mathematical Analysis 4",
                "RO - Operations Research",
                "STATS2 - Inferential Statistics",
                "SE - Software Engineering Fundamentals",
                "COMM2 - Professional Communication & Ethics"
        ));
    }

    private void seedData() {
        students.addAll(
                new Student("ST-001", "Amira Benali", "MCS1 - S1", "amira.b@ensta.edu.dz"),
                new Student("ST-002", "Yacine Khelifi", "MCS2 - S3", "yacine.k@ensta.edu.dz"),
                new Student("ST-003", "Lina Mansouri", "MCS2 - S3", "lina.m@ensta.edu.dz")
        );
        teachers.addAll(
                new Teacher("TC-001", "Mr. Senhadji", "OOP - Object Oriented Programming", "senhadji@ensta.edu.dz"),
                new Teacher("TC-002", "Ms. Noual", "ARCH2 - Computer Architecture Design", "noual@ensta.edu.dz"),
                new Teacher("TC-003", "Mr. Taibi", "ALGE3 - Linear Algebra 2", "taibi@ensta.edu.dz")
        );
        grades.addAll(
                new Grade("ST-001", "Amira Benali", "S1", "ALGO1 - Fundamentals of Data Structures & Algorithms", 17.5),
                new Grade("ST-002", "Yacine Khelifi", "S3", "OOP - Object Oriented Programming", 14.0),
                new Grade("ST-003", "Lina Mansouri", "S3", "FILES - File Structures and External Data Structures", 9.5)
        );
    }

    private Image loadLogoImage() {
        String[] paths = {"ensta_logo.jpg", "ensta_logo.png", "logo.jpg", "logo.png"};
        for (String p : paths) {
            File f = new File(p);
            if (f.exists()) {
                return new Image(f.toURI().toString());
            }
        }
        return null;
    }

    // ===================== شاشة تسجيل الدخول =====================
    private void showLoginScreen() {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: " + GRADIENT_HEADER + ";");

        VBox card = new VBox(14);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(35, 40, 35, 40));
        card.setMaxWidth(400);
        card.setMaxHeight(460);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + ENSTA_PURPLE + ";" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 18;"
        );
        card.setEffect(new DropShadow(25, Color.rgb(0, 0, 0, 0.35)));

        Image logoImg = loadLogoImage();
        if (logoImg != null) {
            ImageView logoView = new ImageView(logoImg);
            logoView.setFitHeight(95);
            logoView.setPreserveRatio(true);
            card.getChildren().add(logoView);
        }

        Label title = new Label("ENSTA Portal");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        title.setTextFill(Color.web(ENSTA_NAVY));

        Label subtitle = new Label("School Management System");
        subtitle.setFont(Font.font("Segoe UI", 13));
        subtitle.setTextFill(Color.web("#666666"));

        TextField userField = new TextField();
        userField.setPromptText("Username (admin)");
        styleInput(userField);

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password (admin123)");
        styleInput(passField);

        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.web(ENSTA_RED));
        errorLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 12));

        Button loginBtn = new Button("Sign In");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle(
                "-fx-background-color: " + GRADIENT_HEADER + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 11 0;" +
                "-fx-cursor: hand;"
        );
        loginBtn.setOnAction(e -> {
            if ("admin".equals(userField.getText().trim()) && "admin123".equals(passField.getText().trim())) {
                showDashboard();
            } else {
                errorLabel.setText("Invalid username or password!");
            }
        });

        Label hint = new Label("Default: admin / admin123");
        hint.setFont(Font.font("Segoe UI", 11));
        hint.setTextFill(Color.web("#888888"));

        card.getChildren().addAll(title, subtitle, userField, passField, errorLabel, loginBtn, hint);
        root.getChildren().add(card);

        Scene scene = new Scene(root, 980, 640);
        primaryStage.setScene(scene);
    }

    // ===================== لوحة التحكم الرئيسية =====================
    private void showDashboard() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + ENSTA_BG_LIGHT + ";");

        // الشريط العلوي
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 24, 14, 24));
        header.setStyle(
                "-fx-background-color: " + GRADIENT_HEADER + ";" +
                "-fx-border-color: " + ENSTA_RED + ";" +
                "-fx-border-width: 0 0 3 0;"
        );

        Image logoImg = loadLogoImage();
        if (logoImg != null) {
            ImageView logoView = new ImageView(logoImg);
            logoView.setFitHeight(48);
            logoView.setPreserveRatio(true);
            StackPane logoWrap = new StackPane(logoView);
            logoWrap.setPadding(new Insets(3, 6, 3, 6));
            logoWrap.setStyle("-fx-background-color: white; -fx-background-radius: 8;");
            header.getChildren().add(logoWrap);
        }

        VBox titleBox = new VBox(2);
        Label appTitle = new Label("ENSTA - School Management System");
        appTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        appTitle.setTextFill(Color.WHITE);
        Label appSub = new Label("Higher National School of Advanced Technologies • Admin Dashboard");
        appSub.setFont(Font.font("Segoe UI", 12));
        appSub.setTextFill(Color.web("#E6E0F2"));
        titleBox.getChildren().addAll(appTitle, appSub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle(
                "-fx-background-color: rgba(255,255,255,0.18);" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: white;" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 7 18;" +
                "-fx-cursor: hand;"
        );
        logoutBtn.setOnAction(e -> showLoginScreen());

        header.getChildren().addAll(titleBox, spacer, logoutBtn);
        root.setTop(header);

        // التبويبات
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setPadding(new Insets(12));

        Tab studentsTab = new Tab("Students", createStudentsPane());
        Tab teachersTab = new Tab("Teachers", createTeachersPane());
        Tab gradesTab   = new Tab("Grades", createGradesPane());

        tabs.getTabs().addAll(studentsTab, teachersTab, gradesTab);
        root.setCenter(tabs);

        Scene scene = new Scene(root, 1120, 680);
        primaryStage.setScene(scene);
    }

    // ===================== 1. إدارة الطلبة =====================
    private Pane createStudentsPane() {
        HBox layout = new HBox(18);
        layout.setPadding(new Insets(14));

        VBox form = createCardBox("Student Management", 300);

        TextField idField = new TextField(); idField.setPromptText("e.g. ST-004"); styleInput(idField);
        TextField nameField = new TextField(); nameField.setPromptText("Full Name"); styleInput(nameField);
        ComboBox<String> levelBox = new ComboBox<>();
        levelBox.getItems().addAll("MCS1 - S1", "MCS1 - S2", "MCS2 - S3", "MCS2 - S4");
        levelBox.setValue("MCS1 - S1");
        levelBox.setMaxWidth(Double.MAX_VALUE);
        styleInput(levelBox);
        TextField emailField = new TextField(); emailField.setPromptText("student@ensta.edu.dz"); styleInput(emailField);

        TableView<Student> table = new TableView<>(students);
        styleTable(table);
        table.getColumns().addAll(
                col("ID", "id", 90),
                col("Full Name", "name", 190),
                col("Level / Semester", "level", 140),
                col("Email", "email", 220)
        );
        HBox.setHgrow(table, Priority.ALWAYS);

        table.getSelectionModel().selectedItemProperty().addListener((obs, o, s) -> {
            if (s != null) {
                idField.setText(s.getId());
                nameField.setText(s.getName());
                levelBox.setValue(s.getLevel());
                emailField.setText(s.getEmail());
            }
        });

        Button addBtn = actionBtn("Add", ENSTA_NAVY);
        Button updBtn = actionBtn("Update", ENSTA_PURPLE);
        Button delBtn = actionBtn("Delete", ENSTA_RED);
        Button clrBtn = actionBtn("Clear", "#5B5B66");

        addBtn.setOnAction(e -> {
            if (idField.getText().isBlank() || nameField.getText().isBlank()) return;
            students.add(new Student(idField.getText().trim(), nameField.getText().trim(),
                    levelBox.getValue(), emailField.getText().trim()));
            clrBtn.fire();
        });
        updBtn.setOnAction(e -> {
            Student s = table.getSelectionModel().getSelectedItem();
            if (s != null) {
                s.setId(idField.getText().trim());
                s.setName(nameField.getText().trim());
                s.setLevel(levelBox.getValue());
                s.setEmail(emailField.getText().trim());
                table.refresh();
            }
        });
        delBtn.setOnAction(e -> {
            Student s = table.getSelectionModel().getSelectedItem();
            if (s != null) students.remove(s);
        });
        clrBtn.setOnAction(e -> {
            idField.clear(); nameField.clear(); levelBox.setValue("MCS1 - S1"); emailField.clear();
            table.getSelectionModel().clearSelection();
        });

        GridPane btns = createButtonGrid(addBtn, updBtn, delBtn, clrBtn);
        form.getChildren().addAll(
                label("Student ID"), idField,
                label("Full Name"), nameField,
                label("Level / Semester"), levelBox,
                label("Email"), emailField,
                new Region(), btns
        );
        layout.getChildren().addAll(form, wrapTable(table));
        return layout;
    }

    // ===================== 2. إدارة الأساتذة =====================
    private Pane createTeachersPane() {
        HBox layout = new HBox(18);
        layout.setPadding(new Insets(14));

        VBox form = createCardBox("Teacher Management", 300);

        TextField idField = new TextField(); idField.setPromptText("e.g. TC-004"); styleInput(idField);
        TextField nameField = new TextField(); nameField.setPromptText("Professor Name"); styleInput(nameField);
        TextField modField = new TextField(); modField.setPromptText("Module / Specialty"); styleInput(modField);
        TextField emailField = new TextField(); emailField.setPromptText("prof@ensta.edu.dz"); styleInput(emailField);

        TableView<Teacher> table = new TableView<>(teachers);
        styleTable(table);
        table.getColumns().addAll(
                col("ID", "id", 90),
                col("Name", "name", 170),
                col("Module", "module", 230),
                col("Email", "email", 190)
        );

        table.getSelectionModel().selectedItemProperty().addListener((obs, o, t) -> {
            if (t != null) {
                idField.setText(t.getId());
                nameField.setText(t.getName());
                modField.setText(t.getModule());
                emailField.setText(t.getEmail());
            }
        });

        Button addBtn = actionBtn("Add", ENSTA_NAVY);
        Button updBtn = actionBtn("Update", ENSTA_PURPLE);
        Button delBtn = actionBtn("Delete", ENSTA_RED);
        Button clrBtn = actionBtn("Clear", "#5B5B66");

        addBtn.setOnAction(e -> {
            if (idField.getText().isBlank() || nameField.getText().isBlank()) return;
            teachers.add(new Teacher(idField.getText().trim(), nameField.getText().trim(),
                    modField.getText().trim(), emailField.getText().trim()));
            clrBtn.fire();
        });
        updBtn.setOnAction(e -> {
            Teacher t = table.getSelectionModel().getSelectedItem();
            if (t != null) {
                t.setId(idField.getText().trim());
                t.setName(nameField.getText().trim());
                t.setModule(modField.getText().trim());
                t.setEmail(emailField.getText().trim());
                table.refresh();
            }
        });
        delBtn.setOnAction(e -> {
            Teacher t = table.getSelectionModel().getSelectedItem();
            if (t != null) teachers.remove(t);
        });
        clrBtn.setOnAction(e -> {
            idField.clear(); nameField.clear(); modField.clear(); emailField.clear();
            table.getSelectionModel().clearSelection();
        });

        GridPane btns = createButtonGrid(addBtn, updBtn, delBtn, clrBtn);
        form.getChildren().addAll(
                label("Teacher ID"), idField,
                label("Full Name"), nameField,
                label("Module / Subject"), modField,
                label("Email"), emailField,
                new Region(), btns
        );
        layout.getChildren().addAll(form, wrapTable(table));
        return layout;
    }

    // ===================== 3. إدارة الدرجات (مع S1-S4 والمواد الاختيارية) =====================
    private Pane createGradesPane() {
        HBox layout = new HBox(18);
        layout.setPadding(new Insets(14));

        VBox form = createCardBox("Grade Management", 320);

        TextField idField = new TextField(); idField.setPromptText("Student ID"); styleInput(idField);
        TextField nameField = new TextField(); nameField.setPromptText("Student Name"); styleInput(nameField);

        ComboBox<String> semesterBox = new ComboBox<>();
        semesterBox.getItems().addAll("S1", "S2", "S3", "S4");
        semesterBox.setValue("S1");
        semesterBox.setMaxWidth(Double.MAX_VALUE);
        styleInput(semesterBox);

        ComboBox<String> moduleBox = new ComboBox<>();
        moduleBox.getItems().addAll(semesterModules.get("S1"));
        moduleBox.getSelectionModel().selectFirst();
        moduleBox.setMaxWidth(Double.MAX_VALUE);
        styleInput(moduleBox);

        // تحديث المواد تلقائياً عند تغيير الفصل
        semesterBox.setOnAction(e -> {
            String sem = semesterBox.getValue();
            moduleBox.getItems().clear();
            if (sem != null && semesterModules.containsKey(sem)) {
                moduleBox.getItems().addAll(semesterModules.get(sem));
                moduleBox.getSelectionModel().selectFirst();
            }
        });

        TextField scoreField = new TextField(); scoreField.setPromptText("Score (0 - 20)"); styleInput(scoreField);

        TableView<Grade> table = new TableView<>(grades);
        styleTable(table);
        table.getColumns().addAll(
                col("Student ID", "studentId", 90),
                col("Student Name", "studentName", 150),
                col("Sem", "semester", 55),
                col("Module", "module", 260),
                col("Score (/20)", "score", 85),
                col("Status", "status", 70)
        );

        table.getSelectionModel().selectedItemProperty().addListener((obs, o, g) -> {
            if (g != null) {
                idField.setText(g.getStudentId());
                nameField.setText(g.getStudentName());
                semesterBox.setValue(g.getSemester());
                moduleBox.setValue(g.getModule());
                scoreField.setText(String.valueOf(g.getScore()));
            }
        });

        Button addBtn = actionBtn("Add", ENSTA_NAVY);
        Button updBtn = actionBtn("Update", ENSTA_PURPLE);
        Button delBtn = actionBtn("Delete", ENSTA_RED);
        Button clrBtn = actionBtn("Clear", "#5B5B66");

        addBtn.setOnAction(e -> {
            try {
                double sc = Double.parseDouble(scoreField.getText().trim());
                if (sc < 0 || sc > 20) return;
                grades.add(new Grade(
                        idField.getText().trim(),
                        nameField.getText().trim(),
                        semesterBox.getValue(),
                        moduleBox.getValue(),
                        sc
                ));
                clrBtn.fire();
            } catch (NumberFormatException ignored) {}
        });
        updBtn.setOnAction(e -> {
            Grade g = table.getSelectionModel().getSelectedItem();
            if (g != null) {
                try {
                    double sc = Double.parseDouble(scoreField.getText().trim());
                    if (sc < 0 || sc > 20) return;
                    g.setStudentId(idField.getText().trim());
                    g.setStudentName(nameField.getText().trim());
                    g.setSemester(semesterBox.getValue());
                    g.setModule(moduleBox.getValue());
                    g.setScore(sc);
                    table.refresh();
                } catch (NumberFormatException ignored) {}
            }
        });
        delBtn.setOnAction(e -> {
            Grade g = table.getSelectionModel().getSelectedItem();
            if (g != null) grades.remove(g);
        });
        clrBtn.setOnAction(e -> {
            idField.clear(); nameField.clear(); scoreField.clear();
            semesterBox.setValue("S1");
            table.getSelectionModel().clearSelection();
        });

        GridPane btns = createButtonGrid(addBtn, updBtn, delBtn, clrBtn);
        form.getChildren().addAll(
                label("Student ID"), idField,
                label("Student Name"), nameField,
                label("Semester (S1 - S4)"), semesterBox,
                label("Module"), moduleBox,
                label("Score / 20"), scoreField,
                new Region(), btns
        );
        layout.getChildren().addAll(form, wrapTable(table));
        return layout;
    }

    // ===================== أدوات التصميم والمساعدة =====================
    private VBox createCardBox(String titleText, double width) {
        VBox box = new VBox(8);
        box.setPadding(new Insets(18));
        box.setPrefWidth(width);
        box.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + ENSTA_NAVY + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 12;"
        );
        box.setEffect(new DropShadow(10, Color.rgb(26, 11, 70, 0.12)));

        Label title = new Label(titleText);
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        title.setTextFill(Color.web(ENSTA_NAVY));
        title.setPadding(new Insets(0, 0, 6, 0));

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: " + ENSTA_RED + ";");

        box.getChildren().addAll(title, sep);
        return box;
    }

    private StackPane wrapTable(TableView<?> table) {
        StackPane wrap = new StackPane(table);
        wrap.setPadding(new Insets(8));
        wrap.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + ENSTA_PURPLE + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 12;"
        );
        wrap.setEffect(new DropShadow(10, Color.rgb(26, 11, 70, 0.12)));
        HBox.setHgrow(wrap, Priority.ALWAYS);
        return wrap;
    }

    private void styleInput(Control c) {
        c.setStyle(
                "-fx-background-color: #FAF9FC;" +
                "-fx-border-color: #CFC8E0;" +
                "-fx-border-radius: 7;" +
                "-fx-background-radius: 7;" +
                "-fx-padding: 6 9;"
        );
    }

    private void styleTable(TableView<?> table) {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setStyle("-fx-background-radius: 8; -fx-border-color: transparent;");
    }

    private Label label(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 12));
        l.setTextFill(Color.web(ENSTA_NAVY));
        return l;
    }

    private Button actionBtn(String text, String color) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setStyle(
                "-fx-background-color: " + color + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 8 12;" +
                "-fx-cursor: hand;"
        );
        return b;
    }

    private GridPane createButtonGrid(Button add, Button upd, Button del, Button clr) {
        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(10);
        g.setPadding(new Insets(10, 0, 0, 0));
        ColumnConstraints c1 = new ColumnConstraints(); c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints(); c2.setPercentWidth(50);
        g.getColumnConstraints().addAll(c1, c2);
        g.add(add, 0, 0); g.add(upd, 1, 0);
        g.add(del, 0, 1); g.add(clr, 1, 1);
        return g;
    }

    private <S, T> TableColumn<S, T> col(String title, String prop, double width) {
        TableColumn<S, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(width);
        return c;
    }

    // ===================== النماذج (Models) =====================
    public static class Student {
        private final StringProperty id, name, level, email;
        public Student(String id, String name, String level, String email) {
            this.id = new SimpleStringProperty(id);
            this.name = new SimpleStringProperty(name);
            this.level = new SimpleStringProperty(level);
            this.email = new SimpleStringProperty(email);
        }
        public String getId() { return id.get(); }
        public void setId(String v) { id.set(v); }
        public String getName() { return name.get(); }
        public void setName(String v) { name.set(v); }
        public String getLevel() { return level.get(); }
        public void setLevel(String v) { level.set(v); }
        public String getEmail() { return email.get(); }
        public void setEmail(String v) { email.set(v); }
    }

    public static class Teacher {
        private final StringProperty id, name, module, email;
        public Teacher(String id, String name, String module, String email) {
            this.id = new SimpleStringProperty(id);
            this.name = new SimpleStringProperty(name);
            this.module = new SimpleStringProperty(module);
            this.email = new SimpleStringProperty(email);
        }
        public String getId() { return id.get(); }
        public void setId(String v) { id.set(v); }
        public String getName() { return name.get(); }
        public void setName(String v) { name.set(v); }
        public String getModule() { return module.get(); }
        public void setModule(String v) { module.set(v); }
        public String getEmail() { return email.get(); }
        public void setEmail(String v) { email.set(v); }
    }

    public static class Grade {
        private final StringProperty studentId, studentName, semester, module, status;
        private final DoubleProperty score;
        public Grade(String studentId, String studentName, String semester, String module, double score) {
            this.studentId = new SimpleStringProperty(studentId);
            this.studentName = new SimpleStringProperty(studentName);
            this.semester = new SimpleStringProperty(semester);
            this.module = new SimpleStringProperty(module);
            this.score = new SimpleDoubleProperty(score);
            this.status = new SimpleStringProperty(score >= 10.0 ? "Pass" : "Fail");
        }
        public String getStudentId() { return studentId.get(); }
        public void setStudentId(String v) { studentId.set(v); }
        public String getStudentName() { return studentName.get(); }
        public void setStudentName(String v) { studentName.set(v); }
        public String getSemester() { return semester.get(); }
        public void setSemester(String v) { semester.set(v); }
        public String getModule() { return module.get(); }
        public void setModule(String v) { module.set(v); }
        public double getScore() { return score.get(); }
        public void setScore(double v) {
            score.set(v);
            status.set(v >= 10.0 ? "Pass" : "Fail");
        }
        public String getStatus() { return status.get(); }
    }

    public static void main(String[] args) {
        launch(args);
    }
}