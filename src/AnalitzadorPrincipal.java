import java.io.*;
import java.nio.file.Paths;
import java.util.Scanner;

public class AnalitzadorPrincipal {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Escriu el nom del fitxer log: ");
        String arxiu = scanner.nextLine();
        scanner.close();

        try {
            String java = Paths.get(System.getProperty("java.home"),"bin","java").toString();
            String classpath = System.getProperty("java.class.path");
            ProcessBuilder pb1 = new ProcessBuilder( java, "-cp", classpath, "FiltreLog", "ERROR");
            ProcessBuilder pb2 = new ProcessBuilder( java, "-cp", classpath, "FiltreLog", "WARNING");
            pb1.redirectError(new File("errors_filtre.log"));
            pb2.redirectError(new File("errors_filtre.log"));
            Process p1 = pb1.start();
            Process p2 = pb2.start();

            BufferedWriter writerErr = new BufferedWriter(new OutputStreamWriter(p1.getOutputStream()));
            BufferedReader readerErr = new BufferedReader(new InputStreamReader(p1.getInputStream()));
            BufferedWriter writerWarn = new BufferedWriter(new OutputStreamWriter(p2.getOutputStream()));
            BufferedReader readerWarn = new BufferedReader(new InputStreamReader(p2.getInputStream()));

            BufferedReader brSortida = new BufferedReader(new FileReader(arxiu));

            String currentLine;
            String outputLine;
            String finalCount1 = "ERR";
            String finalCount2 = "ERR";
            try {
                while ((currentLine = brSortida.readLine()) != null) {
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

                    System.out.println(outputLine); //Activar si se quiere ver la lectura del log mientras se analiza
                }

                System.out.println(); //Separador
                // Si termina el proceso hijo sin errores, enviamos el comando de salida
                if (p1.isAlive()) {
                    writerErr.write("COMMAND_EXITPROC");
                    writerErr.newLine();
                    writerErr.flush();
                    currentLine = readerErr.readLine();
                    if (currentLine != null) {
                        System.out.println(currentLine);
                        finalCount1 = "" + currentLine.charAt(currentLine.length() - 1);
                    }
                }
                if (p2.isAlive()) {
                    writerWarn.write("COMMAND_EXITPROC");
                    writerWarn.newLine();
                    writerWarn.flush();
                    currentLine = readerWarn.readLine();
                    if (currentLine != null) {
                        System.out.println(currentLine);
                        finalCount2 = "" + currentLine.charAt(currentLine.length() - 1);
                    }
                }
            } catch (IOException e) {
                //Si el hijo se cierra por una línea en blanco, lo muestra por consola
                System.out.println("Avís Filtrelog: Un procés fill s'ha tancat de manera abrupta");
                if (p1.isAlive()) p1.destroyForcibly();
                if (p2.isAlive()) p2.destroyForcibly();
            }

            int exitCode1 = 1;
            int exitCode2 = 1;
            if (p1.isAlive() && p2.isAlive()){
                exitCode1 = p1.waitFor();
                System.out.println("EXIT_CODE (ErrorLog) = " + exitCode1);
                exitCode2 = p2.waitFor();
                System.out.println("EXIT_CODE (WarnLog) = " + exitCode2);
            }

            //Finalmente, se imprime el resultado final
            System.out.println("\nRESULTAT: ERRORS=" + finalCount1 + " | WARNINGS=" + finalCount2 + " | EXIT_CODE=" + (exitCode1 + exitCode2));

            // Si el hijo se cierra por un error, el writer también se cierra con él, así que no hace falta cerrar otra vez
            if (p1.isAlive()) writerErr.close();
            if (p2.isAlive()) writerWarn.close();
            readerErr.close();
            readerWarn.close();
            brSortida.close();
        } catch (IOException e) {
            System.out.println("Error IOException: " + e.getMessage());
        } catch (InterruptedException e) {
            System.out.println("Error InterruptedException: " + e.getMessage());
        }
    }
}