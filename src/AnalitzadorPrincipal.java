import java.io.*;
import java.nio.file.Paths;

public class AnalitzadorPrincipal {
    public static void main(String[] args) {
        try {
            BufferedReader stdinReader = new BufferedReader(new InputStreamReader(System.in));
            StringBuilder inputBuilder = new StringBuilder();
            String rawLine;
            while ((rawLine = stdinReader.readLine()) != null) {
                if (inputBuilder.length() > 0) {
                    inputBuilder.append("\n");
                }
                inputBuilder.append(rawLine);
            }

            // Convert literal "\n" sequences (if sent as an escaped single line) and split into lines
            String fullLogString = inputBuilder.toString().replace("\\n", "\n");
            String[] lines = fullLogString.isEmpty() ? new String[0] : fullLogString.split("\\R", -1);

            String java = Paths.get(System.getProperty("java.home"), "bin", "java").toString();
            String classpath = System.getProperty("java.class.path");
            ProcessBuilder pb1 = new ProcessBuilder(java, "-cp", classpath, "FiltreLog", "ERROR");
            ProcessBuilder pb2 = new ProcessBuilder(java, "-cp", classpath, "FiltreLog", "WARNING");
            pb1.redirectError(new File("errors_filtre.log"));
            pb2.redirectError(new File("errors_filtre.log"));
            Process p1 = pb1.start();
            Process p2 = pb2.start();

            BufferedWriter writerErr = new BufferedWriter(new OutputStreamWriter(p1.getOutputStream()));
            BufferedReader readerErr = new BufferedReader(new InputStreamReader(p1.getInputStream()));
            BufferedWriter writerWarn = new BufferedWriter(new OutputStreamWriter(p2.getOutputStream()));
            BufferedReader readerWarn = new BufferedReader(new InputStreamReader(p2.getInputStream()));

            String outputLine;
            String finalCount1 = "ERR";
            String finalCount2 = "ERR";

            try {
                for (String currentLine : lines) {
                    writerErr.write(currentLine);
                    writerErr.newLine();
                    writerErr.flush();

                    outputLine = readerErr.readLine();
                    if (outputLine == null) {
                        break; // El hijo terminó inesperadamente
                    }

                    writerWarn.write(currentLine);
                    writerWarn.newLine();
                    writerWarn.flush();

                    outputLine = readerWarn.readLine();
                    if (outputLine == null) {
                        break; // El hijo terminó inesperadamente
                    }

                    System.out.println(outputLine);
                }

                System.out.println(); // Separador

                // Si termina el proceso hijo sin errores, enviamos el comando de salida
                if (p1.isAlive()) {
                    writerErr.write("COMMAND_EXITPROC");
                    writerErr.newLine();
                    writerErr.flush();
                    String res1 = readerErr.readLine();
                    if (res1 != null) {
                        System.out.println(res1);
                        finalCount1 = res1.substring(res1.lastIndexOf(":") + 1).trim();
                    }
                }
                if (p2.isAlive()) {
                    writerWarn.write("COMMAND_EXITPROC");
                    writerWarn.newLine();
                    writerWarn.flush();
                    String res2 = readerWarn.readLine();
                    if (res2 != null) {
                        System.out.println(res2);
                        finalCount2 = res2.substring(res2.lastIndexOf(":") + 1).trim();
                    }
                }
            } catch (IOException e) {
                // Si el hijo se cierra por una línea en blanco, lo muestra por consola
                System.out.println("Avís Filtrelog: Un procés fill s'ha tancat de manera abrupta");
                if (p1.isAlive()) p1.destroyForcibly();
                if (p2.isAlive()) p2.destroyForcibly();
            }

            int exitCode1 = p1.waitFor();
            System.out.println("EXIT_CODE (ErrorLog) = " + exitCode1);
            int exitCode2 = p2.waitFor();
            System.out.println("EXIT_CODE (WarnLog) = " + exitCode2);

            // Finalmente, se imprime el resultado final
            System.out.println("\nRESULTAT: ERRORS=" + finalCount1 + " | WARNINGS=" + finalCount2 + " | EXIT_CODE=" + (exitCode1 + exitCode2));

            if (p1.isAlive()) writerErr.close();
            if (p2.isAlive()) writerWarn.close();
            readerErr.close();
            readerWarn.close();
        } catch (IOException e) {
            System.out.println("Error IOException: " + e.getMessage());
        } catch (InterruptedException e) {
            System.out.println("Error InterruptedException: " + e.getMessage());
        }
    }
}