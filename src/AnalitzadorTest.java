import java.io.*;
import java.nio.file.Paths;

public class AnalitzadorTest {
    public static void main(String[] args) {
        String logData = "2026-09-30 INFO Inici\n2026-09-30 ERROR Fallada 1\n2026-09-30 ERROR Fallada 2\n";

        try {
            String java = Paths.get(System.getProperty("java.home"), "bin", "java").toString();
            String classpath = System.getProperty("java.class.path");

            ProcessBuilder pb = new ProcessBuilder(java, "-cp", classpath, "AnalitzadorPrincipal");
            pb.redirectErrorStream(true);
            Process p = pb.start();

            // Write the log string to AnalitzadorPrincipal's System.in
            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(p.getOutputStream()))) {
                writer.write(logData);
                writer.flush();
            }

            // Read and print all console output from AnalitzadorPrincipal
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                }
            }

            int exitCode = p.waitFor();
            System.out.println("EXIT_CODE (AnalitzadorPrincipal) = " + exitCode);

        } catch (IOException | InterruptedException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}