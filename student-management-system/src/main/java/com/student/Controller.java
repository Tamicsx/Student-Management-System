package com.student;

import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.*;

/**
 * Controller for the Student Management System.
 * Handles all CRUD operations and GUI interactions.
 */
public class Controller {

    // ── FXML-injected UI components ───────────────────────────────────────────
    @FXML private TextField           txtName;
    @FXML private TextField           txtCourse;
    @FXML private ChoiceBox<YearLevel> cbYear;

    @FXML private TableView<Student>            table;
    @FXML private TableColumn<Student, Integer> colId;
    @FXML private TableColumn<Student, String>  colName;
    @FXML private TableColumn<Student, String>  colCourse;
    @FXML private TableColumn<Student, String>  colYear;

    // ── Internal state ────────────────────────────────────────────────────────
    private final ObservableList<Student> list = FXCollections.observableArrayList();
    private Connection conn;
    private int selectedId = -1;

    // ── Initialization ────────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        conn = DBConnection.getConnection();

        // Populate ChoiceBox with enum values
        cbYear.getItems().setAll(YearLevel.values());

        // Bind TableView columns to Student properties
        colId.setCellValueFactory(data -> data.getValue().idProperty().asObject());
        colName.setCellValueFactory(data -> data.getValue().nameProperty());
        colCourse.setCellValueFactory(data -> data.getValue().courseProperty());
        colYear.setCellValueFactory(data -> data.getValue().yearLevelProperty());

        // Load all records on startup
        loadData();

        // Row click: populate input fields with selected student's data
        table.setOnMouseClicked(event -> {
            Student selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                selectedId = selected.getId();
                txtName.setText(selected.getName());
                txtCourse.setText(selected.getCourse());

                // Convert stored string back to the matching enum value
                for (YearLevel y : YearLevel.values()) {
                    if (y.toString().equals(selected.getYearLevel())) {
                        cbYear.setValue(y);
                        break;
                    }
                }
            }
        });
    }

    // ── Data loading ──────────────────────────────────────────────────────────


    public void loadData() { // 👈 Change this from loadRecords to loadData
        System.out.println("Fetching fresh data from Supabase...");

        try {
            this.conn = DBConnection.getConnection();

            if (this.conn != null) {
                String query = "SELECT * FROM students;";
                Statement stmt = this.conn.createStatement();
                ResultSet rs = stmt.executeQuery(query);

                // Clear your UI components here before reloading if needed
                // e.g., studentTable.getItems().clear();

                while (rs.next()) {
                    int id = rs.getInt("student_id");
                    String name = rs.getString("name");
                    String year = rs.getString("year_level");
                    String course = rs.getString("course");

                    System.out.println("Found: " + name);
                    // Your code to populate your JavaFX items goes here...
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to load records from database.");
            e.printStackTrace();
        }
    }

    // ── CRUD Operations ───────────────────────────────────────────────────────

    /** INSERT a new student record */
    @FXML
    private void addStudent() {  // 💡 This MUST match the FXML name exactly (no "handle" prefix)
        try {
            this.conn = DBConnection.getConnection();

            if (this.conn != null) {
                String query = "INSERT INTO students (name, year_level, course) VALUES (?, ?, ?);";
                PreparedStatement pstmt = this.conn.prepareStatement(query);

                // Your textfield bindings...
                // pstmt.setString(1, txtName.getText());
                // pstmt.setString(2, txtYear.getText());
                // pstmt.setString(3, txtCourse.getText());

                pstmt.executeUpdate();
                System.out.println("🎉 Record successfully added!");

                loadData(); // Refresh table view
            }
        } catch (SQLException e) {
            System.err.println("❌ Failed to add record.");
            e.printStackTrace();
        }
    }

    /** UPDATE the selected student record */
    @FXML
    private void updateStudent() {
        if (selectedId == -1) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a student from the table to update.");
            return;
        }
        if (!validateInput()) return;

        try {
            String query = "UPDATE students SET name=?, course=?, year_level=? WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, txtName.getText().trim());
            pst.setString(2, txtCourse.getText().trim());
            pst.setString(3, cbYear.getValue().toString());
            pst.setInt(4, selectedId);
            pst.executeUpdate();

            loadData();
            clearFields();
            showAlert(Alert.AlertType.INFORMATION, "Success", "Student record updated successfully.");
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Database Error",
                    "Failed to update record: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** DELETE the selected student record */
    @FXML
    private void deleteStudent() {
        if (selectedId == -1) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a student from the table to delete.");
            return;
        }

        // Confirmation dialog before deleting
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.setContentText("Are you sure you want to delete this student record?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    String query = "DELETE FROM students WHERE id=?";
                    PreparedStatement pst = conn.prepareStatement(query);
                    pst.setInt(1, selectedId);
                    pst.executeUpdate();

                    loadData();
                    clearFields();
                } catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Database Error",
                            "Failed to delete record: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }

    /** Clear all input fields and reset selection */
    @FXML
    private void clearFields() {
        txtName.clear();
        txtCourse.clear();
        cbYear.setValue(null);
        selectedId = -1;
        table.getSelectionModel().clearSelection();
    }

    // ── Validation & Helpers ──────────────────────────────────────────────────

    /**
     * Validates that all input fields are filled before any write operation.
     * @return true if all inputs are valid; false otherwise.
     */
    private boolean validateInput() {
        if (txtName.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Name field cannot be empty.");
            txtName.requestFocus();
            return false;
        }
        if (txtCourse.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Course field cannot be empty.");
            txtCourse.requestFocus();
            return false;
        }
        if (cbYear.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please select a Year Level.");
            return false;
        }
        return true;
    }

    /** Generic alert dialog helper */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
