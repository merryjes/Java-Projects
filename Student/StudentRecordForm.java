
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;

public class StudentRecordForm extends JFrame {

    private JTextField nameField;
    private JTextField courseField;
    private JTextField yearField;

    private DefaultListModel<String> listModel;
    private JList<String> studentList;

    private ArrayList<Student> students = new ArrayList<>();

    private CardLayout cardLayout;
    private JPanel mainPanel;

    public StudentRecordForm() {

        setTitle("Student Record Management System");
        setSize(550, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        createMenuScreen();
        createAddScreen();
        createViewScreen();

        add(mainPanel);

        cardLayout.show(mainPanel, "MENU");
    }

    // STUDENT CLASS
    class Student {

        String name;
        String course;
        String year;

        Student(String name, String course, String year) {
            this.name = name;
            this.course = course;
            this.year = year;
        }

        public String toString() {
            return name + " | " + course + " | Year " + year;
        }
    }

    // MAIN MENU
    private void createMenuScreen() {

        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(45, 70, 45, 70));

        JLabel title = new JLabel("STUDENT RECORD SYSTEM");
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setHorizontalAlignment(JLabel.CENTER);

        JButton addButton = new JButton("Add Student");
        JButton viewButton = new JButton("View Students");
        JButton exitButton = new JButton("Exit");

        addButton.addActionListener(e ->
            cardLayout.show(mainPanel, "ADD")
        );

        viewButton.addActionListener(e -> {
            loadStudents();
            updateStudentList();
            cardLayout.show(mainPanel, "VIEW");
        });

        exitButton.addActionListener(e -> {
            int answer = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to exit?",
                "Exit Application",
                JOptionPane.YES_NO_OPTION
            );

            if (answer == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        panel.add(title);
        panel.add(addButton);
        panel.add(viewButton);
        panel.add(exitButton);

        mainPanel.add(panel, "MENU");
    }

    // ADD STUDENT SCREEN
    private void createAddScreen() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));

        JLabel title = new JLabel("ADD STUDENT RECORD");
        title.setFont(new Font("Arial", Font.BOLD, 21));
        title.setHorizontalAlignment(JLabel.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 20));

        nameField = new JTextField();
        courseField = new JTextField();
        yearField = new JTextField();

        formPanel.add(new JLabel("Student Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Course:"));
        formPanel.add(courseField);

        formPanel.add(new JLabel("Year Level:"));
        formPanel.add(yearField);

        JButton saveButton = new JButton("Save");
        JButton clearButton = new JButton("Clear");
        JButton backButton = new JButton("Back");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(saveButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(backButton);

        saveButton.addActionListener(e -> saveStudent());

        clearButton.addActionListener(e -> clearFields());

        backButton.addActionListener(e -> {
            clearFields();
            cardLayout.show(mainPanel, "MENU");
        });

        panel.add(title, BorderLayout.NORTH);
        panel.add(formPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(panel, "ADD");
    }

    // SAVE STUDENT
    private void saveStudent() {

        String name = nameField.getText().trim();
        String course = courseField.getText().trim();
        String year = yearField.getText().trim();

        if (name.isEmpty() || course.isEmpty() || year.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please complete all fields!",
                "Incomplete Information",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        Student student = new Student(name, course, year);

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter("students.txt", true))) {

            writer.write("Name: " + student.name);
            writer.newLine();

            writer.write("Course: " + student.course);
            writer.newLine();

            writer.write("Year Level: " + student.year);
            writer.newLine();

            writer.newLine();

            JOptionPane.showMessageDialog(
                this,
                "Student record saved successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );

            clearFields();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to save student record!",
                "File Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // CLEAR INPUT FIELDS
    private void clearFields() {
        nameField.setText("");
        courseField.setText("");
        yearField.setText("");
    }

    // VIEW STUDENTS SCREEN
    private void createViewScreen() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("SAVED STUDENT RECORDS");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setHorizontalAlignment(JLabel.CENTER);

        listModel = new DefaultListModel<>();
        studentList = new JList<>(listModel);

        studentList.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(studentList);

        JButton deleteButton = new JButton("Delete Selected");
        JButton backButton = new JButton("Back");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(deleteButton);
        buttonPanel.add(backButton);

        deleteButton.addActionListener(e -> deleteStudent());

        backButton.addActionListener(e ->
            cardLayout.show(mainPanel, "MENU")
        );

        panel.add(title, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(panel, "VIEW");
    }

    // LOAD STUDENTS FROM FILE
    private void loadStudents() {

        students.clear();

        try (BufferedReader reader = new BufferedReader(
                new FileReader("students.txt"))) {

            String line;

            String name = null;
            String course = null;
            String year = null;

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

        } catch (FileNotFoundException e) {
            // No records file exists yet.

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to read student records!",
                "File Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // DISPLAY STUDENTS
    private void updateStudentList() {

        listModel.clear();

        for (Student student : students) {
            listModel.addElement(student.toString());
        }

        if (students.isEmpty()) {
            listModel.addElement("No student records found.");
        }
    }

    // DELETE SELECTED STUDENT
    private void deleteStudent() {

        int selectedIndex = studentList.getSelectedIndex();

        if (selectedIndex == -1 || students.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a student to delete!",
                "No Selection",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        Student selectedStudent = students.get(selectedIndex);

        int answer = JOptionPane.showConfirmDialog(
            this,
            "Delete this student?\n\n" +
            selectedStudent.toString(),
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {

            students.remove(selectedIndex);

            if (saveAllStudents()) {

                updateStudentList();

                JOptionPane.showMessageDialog(
                    this,
                    "Student record deleted successfully!",
                    "Deleted",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                loadStudents();
                updateStudentList();
            }
        }
    }

    // REWRITE FILE AFTER DELETION
    private boolean saveAllStudents() {

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter("students.txt", false))) {

            for (Student student : students) {

                writer.write("Name: " + student.name);
                writer.newLine();

                writer.write("Course: " + student.course);
                writer.newLine();

                writer.write("Year Level: " + student.year);
                writer.newLine();

                writer.newLine();
            }

            return true;

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to update student records!",
                "File Error",
                JOptionPane.ERROR_MESSAGE
            );

            return false;
        }
    }

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            StudentRecordForm form = new StudentRecordForm();
            form.setVisible(true);
        });
    }
}
