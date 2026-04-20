package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class EmployeeController {

    // ==================== HEADER ====================
    @FXML private Label userLabel;
    @FXML private Label dateTimeLabel;
    @FXML private Label totalEmployeesLabel;
    @FXML private Label presentTodayLabel;
    @FXML private Label absentTodayLabel;
    @FXML private Label onLeaveLabel;
    @FXML private Label overtimeLabel;

    // ==================== TAB 1: EMPLOYÉS ====================
    @FXML private TableView<EmployeeVO> employeeTable;
    @FXML private TableColumn<EmployeeVO, String> colMatricule;
    @FXML private TableColumn<EmployeeVO, String> colFullName;
    @FXML private TableColumn<EmployeeVO, String> colDepartment;
    @FXML private TableColumn<EmployeeVO, String> colPosition;
    @FXML private TableColumn<EmployeeVO, String> colShift;
    @FXML private TableColumn<EmployeeVO, String> colPhone;
    @FXML private TableColumn<EmployeeVO, String> colEmail;
    @FXML private TableColumn<EmployeeVO, String> colStatus;
    @FXML private TableColumn<EmployeeVO, Void> colActions;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> departmentFilter;
    @FXML private Button addEmployeeBtn;

    // ==================== TAB 2: PRÉSENCES ====================
    @FXML private TableView<AttendanceVO> attendanceTable;
    @FXML private TableColumn<AttendanceVO, String> colAttMatricule;
    @FXML private TableColumn<AttendanceVO, String> colAttName;
    @FXML private TableColumn<AttendanceVO, String> colAttDepartment;
    @FXML private TableColumn<AttendanceVO, String> colAttShift;
    @FXML private TableColumn<AttendanceVO, String> colAttCheckIn;
    @FXML private TableColumn<AttendanceVO, String> colAttCheckOut;
    @FXML private TableColumn<AttendanceVO, String> colAttStatus;
    @FXML private TableColumn<AttendanceVO, Void> colAttActions;
    @FXML private DatePicker attendanceDatePicker;
    @FXML private ComboBox<String> attendanceDepartmentFilter;
    @FXML private Button markAllPresentBtn;

    // ==================== TAB 3: PLANNING SHIFTS ====================
    @FXML private TableView<PlanningVO> planningTable;
    @FXML private TableColumn<PlanningVO, String> colPlanEmployee;
    @FXML private TableColumn<PlanningVO, String> colPlanMon;
    @FXML private TableColumn<PlanningVO, String> colPlanTue;
    @FXML private TableColumn<PlanningVO, String> colPlanWed;
    @FXML private TableColumn<PlanningVO, String> colPlanThu;
    @FXML private TableColumn<PlanningVO, String> colPlanFri;
    @FXML private TableColumn<PlanningVO, String> colPlanSat;
    @FXML private TableColumn<PlanningVO, String> colPlanSun;
    @FXML private DatePicker weekStartDatePicker;
    @FXML private ComboBox<String> planningDepartmentFilter;
    @FXML private Button generatePlanningBtn;
    @FXML private Button savePlanningBtn;

    // ==================== TAB 4: CONGÉS & SOLDES ====================
    @FXML private TableView<LeaveRequestVO> leaveRequestsTable;
    @FXML private TableColumn<LeaveRequestVO, String> colLeaveNumber;
    @FXML private TableColumn<LeaveRequestVO, String> colLeaveEmployee;
    @FXML private TableColumn<LeaveRequestVO, String> colLeaveType;
    @FXML private TableColumn<LeaveRequestVO, String> colLeavePeriod;
    @FXML private TableColumn<LeaveRequestVO, Integer> colLeaveDays;
    @FXML private TableColumn<LeaveRequestVO, String> colLeaveStatus;
    @FXML private TableColumn<LeaveRequestVO, Void> colLeaveActions;
    @FXML private TableView<LeaveBalanceVO> leaveBalanceTable;
    @FXML private TableColumn<LeaveBalanceVO, String> colBalEmployee;
    @FXML private TableColumn<LeaveBalanceVO, Double> colBalAnnualTotal;
    @FXML private TableColumn<LeaveBalanceVO, Double> colBalAnnualUsed;
    @FXML private TableColumn<LeaveBalanceVO, Double> colBalAnnualRemaining;
    @FXML private TableColumn<LeaveBalanceVO, Integer> colBalSickTotal;
    @FXML private TableColumn<LeaveBalanceVO, Integer> colBalSickUsed;
    @FXML private TableColumn<LeaveBalanceVO, Integer> colBalSickRemaining;
    @FXML private Label pendingLeavesLabel;

    // ==================== TAB 5: HEURES SUPPLÉMENTAIRES ====================
    @FXML private TableView<OvertimeVO> overtimeTable;
    @FXML private TableColumn<OvertimeVO, String> colOtEmployee;
    @FXML private TableColumn<OvertimeVO, String> colOtDate;
    @FXML private TableColumn<OvertimeVO, Double> colOtHours;
    @FXML private TableColumn<OvertimeVO, Double> colOtRate;
    @FXML private TableColumn<OvertimeVO, String> colOtReason;
    @FXML private TableColumn<OvertimeVO, String> colOtStatus;
    @FXML private TableColumn<OvertimeVO, Void> colOtActions;
    @FXML private Button addOvertimeBtn;
    @FXML private Label overtimePendingLabel;

    // ==================== TAB 6: FORMATIONS ====================
    @FXML private TableView<TrainingVO> trainingTable;
    @FXML private TableColumn<TrainingVO, String> colTrEmployee;
    @FXML private TableColumn<TrainingVO, String> colTrName;
    @FXML private TableColumn<TrainingVO, String> colTrType;
    @FXML private TableColumn<TrainingVO, LocalDate> colTrDate;
    @FXML private TableColumn<TrainingVO, LocalDate> colTrExpiry;
    @FXML private TableColumn<TrainingVO, String> colTrCertificate;
    @FXML private TableColumn<TrainingVO, Void> colTrActions;
    @FXML private Button addTrainingBtn;
    @FXML private Label expiringTrainingsLabel;

    // ==================== TAB 7: ACCIDENTS ====================
    @FXML private TableView<AccidentVO> accidentTable;
    @FXML private TableColumn<AccidentVO, String> colAccDate;
    @FXML private TableColumn<AccidentVO, String> colAccEmployee;
    @FXML private TableColumn<AccidentVO, String> colAccLocation;
    @FXML private TableColumn<AccidentVO, String> colAccInjury;
    @FXML private TableColumn<AccidentVO, Integer> colAccDaysLost;
    @FXML private TableColumn<AccidentVO, String> colAccStatus;
    @FXML private TableColumn<AccidentVO, Void> colAccActions;
    @FXML private Button reportAccidentBtn;
    @FXML private Label openAccidentsLabel;

    // Data lists
    private final ObservableList<EmployeeVO> employeeList = FXCollections.observableArrayList();
    private final ObservableList<AttendanceVO> attendanceList = FXCollections.observableArrayList();
    private final ObservableList<PlanningVO> planningList = FXCollections.observableArrayList();
    private final ObservableList<LeaveRequestVO> leaveList = FXCollections.observableArrayList();
    private final ObservableList<LeaveBalanceVO> balanceList = FXCollections.observableArrayList();
    private final ObservableList<OvertimeVO> overtimeList = FXCollections.observableArrayList();
    private final ObservableList<TrainingVO> trainingList = FXCollections.observableArrayList();
    private final ObservableList<AccidentVO> accidentList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        startClock();
        setupEmployeeTable();
        setupAttendanceTable();
        setupPlanningTable();
        setupLeaveTables();
        setupOvertimeTable();
        setupTrainingTable();
        setupAccidentTable();
        setupFilters();
        loadAllData();
        showUserInfo();
    }

    private void startClock() {
        Timeline clock = new Timeline(new KeyFrame(Duration.ZERO, e -> {
            dateTimeLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy | HH:mm")));
        }), new KeyFrame(Duration.seconds(1)));
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();
    }

    private void setupEmployeeTable() {
        colMatricule.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMatricule()));
        colFullName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFullName()));
        colDepartment.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDepartment()));
        colPosition.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPosition()));
        colShift.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getShift()));
        colPhone.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPhone()));
        colEmail.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));
        colStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

        colActions.setCellFactory(tc -> new TableCell<EmployeeVO, Void>() {
            private final Button editBtn = new Button("✏️");
            {
                editBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-cursor: hand;");
                editBtn.setOnAction(e -> handleEditEmployee(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : editBtn);
            }
        });

        employeeTable.setItems(employeeList);
    }

    private void setupAttendanceTable() {
        colAttMatricule.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMatricule()));
        colAttName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFullName()));
        colAttDepartment.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDepartment()));
        colAttShift.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getShift()));
        colAttCheckIn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCheckIn()));
        colAttCheckOut.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCheckOut()));
        colAttStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

        colAttActions.setCellFactory(tc -> new TableCell<AttendanceVO, Void>() {
            private final Button checkInBtn = new Button("📥");
            private final Button checkOutBtn = new Button("📤");
            private final HBox box = new HBox(5, checkInBtn, checkOutBtn);
            {
                checkInBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-cursor: hand;");
                checkOutBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-cursor: hand;");
                checkInBtn.setOnAction(e -> handleCheckIn(getTableView().getItems().get(getIndex())));
                checkOutBtn.setOnAction(e -> handleCheckOut(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });

        attendanceTable.setItems(attendanceList);
    }

    private void setupPlanningTable() {
        colPlanEmployee.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmployeeName()));
        colPlanMon.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMonday()));
        colPlanTue.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTuesday()));
        colPlanWed.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getWednesday()));
        colPlanThu.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getThursday()));
        colPlanFri.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFriday()));
        colPlanSat.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSaturday()));
        colPlanSun.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSunday()));
        planningTable.setItems(planningList);
    }

    private void setupLeaveTables() {
        colLeaveNumber.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRequestNumber()));
        colLeaveEmployee.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmployeeName()));
        colLeaveType.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLeaveType()));
        colLeavePeriod.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPeriod()));
        colLeaveDays.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getDays()));
        colLeaveStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

        colLeaveActions.setCellFactory(tc -> new TableCell<LeaveRequestVO, Void>() {
            private final Button approveBtn = new Button("✅");
            private final Button rejectBtn = new Button("❌");
            private final HBox box = new HBox(5, approveBtn, rejectBtn);
            {
                approveBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-cursor: hand;");
                rejectBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand;");
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
        leaveRequestsTable.setItems(leaveList);

        colBalEmployee.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmployeeName()));
        colBalAnnualTotal.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getAnnualTotal()));
        colBalAnnualUsed.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getAnnualUsed()));
        colBalAnnualRemaining.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getAnnualRemaining()));
        colBalSickTotal.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getSickTotal()));
        colBalSickUsed.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getSickUsed()));
        colBalSickRemaining.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getSickRemaining()));
        leaveBalanceTable.setItems(balanceList);
    }

    private void setupOvertimeTable() {
        colOtEmployee.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmployeeName()));
        colOtDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormattedDate()));
        colOtHours.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getHours()));
        colOtRate.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getRate()));
        colOtReason.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getReason()));
        colOtStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

        colOtActions.setCellFactory(tc -> new TableCell<OvertimeVO, Void>() {
            private final Button approveBtn = new Button("✅");
            private final HBox box = new HBox(5, approveBtn);
            {
                approveBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-cursor: hand;");
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
        overtimeTable.setItems(overtimeList);
    }

    private void setupTrainingTable() {
        colTrEmployee.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmployeeName()));
        colTrName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTrainingName()));
        colTrType.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTrainingType()));
        colTrDate.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getTrainingDate()));
        colTrExpiry.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getExpiryDate()));
        colTrCertificate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCertificateNumber()));

        colTrActions.setCellFactory(tc -> new TableCell<TrainingVO, Void>() {
            private final Button renewBtn = new Button("🔄");
            {
                renewBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-cursor: hand;");
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : renewBtn);
            }
        });
        trainingTable.setItems(trainingList);
    }

    private void setupAccidentTable() {
        colAccDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormattedDate()));
        colAccEmployee.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmployeeName()));
        colAccLocation.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLocation()));
        colAccInjury.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getInjuryType()));
        colAccDaysLost.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getDaysLost()));
        colAccStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

        colAccActions.setCellFactory(tc -> new TableCell<AccidentVO, Void>() {
            private final Button viewBtn = new Button("👁️");
            {
                viewBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-cursor: hand;");
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : viewBtn);
            }
        });
        accidentTable.setItems(accidentList);
    }

    private void setupFilters() {
        departmentFilter.getItems().addAll("Tous", "ADMIN", "RECEPTION", "LABORATOIRE", "SMP", "PRODUCTION", "COMMERCIAL", "ACHAT", "COMPTABILITE", "SPF");
        departmentFilter.setValue("Tous");
        attendanceDepartmentFilter.getItems().addAll("Tous", "ADMIN", "RECEPTION", "LABORATOIRE", "SMP", "PRODUCTION", "COMMERCIAL", "ACHAT", "COMPTABILITE", "SPF");
        attendanceDepartmentFilter.setValue("Tous");
        planningDepartmentFilter.getItems().addAll("Tous", "ADMIN", "RECEPTION", "LABORATOIRE", "SMP", "PRODUCTION", "COMMERCIAL", "ACHAT", "COMPTABILITE", "SPF");
        planningDepartmentFilter.setValue("Tous");

        attendanceDatePicker.setValue(LocalDate.now());
        weekStartDatePicker.setValue(LocalDate.now().with(java.time.DayOfWeek.MONDAY));
    }

    private void loadAllData() {
        loadEmployees();
        loadAttendance();
        loadPlanning();
        loadLeaveRequests();
        loadLeaveBalances();
        loadOvertime();
        loadTrainings();
        loadAccidents();
        updateStats();
    }

    private void loadEmployees() {
        employeeList.clear();
        employeeList.add(new EmployeeVO("EMP001", "Ahmed Benali", "RECEPTION", "Réceptionnaire", "MATIN", "0550123456", "ahmed.benali@giplait.dz", "Actif"));
        employeeList.add(new EmployeeVO("EMP002", "Fatima Zohra", "LABORATOIRE", "Technicienne", "MATIN", "0550789456", "fatima.zohra@giplait.dz", "Actif"));
        employeeList.add(new EmployeeVO("EMP003", "Karim Mansouri", "SMP", "Gestionnaire", "ADMIN", "0550456789", "karim.mansouri@giplait.dz", "Actif"));
        employeeList.add(new EmployeeVO("EMP004", "Mohamed Slimani", "PRODUCTION", "Chef de ligne", "NUIT", "0550321654", "mohamed.slimani@giplait.dz", "Actif"));
        employeeList.add(new EmployeeVO("ADMIN001", "Admin System", "ADMIN", "Administrateur", "ADMIN", "0550000000", "admin@giplait.dz", "Actif"));
    }

    private void loadAttendance() {
        attendanceList.clear();
        attendanceList.add(new AttendanceVO("EMP001", "Ahmed Benali", "RECEPTION", "MATIN", "06:00", "--:--", "Présent"));
        attendanceList.add(new AttendanceVO("EMP002", "Fatima Zohra", "LABORATOIRE", "MATIN", "06:05", "--:--", "Présent"));
        attendanceList.add(new AttendanceVO("EMP003", "Karim Mansouri", "SMP", "ADMIN", "08:00", "--:--", "Présent"));
        attendanceList.add(new AttendanceVO("EMP004", "Mohamed Slimani", "PRODUCTION", "NUIT", "--:--", "--:--", "Absent"));
    }

    private void loadPlanning() {
        planningList.clear();
        planningList.add(new PlanningVO("Ahmed Benali", "MATIN", "MATIN", "MATIN", "MATIN", "MATIN", "REPOS", "REPOS"));
        planningList.add(new PlanningVO("Fatima Zohra", "MATIN", "MATIN", "MATIN", "MATIN", "MATIN", "REPOS", "REPOS"));
        planningList.add(new PlanningVO("Mohamed Slimani", "NUIT", "NUIT", "NUIT", "NUIT", "NUIT", "REPOS", "REPOS"));
    }

    private void loadLeaveRequests() {
        leaveList.clear();
        leaveList.add(new LeaveRequestVO("CP-240419-001", "Mohamed Slimani", "Congé payé", "20/04/2026 - 25/04/2026", 6, "EN_ATTENTE"));
        leaveList.add(new LeaveRequestVO("ML-240419-001", "Samira Kaddour", "Maladie", "18/04/2026 - 19/04/2026", 2, "EN_ATTENTE"));
        pendingLeavesLabel.setText(leaveList.stream().filter(l -> "EN_ATTENTE".equals(l.getStatus())).count() + " demande(s) en attente");
    }

    private void loadLeaveBalances() {
        balanceList.clear();
        balanceList.add(new LeaveBalanceVO("Ahmed Benali", 30.0, 5.0, 25.0, 15, 0, 15));
        balanceList.add(new LeaveBalanceVO("Fatima Zohra", 30.0, 3.0, 27.0, 15, 2, 13));
        balanceList.add(new LeaveBalanceVO("Mohamed Slimani", 30.0, 12.0, 18.0, 15, 0, 15));
    }

    private void loadOvertime() {
        overtimeList.clear();
        overtimeList.add(new OvertimeVO("Ahmed Benali", LocalDate.now().minusDays(1), 2.5, 1.5, "Réception supplémentaire", "EN_ATTENTE"));
        overtimeList.add(new OvertimeVO("Fatima Zohra", LocalDate.now().minusDays(2), 3.0, 1.5, "Analyses urgentes", "APPROUVE"));
        overtimePendingLabel.setText(overtimeList.stream().filter(o -> "EN_ATTENTE".equals(o.getStatus())).count() + " en attente");
    }

    private void loadTrainings() {
        trainingList.clear();
        trainingList.add(new TrainingVO("Ahmed Benali", "HACCP Niveau 2", "HACCP", LocalDate.now().minusMonths(6), LocalDate.now().plusMonths(6), "HACCP-2026-001"));
        trainingList.add(new TrainingVO("Fatima Zohra", "ISO 22000", "ISO22000", LocalDate.now().minusMonths(3), LocalDate.now().plusMonths(9), "ISO-2026-045"));
        trainingList.add(new TrainingVO("Mohamed Slimani", "Sécurité Incendie", "SECURITE", LocalDate.now().minusMonths(11), LocalDate.now().plusDays(15), "SEC-2025-089"));

        long expiring = trainingList.stream().filter(t -> t.getExpiryDate() != null && t.getExpiryDate().isBefore(LocalDate.now().plusDays(30))).count();
        expiringTrainingsLabel.setText(expiring + " formation(s) expire(nt) bientôt");
    }

    private void loadAccidents() {
        accidentList.clear();
        accidentList.add(new AccidentVO(LocalDateTime.now().minusDays(5), "Mohamed Slimani", "Zone production", "Brûlure légère", "MINOR", 0, "OPEN"));
        accidentList.add(new AccidentVO(LocalDateTime.now().minusDays(15), "Ahmed Benali", "Quai réception", "Chute", "MINOR", 3, "CLOSED"));
        openAccidentsLabel.setText(accidentList.stream().filter(a -> "OPEN".equals(a.getStatus())).count() + " accident(s) ouvert(s)");
    }

    private void updateStats() {
        totalEmployeesLabel.setText(String.valueOf(employeeList.size()));
        presentTodayLabel.setText(String.valueOf(attendanceList.stream().filter(a -> "Présent".equals(a.getStatus())).count()));
        absentTodayLabel.setText(String.valueOf(attendanceList.stream().filter(a -> "Absent".equals(a.getStatus())).count()));
        onLeaveLabel.setText(String.valueOf(leaveList.stream().filter(l -> "APPROUVE".equals(l.getStatus())).count()));

        double totalOvertime = overtimeList.stream().filter(o -> "APPROUVE".equals(o.getStatus())).mapToDouble(OvertimeVO::getHours).sum();
        overtimeLabel.setText(String.format("%.1fh", totalOvertime));
    }

    private void showUserInfo() {
        userLabel.setText("👤 " + SessionManager.getCurrentUserFullName() + " (Admin)");
    }

    // ==================== ACTION HANDLERS ====================

    @FXML private void handleAddEmployee() { openForm("Nouvel Employé", null); }
    private void handleEditEmployee(EmployeeVO emp) { openForm("Modifier Employé", emp); }
    private void openForm(String title, EmployeeVO emp) {
        AlertUtil.showInfo(title, "Formulaire d'employé à implémenter");
    }

    @FXML private void handleRefresh() { loadAllData(); }
    @FXML private void handleRefreshAttendance() { loadAttendance(); }
    @FXML private void handleMarkAllPresent() { AlertUtil.showInfo("Présence", "Tous marqués présents"); }

    private void handleCheckIn(AttendanceVO att) { AlertUtil.showInfo("Check-in", att.getFullName() + " - Entrée enregistrée"); }
    private void handleCheckOut(AttendanceVO att) { AlertUtil.showInfo("Check-out", att.getFullName() + " - Sortie enregistrée"); }

    @FXML private void handleGeneratePlanning() { AlertUtil.showInfo("Planning", "Planning généré"); }
    @FXML private void handleSavePlanning() { AlertUtil.showInfo("Planning", "Planning enregistré"); }

    @FXML private void handleAddOvertime() { AlertUtil.showInfo("Heures Sup", "Déclaration d'heures supplémentaires"); }
    @FXML private void handleAddTraining() { AlertUtil.showInfo("Formation", "Ajout d'une formation"); }
    @FXML private void handleReportAccident() { AlertUtil.showInfo("Accident", "Signalement d'accident"); }

    // ==================== VO CLASSES ====================

    public static class EmployeeVO {
        private final String matricule, fullName, department, position, shift, phone, email, status;
        public EmployeeVO(String m, String fn, String d, String p, String s, String ph, String e, String st) {
            matricule = m; fullName = fn; department = d; position = p; shift = s; phone = ph; email = e; status = st;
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

    public static class AttendanceVO {
        private final String matricule, fullName, department, shift, checkIn, checkOut, status;
        public AttendanceVO(String m, String fn, String d, String s, String ci, String co, String st) {
            matricule = m; fullName = fn; department = d; shift = s; checkIn = ci; checkOut = co; status = st;
        }
        public String getMatricule() { return matricule; }
        public String getFullName() { return fullName; }
        public String getDepartment() { return department; }
        public String getShift() { return shift; }
        public String getCheckIn() { return checkIn; }
        public String getCheckOut() { return checkOut; }
        public String getStatus() { return status; }
    }

    public static class PlanningVO {
        private final String employeeName, monday, tuesday, wednesday, thursday, friday, saturday, sunday;
        public PlanningVO(String en, String mon, String tue, String wed, String thu, String fri, String sat, String sun) {
            employeeName = en; monday = mon; tuesday = tue; wednesday = wed; thursday = thu; friday = fri; saturday = sat; sunday = sun;
        }
        public String getEmployeeName() { return employeeName; }
        public String getMonday() { return monday; }
        public String getTuesday() { return tuesday; }
        public String getWednesday() { return wednesday; }
        public String getThursday() { return thursday; }
        public String getFriday() { return friday; }
        public String getSaturday() { return saturday; }
        public String getSunday() { return sunday; }
    }

    public static class LeaveRequestVO {
        private final String requestNumber, employeeName, leaveType, period, status;
        private final int days;
        public LeaveRequestVO(String rn, String en, String lt, String p, int d, String s) {
            requestNumber = rn; employeeName = en; leaveType = lt; period = p; days = d; status = s;
        }
        public String getRequestNumber() { return requestNumber; }
        public String getEmployeeName() { return employeeName; }
        public String getLeaveType() { return leaveType; }
        public String getPeriod() { return period; }
        public int getDays() { return days; }
        public String getStatus() { return status; }
    }

    public static class LeaveBalanceVO {
        private final String employeeName;
        private final Double annualTotal, annualUsed, annualRemaining;
        private final Integer sickTotal, sickUsed, sickRemaining;
        public LeaveBalanceVO(String en, Double at, Double au, Double ar, Integer st, Integer su, Integer sr) {
            employeeName = en; annualTotal = at; annualUsed = au; annualRemaining = ar;
            sickTotal = st; sickUsed = su; sickRemaining = sr;
        }
        public String getEmployeeName() { return employeeName; }
        public Double getAnnualTotal() { return annualTotal; }
        public Double getAnnualUsed() { return annualUsed; }
        public Double getAnnualRemaining() { return annualRemaining; }
        public Integer getSickTotal() { return sickTotal; }
        public Integer getSickUsed() { return sickUsed; }
        public Integer getSickRemaining() { return sickRemaining; }
    }

    public static class OvertimeVO {
        private final String employeeName, reason, status;
        private final LocalDate overtimeDate;
        private final Double hours, rate;
        public OvertimeVO(String en, LocalDate od, Double h, Double r, String reason, String status) {
            employeeName = en; overtimeDate = od; hours = h; rate = r; this.reason = reason; this.status = status;
        }
        public String getEmployeeName() { return employeeName; }
        public LocalDate getOvertimeDate() { return overtimeDate; }
        public String getFormattedDate() { return overtimeDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")); }
        public Double getHours() { return hours; }
        public Double getRate() { return rate; }
        public String getReason() { return reason; }
        public String getStatus() { return status; }
    }

    public static class TrainingVO {
        private final String employeeName, trainingName, trainingType, certificateNumber;
        private final LocalDate trainingDate, expiryDate;
        public TrainingVO(String en, String tn, String tt, LocalDate td, LocalDate ed, String cn) {
            employeeName = en; trainingName = tn; trainingType = tt; trainingDate = td; expiryDate = ed; certificateNumber = cn;
        }
        public String getEmployeeName() { return employeeName; }
        public String getTrainingName() { return trainingName; }
        public String getTrainingType() { return trainingType; }
        public LocalDate getTrainingDate() { return trainingDate; }
        public LocalDate getExpiryDate() { return expiryDate; }
        public String getCertificateNumber() { return certificateNumber; }
    }

    public static class AccidentVO {
        private final LocalDateTime accidentDate;
        private final String employeeName, location, injuryType, status;
        private final Integer daysLost;
        public AccidentVO(LocalDateTime ad, String en, String loc, String inj, String it, Integer dl, String status) {
            accidentDate = ad; employeeName = en; location = loc; injuryType = inj; daysLost = dl; this.status = status;
        }
        public LocalDateTime getAccidentDate() { return accidentDate; }
        public String getFormattedDate() { return accidentDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")); }
        public String getEmployeeName() { return employeeName; }
        public String getLocation() { return location; }
        public String getInjuryType() { return injuryType; }
        public Integer getDaysLost() { return daysLost; }
        public String getStatus() { return status; }
    }
}