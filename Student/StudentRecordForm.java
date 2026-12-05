
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.regex.Pattern;

public class StudentRecordForm extends JFrame {

    private static final String FILE_NAME = "students.txt";

    // Monochrome color palette
    private static final Color BLACK = new Color(8, 8, 8);
    private static final Color WHITE = Color.WHITE;
    private static final Color LIGHT = new Color(245, 245, 245);
    private static final Color BORDER = new Color(225, 225, 225);
    private static final Color SECONDARY = new Color(85, 85, 85);

    private static final String FONT = getAvailableFont();

    // Main navigation
    private CardLayout cardLayout;
    private JPanel mainPanel;

    // Student records
    private final ArrayList<Student> students = new ArrayList<>();

    // Add/Edit form
    private JTextField nameField;
    private JComboBox<String> courseCombo;
    private JComboBox<String> yearCombo;
    private JLabel formTitle;
    private JButton saveButton;

    // View screen
    private DefaultTableModel tableModel;
    private JTable studentTable;
    private TableRowSorter<DefaultTableModel> tableSorter;
    private JTextField searchField;
    private JLabel countLabel;
    private JLabel emptyLabel;

    // Editing state
    private int editingIndex = -1;

    public StudentRecordForm() {
        setTitle("Student Record Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);
        setMinimumSize(new Dimension(760, 540));
        setLocationRelativeTo(null);
        setResizable(true);

        loadStudents();

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(WHITE);

        mainPanel.add(createMainMenu(), "MENU");
        mainPanel.add(createAddScreen(), "ADD");
        mainPanel.add(createViewScreen(), "VIEW");

        setContentPane(mainPanel);

        cardLayout.show(mainPanel, "MENU");
    }

    // --------------------------------------------------
    // FONT
    // --------------------------------------------------

    private static String getAvailableFont() {
        String[] availableFonts =
                GraphicsEnvironment
                        .getLocalGraphicsEnvironment()
                        .getAvailableFontFamilyNames();

        for (String font : availableFonts) {
            if (font.equalsIgnoreCase("Roboto")) {
                return "Roboto";
            }
        }

        return "SansSerif";
    }

    // --------------------------------------------------
    // MAIN MENU
    // --------------------------------------------------

    private JPanel createMainMenu() {
        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(WHITE);
        screen.setBorder(new EmptyBorder(35, 55, 35, 55));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(WHITE);

        JLabel systemLabel = createLabel(
                "STUDENT MANAGEMENT SYSTEM",
                12,
                Font.BOLD,
                SECONDARY
        );

        JLabel title = createLabel(
                "Student Records",
                30,
                Font.BOLD,
                BLACK
        );

        JLabel subtitle = createLabel(
                "Manage student information in one place.",
                15,
                Font.PLAIN,
                SECONDARY
        );

        header.add(systemLabel);
        header.add(Box.createVerticalStrut(12));
        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        screen.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(WHITE);

        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(WHITE);
        menuPanel.setBorder(
                new CompoundBorder(
                        new LineBorder(BORDER, 1),
                        new EmptyBorder(30, 35, 30, 35)
                )
        );

        JLabel menuTitle = createLabel(
                "MAIN MENU",
                19,
                Font.BOLD,
                BLACK
        );

        JLabel menuSubtitle = createLabel(
                "Choose an action to continue.",
                14,
                Font.PLAIN,
                SECONDARY
        );

        JButton addButton = createButton(
                "Add Student",
                true
        );

        JButton viewButton = createButton(
                "View Students",
                false
        );

        JButton exitButton = createButton(
                "Exit Application",
                false
        );

        addButton.addActionListener(e -> openAddScreen());
        viewButton.addActionListener(e -> {
            refreshStudentTable();
            cardLayout.show(mainPanel, "VIEW");
        });

        exitButton.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to exit?",
                    "Exit Application",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                dispose();
            }
        });

        menuPanel.add(menuTitle);
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(menuSubtitle);
        menuPanel.add(Box.createVerticalStrut(28));
        menuPanel.add(addButton);
        menuPanel.add(Box.createVerticalStrut(12));
        menuPanel.add(viewButton);
        menuPanel.add(Box.createVerticalStrut(12));
        menuPanel.add(exitButton);

        addButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        viewButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        exitButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        center.add(menuPanel);

        screen.add(center, BorderLayout.CENTER);

        JLabel footer = createLabel(
                "STUDENT RECORD MANAGEMENT SYSTEM  •  VERSION 1.0",
                11,
                Font.PLAIN,
                SECONDARY
        );

        screen.add(footer, BorderLayout.SOUTH);

        return screen;
    }

    // --------------------------------------------------
    // ADD / EDIT STUDENT SCREEN
    // --------------------------------------------------

    private JPanel createAddScreen() {
        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(WHITE);
        screen.setBorder(new EmptyBorder(30, 45, 30, 45));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(WHITE);

        formTitle = createLabel(
                "Add Student",
                27,
                Font.BOLD,
                BLACK
        );

        JLabel subtitle = createLabel(
                "Enter the student's information below.",
                14,
                Font.PLAIN,
                SECONDARY
        );

        header.add(formTitle);
        header.add(Box.createVerticalStrut(7));
        header.add(subtitle);

        screen.add(header, BorderLayout.NORTH);

        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setBackground(WHITE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(WHITE);
        form.setBorder(
                new CompoundBorder(
                        new LineBorder(BORDER, 1),
                        new EmptyBorder(25, 30, 25, 30)
                )
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 0, 7, 0);

        // Name
        gbc.gridy = 0;
        form.add(createFieldLabel("FULL NAME"), gbc);

        nameField = new JTextField();
        styleTextField(nameField);

        gbc.gridy = 1;
        form.add(nameField, gbc);

        // Course
        gbc.gridy = 2;
        form.add(createFieldLabel("COURSE"), gbc);

        String[] courses = {
                "Select or enter a course",
                "BSIT",
                "BSCS",
                "BSIS",
                "BSEMC",
                "BSED",
                "BEED",
                "BSBA",
                "BSA"
        };

        courseCombo = new JComboBox<>(courses);
        courseCombo.setEditable(true);
        courseCombo.setSelectedIndex(0);
        styleCombo(courseCombo);

        gbc.gridy = 3;
        form.add(courseCombo, gbc);

        // Year Level
        gbc.gridy = 4;
        form.add(createFieldLabel("YEAR LEVEL"), gbc);

        String[] years = {
                "Select year level",
                "1st Year",
                "2nd Year",
                "3rd Year",
                "4th Year"
        };

        yearCombo = new JComboBox<>(years);
        yearCombo.setSelectedIndex(0);
        styleCombo(yearCombo);

        gbc.gridy = 5;
        form.add(yearCombo, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        buttonPanel.setBackground(WHITE);

        saveButton = createButton("Save Student", true);
        JButton clearButton = createButton("Clear", false);
        JButton backButton = createButton("Back", false);

        saveButton.addActionListener(e -> saveStudent());
        clearButton.addActionListener(e -> clearForm());
        backButton.addActionListener(e -> {
            clearForm();
            cardLayout.show(mainPanel, "MENU");
        });

        buttonPanel.add(saveButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(backButton);

        gbc.gridy = 6;
        gbc.insets = new Insets(22, 0, 0, 0);
        form.add(buttonPanel, gbc);

        formContainer.add(form);

        screen.add(formContainer, BorderLayout.CENTER);

        return screen;
    }

    private void openAddScreen() {
        editingIndex = -1;

        clearForm();

        formTitle.setText("Add Student");
        saveButton.setText("Save Student");

        cardLayout.show(mainPanel, "ADD");
        nameField.requestFocusInWindow();
    }

    private void openEditScreen() {
        int selectedRow = studentTable.getSelectedRow();

        if (selectedRow == -1) {
            showMessage(
                    "Please select a student to edit.",
                    "No Student Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = studentTable.convertRowIndexToModel(selectedRow);

        editingIndex = modelRow;

        Student student = students.get(editingIndex);

        nameField.setText(student.name);

        courseCombo.setSelectedItem(student.course);

        int yearNumber = Integer.parseInt(student.yearLevel);

        yearCombo.setSelectedIndex(yearNumber);

        formTitle.setText("Edit Student");
        saveButton.setText("Update Student");

        cardLayout.show(mainPanel, "ADD");
        nameField.requestFocusInWindow();
    }

    // --------------------------------------------------
    // VIEW STUDENTS SCREEN
    // --------------------------------------------------

    private JPanel createViewScreen() {
        JPanel screen = new JPanel(new BorderLayout(0, 18));
        screen.setBackground(WHITE);
        screen.setBorder(new EmptyBorder(30, 40, 30, 40));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(WHITE);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(WHITE);

        JLabel title = createLabel(
                "Student Records",
                27,
                Font.BOLD,
                BLACK
        );

        JLabel subtitle = createLabel(
                "Search, edit, and manage saved student information.",
                14,
                Font.PLAIN,
                SECONDARY
        );

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(7));
        titlePanel.add(subtitle);

        countLabel = createLabel(
                "TOTAL STUDENTS: 0",
                12,
                Font.BOLD,
                BLACK
        );

        header.add(titlePanel, BorderLayout.WEST);
        header.add(countLabel, BorderLayout.EAST);

        screen.add(header, BorderLayout.NORTH);

        // Search
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setBackground(WHITE);

        JLabel searchLabel = createLabel(
                "SEARCH",
                12,
                Font.BOLD,
                BLACK
        );

        searchField = new JTextField();
        styleTextField(searchField);
        searchField.setToolTipText("Search by name, course, or year level");

        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        // Table
        String[] columns = {
                "Name",
                "Course",
                "Year Level"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setFont(new Font(FONT, Font.PLAIN, 14));
        studentTable.setRowHeight(42);
        studentTable.setBackground(WHITE);
        studentTable.setForeground(BLACK);
        studentTable.setSelectionBackground(BLACK);
        studentTable.setSelectionForeground(WHITE);
        studentTable.setShowGrid(false);
        studentTable.setIntercellSpacing(new Dimension(0, 0));
        studentTable.setFillsViewportHeight(true);
        studentTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        studentTable.getTableHeader().setFont(
                new Font(FONT, Font.BOLD, 13)
        );

        studentTable.getTableHeader().setBackground(LIGHT);
        studentTable.getTableHeader().setForeground(BLACK);
        studentTable.getTableHeader().setPreferredSize(
                new Dimension(0, 42)
        );

        studentTable.getTableHeader().setReorderingAllowed(false);

        studentTable.setAutoCreateRowSorter(false);

        tableSorter = new TableRowSorter<>(tableModel);
        studentTable.setRowSorter(tableSorter);

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(new LineBorder(BORDER, 1));
        scrollPane.getViewport().setBackground(WHITE);

        studentTable.getColumnModel().getColumn(0).setPreferredWidth(350);
        studentTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        studentTable.getColumnModel().getColumn(2).setPreferredWidth(150);

        // Table area
        JPanel tableArea = new JPanel(new BorderLayout(0, 8));
        tableArea.setBackground(WHITE);

        emptyLabel = createLabel(
                "No student records found.",
                13,
                Font.PLAIN,
                SECONDARY
        );

        emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);

        tableArea.add(scrollPane, BorderLayout.CENTER);
        tableArea.add(emptyLabel, BorderLayout.SOUTH);

        // Center section
        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setBackground(WHITE);
        center.add(searchPanel, BorderLayout.NORTH);
        center.add(tableArea, BorderLayout.CENTER);

        screen.add(center, BorderLayout.CENTER);

        // Buttons
        JPanel buttons = new JPanel(new GridLayout(1, 4, 10, 0));
        buttons.setBackground(WHITE);

        JButton editButton = createButton("Edit Selected", false);
        JButton deleteButton = createButton("Delete Selected", true);
        JButton refreshButton = createButton("Refresh", false);
        JButton backButton = createButton("Back to Menu", false);

        editButton.addActionListener(e -> openEditScreen());
        deleteButton.addActionListener(e -> deleteStudent());
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            refreshStudentTable();
        });
        backButton.addActionListener(e -> {
            searchField.setText("");
            cardLayout.show(mainPanel, "MENU");
        });

        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);
        buttons.add(backButton);

        screen.add(buttons, BorderLayout.SOUTH);

        // Search listener
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {
                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        applySearch();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        applySearch();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        applySearch();
                    }
                }
        );

        refreshStudentTable();

        return screen;
    }

    // --------------------------------------------------
    // SAVE STUDENT
    // --------------------------------------------------

    private void saveStudent() {
        String name = nameField.getText().trim();

        Object courseValue = courseCombo.getEditor().getItem();
        String course = courseValue == null
                ? ""
                : courseValue.toString().trim();

        int yearIndex = yearCombo.getSelectedIndex();

        // Name validation
        if (name.isEmpty()) {
            showMessage(
                    "Please enter the student's full name.",
                    "Missing Name",
                    JOptionPane.WARNING_MESSAGE
            );
            nameField.requestFocusInWindow();
            return;
        }

        if (!name.matches("[\\p{L}][\\p{L}\\p{M} .'-]*")) {
            showMessage(
                    "Please enter a valid name using letters, spaces, periods, apostrophes, or hyphens.",
                    "Invalid Name",
                    JOptionPane.WARNING_MESSAGE
            );
            nameField.requestFocusInWindow();
            return;
        }

        // Course validation
        if (course.isEmpty()
                || course.equalsIgnoreCase("Select or enter a course")) {

            showMessage(
                    "Please select or enter a course.",
                    "Missing Course",
                    JOptionPane.WARNING_MESSAGE
            );
            courseCombo.requestFocusInWindow();
            return;
        }

        // Year validation
        if (yearIndex < 1 || yearIndex > 4) {
            showMessage(
                    "Please select a year level.",
                    "Missing Year Level",
                    JOptionPane.WARNING_MESSAGE
            );
            yearCombo.requestFocusInWindow();
            return;
        }

        String year = String.valueOf(yearIndex);

        Student newStudent = new Student(name, course, year);

        if (editingIndex >= 0) {
            Student oldStudent = students.get(editingIndex);

            students.set(editingIndex, newStudent);

            if (!saveAllStudents()) {
                students.set(editingIndex, oldStudent);
                return;
            }

            editingIndex = -1;

            refreshStudentTable();
            clearForm();

            showMessage(
                    "Student record updated successfully!",
                    "Update Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cardLayout.show(mainPanel, "VIEW");

        } else {
            if (!appendStudent(newStudent)) {
                return;
            }

            students.add(newStudent);

            clearForm();

            showMessage(
                    "Student record saved successfully!",
                    "Save Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // --------------------------------------------------
    // FILE HANDLING
    // --------------------------------------------------

    private boolean appendStudent(Student student) {
        File file = new File(FILE_NAME);

        try {
            boolean needsNewLine =
                    file.exists() && file.length() > 0;

            if (needsNewLine) {
                try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
                    raf.seek(raf.length() - 1);

                    int lastCharacter = raf.read();

                    if (lastCharacter != '\n') {
                        try (FileOutputStream output =
                                     new FileOutputStream(file, true)) {
                            output.write('\n');
                        }
                    }
                }
            }

            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(
                            new FileOutputStream(file, true),
                            StandardCharsets.UTF_8
                    )
            )) {
                writer.write("Name: " + student.name);
                writer.newLine();

                writer.write("Course: " + student.course);
                writer.newLine();

                writer.write("Year Level: " + student.yearLevel);
                writer.newLine();

                writer.newLine();
            }

            return true;

        } catch (IOException e) {
            showMessage(
                    "Unable to save the student record.\n" + e.getMessage(),
                    "File Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;
        }
    }

    private void loadStudents() {
        students.clear();

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return;
        }

        String name = null;
        String course = null;
        String year = null;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        new FileInputStream(file),
                        StandardCharsets.UTF_8
                )
        )) {
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.startsWith("Name:")) {
                    name = line.substring(5).trim();

                } else if (line.startsWith("Course:")) {
                    course = line.substring(7).trim();

                } else if (line.startsWith("Year Level:")) {
                    year = line.substring(11).trim();
                }

                if (name != null && course != null && year != null) {
                    students.add(new Student(name, course, year));

                    name = null;
                    course = null;
                    year = null;
                }
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load student records.\n" + e.getMessage(),
                    "File Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private boolean saveAllStudents() {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(
                        new FileOutputStream(FILE_NAME),
                        StandardCharsets.UTF_8
                )
        )) {
            for (Student student : students) {
                writer.write("Name: " + student.name);
                writer.newLine();

                writer.write("Course: " + student.course);
                writer.newLine();

                writer.write("Year Level: " + student.yearLevel);
                writer.newLine();

                writer.newLine();
            }

            return true;

        } catch (IOException e) {
            showMessage(
                    "Unable to update the student records.\n" + e.getMessage(),
                    "File Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;
        }
    }

    // --------------------------------------------------
    // SEARCH AND TABLE
    // --------------------------------------------------

    private void refreshStudentTable() {
        if (tableModel == null) {
            return;
        }

        tableModel.setRowCount(0);

        for (Student student : students) {
            tableModel.addRow(new Object[]{
                    student.name,
                    student.course,
                    getYearLabel(student.yearLevel)
            });
        }

        updateStudentCount();
        updateEmptyMessage();
    }

    private void applySearch() {
        if (tableSorter == null) {
            return;
        }

        String search = searchField.getText().trim();

        if (search.isEmpty()) {
            tableSorter.setRowFilter(null);
        } else {
            tableSorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(search)
                    )
            );
        }

        updateEmptyMessage();
    }

    private void updateStudentCount() {
        if (countLabel != null) {
            countLabel.setText(
                    "TOTAL STUDENTS: " + students.size()
            );
        }
    }

    private void updateEmptyMessage() {
        if (emptyLabel == null || studentTable == null) {
            return;
        }

        if (students.isEmpty()) {
            emptyLabel.setText(
                    "No student records yet. Add a student to get started."
            );
            emptyLabel.setVisible(true);

        } else if (studentTable.getRowCount() == 0) {
            emptyLabel.setText("No matching students found.");
            emptyLabel.setVisible(true);

        } else {
            emptyLabel.setVisible(false);
        }
    }

    private String getYearLabel(String year) {
        switch (year) {
            case "1":
                return "1st Year";
            case "2":
                return "2nd Year";
            case "3":
                return "3rd Year";
            case "4":
                return "4th Year";
            default:
                return year + " Year";
        }
    }

    // --------------------------------------------------
    // DELETE STUDENT
    // --------------------------------------------------

    private void deleteStudent() {
        int selectedRow = studentTable.getSelectedRow();

        if (selectedRow == -1) {
            showMessage(
                    "Please select a student to delete.",
                    "No Student Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = studentTable.convertRowIndexToModel(selectedRow);

        Student student = students.get(modelRow);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete this student record?\n\n"
                        + "Name: " + student.name + "\n"
                        + "Course: " + student.course + "\n"
                        + "Year Level: " + getYearLabel(student.yearLevel),
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        Student removedStudent = students.remove(modelRow);

        if (!saveAllStudents()) {
            students.add(modelRow, removedStudent);
            refreshStudentTable();
            return;
        }

        refreshStudentTable();

        showMessage(
                "Student record deleted successfully.",
                "Deletion Successful",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // --------------------------------------------------
    // FORM HELPERS
    // --------------------------------------------------

    private void clearForm() {
        nameField.setText("");
        courseCombo.setSelectedIndex(0);
        yearCombo.setSelectedIndex(0);

        editingIndex = -1;

        if (formTitle != null) {
            formTitle.setText("Add Student");
        }

        if (saveButton != null) {
            saveButton.setText("Save Student");
        }

        nameField.requestFocusInWindow();
    }

    private JLabel createFieldLabel(String text) {
        return createLabel(
                text,
                12,
                Font.BOLD,
                BLACK
        );
    }

    private JLabel createLabel(
            String text,
            int size,
            int style,
            Color color
    ) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(FONT, style, size));
        label.setForeground(color);

        return label;
    }

    // --------------------------------------------------
    // COMPONENT STYLING
    // --------------------------------------------------

    private JButton createButton(String text, boolean primary) {
        JButton button = new JButton(text);

        button.setFont(new Font(FONT, Font.BOLD, 13));
        button.setPreferredSize(new Dimension(150, 42));
        button.setMinimumSize(new Dimension(100, 42));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (primary) {
            button.setBackground(BLACK);
            button.setForeground(WHITE);
            button.setBorder(
                    new LineBorder(BLACK, 1)
            );
        } else {
            button.setBackground(WHITE);
            button.setForeground(BLACK);
            button.setBorder(
                    new LineBorder(BORDER, 1)
            );
        }

        button.setOpaque(true);

        return button;
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font(FONT, Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(300, 42));
        field.setBackground(WHITE);
        field.setForeground(BLACK);
        field.setCaretColor(BLACK);

        field.setBorder(
                new CompoundBorder(
                        new LineBorder(BORDER, 1),
                        new EmptyBorder(0, 12, 0, 12)
                )
        );
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font(FONT, Font.PLAIN, 14));
        combo.setPreferredSize(new Dimension(300, 42));
        combo.setBackground(WHITE);
        combo.setForeground(BLACK);

        combo.setBorder(new LineBorder(BORDER, 1));

        Component editor = combo.getEditor().getEditorComponent();

        if (editor instanceof JTextField) {
            JTextField textField = (JTextField) editor;

            textField.setFont(new Font(FONT, Font.PLAIN, 14));
            textField.setForeground(BLACK);
            textField.setBackground(WHITE);
            textField.setBorder(
                    new EmptyBorder(0, 10, 0, 10)
            );
        }
    }

    private void showMessage(
            String message,
            String title,
            int messageType
    ) {
        JOptionPane.showMessageDialog(
                this,
                message,
                title,
                messageType
        );
    }

    // --------------------------------------------------
    // STUDENT CLASS
    // --------------------------------------------------

    private static class Student {
        String name;
        String course;
        String yearLevel;

        Student(String name, String course, String yearLevel) {
            this.name = name;
            this.course = course;
            this.yearLevel = yearLevel;
        }
    }

    // --------------------------------------------------
    // MAIN METHOD
    // --------------------------------------------------

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception e) {
                System.err.println(
                        "Unable to apply system look and feel."
                );
            }

            StudentRecordForm app = new StudentRecordForm();
            app.setVisible(true);
        });
    }
}
