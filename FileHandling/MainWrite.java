package FileHandling;

import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;

public class MainWrite {

    public static void main(String[] args) {
        try(FileWriter writer = new FileWriter(
            "/home/jessy/Desktop/DearDiary.txt")){

                writer.write("""
                    Dear diary,
                    I love Programming 
                    Tralalelo Tralala
                    Capuccino Capucinna
                    Tungtung Sahurr
                    """);

                System.out.println("SUCCESSFUL: FILE HAS BEEN WRITTEN");

            }catch (IOException e){
                System.out.println("ERROR: " + e.getMessage());

            }


    

         }
    }
