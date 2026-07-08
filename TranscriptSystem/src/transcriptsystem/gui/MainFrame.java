package transcriptsystem.gui;

import transcriptsystem.exceptions.*;
import transcriptsystem.model.*;
import transcriptsystem.service.TranscriptManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Main application window. Demonstrates EVENT-DRIVEN PROGRAMMING,
 * GUI COMPONENT HANDLING (JTabbedPane, JTable, JComboBox, dialogs),
 * INPUT VALIDATION, and EXCEPTION HANDLING throughout every operation.
 */
public class MainFrame extends JFrame {

    private final TranscriptManager manager = new TranscriptManager();

    // Register Student tab
    private JTextField studentIdField, firstNameField, lastNameField, emailField, programmeField;

    // Register Course tab
    private JTextField courseCodeField, courseTitleField;
    private JSpinner creditHoursSpinner;

    // Record Grade tab
    private JTextField gradeStudentIdField;
    private JComboBox<Course> courseCombo;
    private JComboBox<Semester> semesterCombo;
    private JComboBox<Grade> gradeCombo;

    // All Records table
    private DefaultTableModel tableModel;
    private JTable table;

    // Transcript tab
    private JTextField transcriptIdField;
    private JTextArea transcriptArea;

    // Dashboard
    private StatCard totalStudentsCard, avgCgpaCard, topClassCard, totalCoursesCard;
    private PieChartPanel pieChart;
    private BarChartPanel barChart;

    public MainFrame() {
        super("Academic Transcript Generation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        tryLoadData();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Register Student", IconFactory.coloredDot(new Color(46, 204, 113), "+"), buildStudentPanel());
        tabs.addTab("Course Catalog", IconFactory.coloredDot(new Color(52, 152, 219), "C"), buildCoursePanel());
        tabs.addTab("Record Grade", IconFactory.coloredDot(new Color(230, 126, 34), "G"), buildGradePanel());
        tabs.addTab("All Records", IconFactory.coloredDot(new Color(26, 188, 156), "="), buildTablePanel());
        tabs.addTab("Transcript", IconFactory.coloredDot(new Color(241, 196, 15), "T"), buildTranscriptPanel());
        tabs.addTab("Dashboard", IconFactory.coloredDot(new Color(155, 89, 182), "%"), buildDashboardPanel());

        add(tabs);
        refreshTable();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                try {
                    manager.saveToFile();
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(MainFrame.this,
                            "Warning: could not save data - " + ex.getMessage(),
                            "Save Error", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
    }

    private void tryLoadData() {
        try {
            manager.loadFromFile();
        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(this,
                    "Could not load saved data (starting fresh): " + e.getMessage(),
                    "Load Notice", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ---------------- REGISTER STUDENT TAB ----------------
    private JPanel buildStudentPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        studentIdField = new JTextField(20);
        firstNameField = new JTextField(20);
        lastNameField = new JTextField(20);
        emailField = new JTextField(20);
        programmeField = new JTextField(20);

        String[] labels = {"Student ID:", "First Name:", "Last Name:", "Email:", "Programme:"};
        JComponent[] fields = {studentIdField, firstNameField, lastNameField, emailField, programmeField};

        for (int i = 0; i < labels.length; i++) {
            c.gridx = 0; c.gridy = i; c.weightx = 0;
            panel.add(new JLabel(labels[i]), c);
            c.gridx = 1; c.weightx = 1;
            panel.add(fields[i], c);
        }

        JButton addBtn = new JButton("Register Student");
        addBtn.addActionListener(e -> onAddStudent());
        c.gridx = 1; c.gridy = labels.length; c.weightx = 0; c.anchor = GridBagConstraints.EAST;
        panel.add(addBtn, c);

        return panel;
    }

    private void onAddStudent() {
        try {
            Student s = new Student(
                    studentIdField.getText(), firstNameField.getText(), lastNameField.getText(),
                    emailField.getText(), programmeField.getText());
            manager.registerStudent(s);
            JOptionPane.showMessageDialog(this, "Student registered successfully.");
            studentIdField.setText(""); firstNameField.setText(""); lastNameField.setText("");
            emailField.setText(""); programmeField.setText("");
            refreshTable();
            refreshCourseCombo();
            refreshDashboard();
        } catch (InvalidInputException | DuplicateRecordException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- COURSE CATALOG TAB ----------------
    private JPanel buildCoursePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        courseCodeField = new JTextField(10);
        courseTitleField = new JTextField(20);
        creditHoursSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 6, 1));
        JButton addCourseBtn = new JButton("Add Course");

        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Course Code:"), c);
        c.gridx = 1; form.add(courseCodeField, c);
        c.gridx = 2; form.add(new JLabel("Title:"), c);
        c.gridx = 3; form.add(courseTitleField, c);
        c.gridx = 4; form.add(new JLabel("Credit Hours:"), c);
        c.gridx = 5; form.add(creditHoursSpinner, c);
        c.gridx = 6; form.add(addCourseBtn, c);

        DefaultTableModel courseModel = new DefaultTableModel(new Object[]{"Code", "Title", "Credit Hours"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable courseTable = new JTable(courseModel);

        addCourseBtn.addActionListener(e -> {
            try {
                Course course = new Course(courseCodeField.getText(), courseTitleField.getText(),
                        (int) creditHoursSpinner.getValue());
                manager.registerCourse(course);
                courseModel.addRow(new Object[]{course.getCode(), course.getTitle(), course.getCreditHours()});
                courseCodeField.setText(""); courseTitleField.setText("");
                refreshCourseCombo();
                JOptionPane.showMessageDialog(this, "Course added to catalog.");
            } catch (InvalidInputException | DuplicateRecordException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(courseTable), BorderLayout.CENTER);
        return panel;
    }

    // ---------------- RECORD GRADE TAB ----------------
    private JPanel buildGradePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        gradeStudentIdField = new JTextField(15);
        courseCombo = new JComboBox<>();
        semesterCombo = new JComboBox<>(Semester.values());
        gradeCombo = new JComboBox<>(Grade.values());
        JButton recordBtn = new JButton("Record Grade");

        String[] labels = {"Student ID:", "Course:", "Semester:", "Grade:"};
        JComponent[] fields = {gradeStudentIdField, courseCombo, semesterCombo, gradeCombo};
        for (int i = 0; i < labels.length; i++) {
            c.gridx = 0; c.gridy = i; c.weightx = 0;
            panel.add(new JLabel(labels[i]), c);
            c.gridx = 1; c.weightx = 1;
            panel.add(fields[i], c);
        }

        recordBtn.addActionListener(e -> {
            try {
                Course selectedCourse = (Course) courseCombo.getSelectedItem();
                if (selectedCourse == null) {
                    throw new RecordNotFoundException("Please add at least one course to the catalog first.");
                }
                manager.recordGrade(gradeStudentIdField.getText().trim(), selectedCourse.getCode(),
                        (Semester) semesterCombo.getSelectedItem(), (Grade) gradeCombo.getSelectedItem());
                JOptionPane.showMessageDialog(this, "Grade recorded successfully.");
                refreshTable();
                refreshDashboard();
            } catch (RecordNotFoundException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        c.gridx = 1; c.gridy = labels.length; c.weightx = 0; c.anchor = GridBagConstraints.EAST;
        panel.add(recordBtn, c);

        return panel;
    }

    private void refreshCourseCombo() {
        if (courseCombo == null) return;
        courseCombo.removeAllItems();
        for (Course course : manager.getAllCourses()) {
            courseCombo.addItem(course);
        }
    }

    // ---------------- ALL RECORDS TAB ----------------
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Name", "Programme", "Credit Hrs", "CGPA", "Classification"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton refreshBtn = new JButton("Refresh");
        JButton deleteBtn = new JButton("Delete Selected");
        refreshBtn.addActionListener(e -> refreshTable());
        deleteBtn.addActionListener(e -> onDeleteSelected());
        buttons.add(refreshBtn);
        buttons.add(deleteBtn);
        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    private void onDeleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a row first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete student " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            manager.deleteStudent(id);
            refreshTable();
            refreshDashboard();
        } catch (RecordNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Student s : manager.getAllStudents()) {
            tableModel.addRow(new Object[]{
                    s.getId(), s.getFullName(), s.getProgramme(), s.getTotalCreditHours(),
                    String.format("%.2f", s.getCgpa()), s.getClassification()
            });
        }
    }

    // ---------------- TRANSCRIPT TAB ----------------
    private JPanel buildTranscriptPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel top = new JPanel(new BorderLayout(5, 5));
        transcriptIdField = new JTextField();
        JButton generateBtn = new JButton("Generate Transcript");
        top.add(new JLabel("Student ID: "), BorderLayout.WEST);
        top.add(transcriptIdField, BorderLayout.CENTER);
        top.add(generateBtn, BorderLayout.EAST);

        transcriptArea = new JTextArea();
        transcriptArea.setEditable(false);
        transcriptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        generateBtn.addActionListener(e -> {
            try {
                String report = manager.generateTranscript(transcriptIdField.getText().trim());
                transcriptArea.setText(report);
            } catch (RecordNotFoundException | InsufficientDataException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Generate Transcript", JOptionPane.WARNING_MESSAGE);
            }
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(transcriptArea), BorderLayout.CENTER);
        return panel;
    }

    // ---------------- DASHBOARD TAB ----------------
    private JPanel buildDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 247, 250));

        JPanel cardsRow = new JPanel(new GridLayout(1, 4, 15, 0));
        cardsRow.setOpaque(false);
        totalStudentsCard = new StatCard("Total Students", "0", new Color(52, 152, 219));
        avgCgpaCard = new StatCard("Average CGPA", "0.00", new Color(46, 204, 113));
        topClassCard = new StatCard("Top Classification", "-", new Color(155, 89, 182));
        totalCoursesCard = new StatCard("Courses Offered", "0", new Color(230, 126, 34));
        cardsRow.add(totalStudentsCard);
        cardsRow.add(avgCgpaCard);
        cardsRow.add(topClassCard);
        cardsRow.add(totalCoursesCard);

        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 15, 0));
        chartsRow.setOpaque(false);
        chartsRow.add(titledChartPanel("Classification Distribution", pieChart = new PieChartPanel()));
        chartsRow.add(titledChartPanel("Average CGPA by Programme", barChart = new BarChartPanel()));

        panel.add(cardsRow, BorderLayout.NORTH);
        panel.add(chartsRow, BorderLayout.CENTER);

        refreshDashboard();
        return panel;
    }

    private JPanel titledChartPanel(String title, JPanel chart) {
        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.setColor(new Color(225, 228, 232));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(12, 12, 12, 12));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        titleLabel.setForeground(new Color(60, 60, 60));
        wrapper.add(titleLabel, BorderLayout.NORTH);
        wrapper.add(chart, BorderLayout.CENTER);
        return wrapper;
    }

    private void refreshDashboard() {
        if (totalStudentsCard == null) return;

        totalStudentsCard.updateValue(String.valueOf(manager.getTotalStudents()));
        avgCgpaCard.updateValue(String.format("%.2f", manager.getOverallAverageCgpa()));
        totalCoursesCard.updateValue(String.valueOf(manager.getTotalCourses()));

        Map<String, Integer> distribution = manager.getClassificationDistribution();
        pieChart.setData(distribution);
        String topClass = distribution.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("-");
        topClassCard.updateValue(topClass);

        barChart.setData(manager.getAverageCgpaByProgramme());
    }
}
