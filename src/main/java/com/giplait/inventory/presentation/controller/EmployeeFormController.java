package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;

public class EmployeeFormController {

    @FXML private Label formTitleLabel;
    @FXML private Label matriculeDisplayLabel;
    @FXML private Label matriculeField;

    // Personal Info
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private DatePicker birthDatePicker;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextArea addressArea;

    // Professional Info
    @FXML private ComboBox<String> departmentCombo;
    @FXML private TextField positionField;
    @FXML private ComboBox<String> shiftCombo;
    @FXML private DatePicker hireDatePicker;
    @FXML private ComboBox<String> managerCombo;
    @FXML private CheckBox activeCheckBox;

    // User Account
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private ComboBox<String> roleCombo;
    @FXML private CheckBox createAccountCheckBox;

    @FXML private Label errorLabel;
    @FXML private Button saveButton;

    private EmployeeVO employee;
    private boolean isEditMode = false;
    private Runnable onSaveCallback;

    @FXML
    public void initialize() {
        setupDepartmentCombo();
        setupShiftCombo();
        setupRoleCombo();
        setupManagerCombo();
        setupCreateAccountToggle();

        // Set default dates
        hireDatePicker.setValue(LocalDate.now());
    }

    private void setupDepartmentCombo() {
        departmentCombo.getItems().addAll(
                "ADMIN", "RECEPTION", "LABORATOIRE", "SMP",
                "PRODUCTION", "COMMERCIAL", "ACHAT", "COMPTABILITE", "SPF", "MAINTENANCE"
        );
    }

    private void setupShiftCombo() {
        shiftCombo.getItems().addAll("MATIN", "APRES_MIDI", "NUIT", "ADMIN");
        shiftCombo.setValue("ADMIN");
    }

    private void setupRoleCombo() {
        roleCombo.getItems().addAll(
                "ADMIN", "RECEPTION", "LABORATOIRE", "SMP",
                "PRODUCTION", "COMMERCIAL", "ACHAT", "COMPTABILITE", "SPF", "CONSULTANT"
        );
        roleCombo.setValue("CONSULTANT");
    }

    private void setupManagerCombo() {
        managerCombo.getItems().addAll(
                "Aucun",
                "Ahmed Benali (RECEPTION)",
                "Karim Mansouri (SMP)",
                "Mohamed Slimani (PRODUCTION)",
                "Admin System (ADMIN)"
        );
        managerCombo.setValue("Aucun");
    }

    private void setupCreateAccountToggle() {
        createAccountCheckBox.selectedProperty().addListener((obs, old, selected) -> {
            usernameField.setDisable(!selected);
            passwordField.setDisable(!selected);
            confirmPasswordField.setDisable(!selected);
            roleCombo.setDisable(!selected);

            if (!selected) {
                usernameField.clear();
                passwordField.clear();
                confirmPasswordField.clear();
            }
        });
    }

    /**
     * Set employee for edit mode
     */
    public void setEmployee(EmployeeVO employee) {
        this.employee = employee;
        this.isEditMode = true;

        formTitleLabel.setText("Modifier Employé");
        matriculeDisplayLabel.setText("Matricule: " + employee.getMatricule());
        matriculeField.setText(employee.getMatricule());

        // Parse full name
        String fullName = employee.getFullName();
        int spaceIndex = fullName.indexOf(' ');
        if (spaceIndex > 0) {
            firstNameField.setText(fullName.substring(0, spaceIndex));
            lastNameField.setText(fullName.substring(spaceIndex + 1));
        } else {
            firstNameField.setText(fullName);
        }

        phoneField.setText(employee.getPhone());
        emailField.setText(employee.getEmail());
        departmentCombo.setValue(employee.getDepartment());
        positionField.setText(employee.getPosition());
        shiftCombo.setValue(employee.getShift());
        activeCheckBox.setSelected("Actif".equals(employee.getStatus()));

        // Disable account creation for existing employees
        createAccountCheckBox.setSelected(false);
        createAccountCheckBox.setDisable(true);
    }

    /**
     * Set callback for when employee is saved
     */
    public void setOnSaveCallback(Runnable callback) {
        this.onSaveCallback = callback;
    }

    @FXML
    private void handleSave() {
        if (!validateForm()) {
            return;
        }

        // Build employee data
        String fullName = firstNameField.getText().trim() + " " + lastNameField.getText().trim();

        if (isEditMode) {
            AlertUtil.showInfo("Succès", "Employé " + fullName + " modifié avec succès !");
        } else {
            String matricule = generateMatricule();
            AlertUtil.showInfo("Succès",
                    "Employé " + fullName + " créé avec succès !\n\n" +
                            "Matricule: " + matricule);
        }

        if (createAccountCheckBox.isSelected() && !isEditMode) {
            AlertUtil.showInfo("Compte créé",
                    "Compte utilisateur créé pour " + usernameField.getText());
        }

        if (onSaveCallback != null) {
            onSaveCallback.run();
        }

        closeWindow();
    }

    private boolean validateForm() {
        if (firstNameField.getText().trim().isEmpty()) {
            showError("Le prénom est requis");
            return false;
        }

        if (lastNameField.getText().trim().isEmpty()) {
            showError("Le nom est requis");
            return false;
        }

        if (emailField.getText().trim().isEmpty()) {
            showError("L'email est requis");
            return false;
        }

        if (departmentCombo.getValue() == null) {
            showError("Le département est requis");
            return false;
        }

        if (positionField.getText().trim().isEmpty()) {
            showError("Le poste est requis");
            return false;
        }

        if (createAccountCheckBox.isSelected()) {
            if (usernameField.getText().trim().isEmpty()) {
                showError("Le nom d'utilisateur est requis");
                return false;
            }

            if (passwordField.getText().isEmpty()) {
                showError("Le mot de passe est requis");
                return false;
            }

            if (!passwordField.getText().equals(confirmPasswordField.getText())) {
                showError("Les mots de passe ne correspondent pas");
                return false;
            }

            if (roleCombo.getValue() == null) {
                showError("Le rôle est requis");
                return false;
            }
        }

        return true;
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    private String generateMatricule() {
        String deptCode = departmentCombo.getValue().substring(0, 3).toUpperCase();
        int random = (int)(Math.random() * 1000);
        return deptCode + String.format("%03d", random);
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) formTitleLabel.getScene().getWindow()).close();
    }

    // VO Class for employee data
    public static class EmployeeVO {
        private final String matricule;
        private final String fullName;
        private final String department;
        private final String position;
        private final String shift;
        private final String phone;
        private final String email;
        private final String status;

        public EmployeeVO(String matricule, String fullName, String department,
                          String position, String shift, String phone, String email, String status) {
            this.matricule = matricule;
            this.fullName = fullName;
            this.department = department;
            this.position = position;
            this.shift = shift;
            this.phone = phone;
            this.email = email;
            this.status = status;
        }

        public String getMatricule() { return matricule; }
        public String getFullName() { return fullName; }
        public String getDepartment() { return department; }
        public String getPosition() { return position; }
        public String getShift() { return shift; }
        public String getPhone() { return phone; }
        public String getEmail() { return email; }
        public String getStatus() { return status; }
    }
}