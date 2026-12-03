    import java.util.Scanner;
    import java.io.FileWriter;
    import java.io.IOException;
    public class Main{
        public static void main(String[] args){
            Scanner sc = new Scanner(System.in);


          int choice = 0;

          do{
            System.out.println("Student Record File Manager");
            System.out.println("1. Add Student");
            System.out.println("2. View Student Records");
            System.out.println("3. Exit");
            System.out.print("\nEnter your choice: ");
            choice = sc.nextInt();

            switch(choice){
                case 1: 
                     sc.nextLine();
                     System.out.println("Add student");
                     System.out.print("Enter your name: ");
                     String name = sc.nextLine();
                     System.out.print("Enter your course (e.g: BSIT): ");
                     String course = sc.nextLine();
                     System.out.print("Enter your year level (e.g: 1): ");
                     int yearlvl = sc.nextInt();


                     try{
                        FileWriter fw = new FileWriter("students.txt", true); 
                        fw.write(name + "-" + course + "course" + "-" + yearlvl + "\n");   
                        fw.close(); 
                     }catch(IOException  e) {
                            System.out.println("Error saving to file: " + e.getMessage());
                     }


                     System.out.println("\nName: " +name);
                     System.out.println("Course:"+course );
                     System.out.println("Year Level: "+ yearlvl);
                     System.out.println("Student Successfully Added!!!");
                     break; 


                case 2:
                    System.out.println("View Student Records");
                    break;

                case 3:
                    System.out.println("Thankies for using ts");
                    break;


            }


            
          }while(choice!=3);    
          



        }
    }

