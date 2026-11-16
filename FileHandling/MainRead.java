
package FileHandling;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class MainRead {

    public static void main(String[] args) {

        try (BufferedReader reader = new BufferedReader(
        new FileReader("/home/jessy/Desktop/DearDairyWrong.txt"))) {
            String line;

            while ((line = reader.readLine()) != null) {

                System.out.println(line);

            }

        } catch (IOException e) {

            System.out.println("ERROR: FILE CANNOT BE READ");
            System.out.println("Details: " + e.getMessage());

        }

    }
}
