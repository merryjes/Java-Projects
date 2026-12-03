import java.util.Scanner;
import java.io.FileWriter;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.BufferedReader;

public class Main {
    public static void main(String[] args) {            
        Scanner sc = new Scanner(System.in);
        int choice = 0;

        do {
            System.out.println("\n===== STUDENT RECORD FILE MANAGER BY SYNTAXWITHPURPOSE =====");
            System.out.println("1. Add Student");
            System.out.println("2. View Student Records");
            System.out.println("3. Exit");
            System.out.print("\nEnter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    sc.nextLine();
                    System.out.println("\n===== ADD STUDENT =====");        
                    System.out.print("Enter your name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter your course (e.g: BSIT): ");
                    String course = sc.nextLine();
                    System.out.print("Enter your year level (e.g: 1): ");
                    int yearlvl = sc.nextInt();


                    try { 
                        FileWriter fw = new FileWriter("students.txt", true);
                        BufferedWriter bw = new BufferedWriter(fw);

                        bw.write("Name: " + name);             //Group name: SyntaxWithPurpose
                        bw.newLine();                          //Members: Baloro, Jonathan 
                        bw.write("Course: " + course);                 // Caminero, Alethea Charis
                        bw.newLine();                                 // Mabaylan, Princess Margareth
                        bw.write("Year Level: " + yearlvl);           // Saldua, Merry Jes
                        bw.newLine();
                        bw.newLine();
                        bw.close();
                    } catch (IOException e) {
                        System.out.println("Error saving to file: " + e.getMessage());  
                    }

                    System.out.println("\nName: " + name);  
                    System.out.println("Course: " + course);    
                    System.out.println("Year Level: " + yearlvl);
                    System.out.println("Student Successfully Added!!!");
                    break;
                      
                case 2:
                    System.out.println("\n===== SAVED STUDENT RECORDS =====");
                    try {
                        FileReader fr = new FileReader("students.txt");
                        BufferedReader br = new BufferedReader(fr); 

                        String line;                                  //Group name: SyntaxWithPurpose
                        while ((line = br.readLine()) != null) {      //Members: Baloro, Jonathan 
                            System.out.println(line);                 // Caminero, Alethea Charis
                        }                                              // Mabaylan, Princess Margareth
                                                                        // Saldua, Merry Jes 
                        br.close();
                    } catch (IOException e) {
                        System.out.println("Error reading file: " + e.getMessage());
                    }
                    break;

                case 3:
                    System.out.println("\n===== EXIT =====");
                    System.out.println("Thankies for using the program");
                    break;

                default:
                    System.out.println("Invalid choice. Please enter 1, 2, or 3.");
            }
        } while (choice != 3);

        sc.close();
    }
}