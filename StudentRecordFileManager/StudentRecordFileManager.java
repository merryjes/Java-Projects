
import java.io.*;
import java.util.Scanner;

public class StudentRecordFileManager {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);
        int choice = 0;

        do {
            System.out.println("\n===== STUDENT RECORD FILE MANAGER =====");
            System.out.println();
            System.out.println("1. Add Student Record");
            System.out.println("2. View Student Records");
            System.out.println("3. Exit");
            System.out.println();

            System.out.print("Enter choice: ");
            choice = input.nextInt();
            input.nextLine();

            switch (choice) {

                case 1:
                    System.out.print("\nEnter Student Name: ");
                    String name = input.nextLine();

                    System.out.print("Enter Course: ");
                    String course = input.nextLine();

                    System.out.print("Enter Year Level: ");
                    String yearLevel = input.nextLine();

                    try {
                        FileWriter file = new FileWriter("students.txt", true);
                        BufferedWriter writer = new BufferedWriter(file);

                        writer.write("Name: " + name);
                        writer.newLine();
                        writer.write("Course: " + course);
                        writer.newLine();
                        writer.write("Year Level: " + yearLevel);
                        writer.newLine();
                        writer.newLine();

                        writer.close();

                        System.out.println("\nStudent record saved successfully!");

                    } catch (IOException e) {
                        System.out.println("An error occurred while saving the record.");
                    }
                    break;

                case 2:
                    System.out.println("\n===== SAVED STUDENT RECORDS =====");
                    System.out.println();

                    try {
                        BufferedReader reader = new BufferedReader(
                            new FileReader("students.txt")
                        );

                        String record;
                        boolean hasRecords = false;

                        while ((record = reader.readLine()) != null) {
                            System.out.println(record);
                            hasRecords = true;
                        }

                        reader.close();

                        if (!hasRecords) {
                            System.out.println("No student records found.");
                        }

                    } catch (IOException e) {
                        System.out.println("No student records found.");
                    }
                    break;

                case 3:
                    System.out.println("\nThank you for using the program!");
                    break;

                default:
                    System.out.println("\nInvalid choice. Please try again.");
            }

        } while (choice != 3);

        input.close();
    }
}
