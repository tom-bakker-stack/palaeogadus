package Engine.Support;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class Writer{

    /**
     * Method to write this object's string representation to a file
     * @param file path to write to
     * @throws IOException if the contents cannot be written to disk
     */
    public void write(String file) throws IOException {
        write(file, this.toString());
    }

    /**
     * Method to write the given contents to a file
     * @param path path to write to
     * @param contents contents to write
     * @throws IOException if the contents cannot be written to disk
     */
    public static void write(String path, String contents) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path))) {
            bw.write(contents);
        }
    }

}
