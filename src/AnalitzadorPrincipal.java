import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;

public class AnalitzadorPrincipal {
    public static void main(String[] args) {
        try {
            //String logInput = new String(System.in.readAllBytes(), StandardCharsets.UTF_8);
            String logInput = "2026-09-30 INFO Inici" +
                    "\n2026-09-30 ERROR Fallada 1" +
                    "\n2026-09-30 WARNING Advertencia 1" +
                    "\n2026-09-30 ERROR Fallada 3" +
                    "\n2026-09-30 ERROR Fallada 3" +
                    "\n2026-09-30 WARNING Advertencia 2" +
                    "\n2026-09-30 WARNING Advertencia 3";

            String java = Paths.get(System.getProperty("java.home"), "bin", "java").toString();
            String classpath = System.getProperty("java.class.path");
            ProcessBuilder pb1 = new ProcessBuilder(java, "-cp", classpath, "FiltreLog", "ERROR");
            ProcessBuilder pb2 = new ProcessBuilder(java, "-cp", classpath, "FiltreLog", "WARNING");
            pb1.redirectError(new File("errors_filtre.log"));
            pb2.redirectError(ProcessBuilder.Redirect.appendTo(new File("errors_filtre.log")));
            Process p1 = pb1.start();
            Process p2 = pb2.start();

            BufferedWriter writerErr = new BufferedWriter(new OutputStreamWriter(p1.getOutputStream()));
            BufferedReader readerErr = new BufferedReader(new InputStreamReader(p1.getInputStream()));
            BufferedWriter writerWarn = new BufferedWriter(new OutputStreamWriter(p2.getOutputStream()));
            BufferedReader readerWarn = new BufferedReader(new InputStreamReader(p2.getInputStream()));

            BufferedReader brSortida = new BufferedReader(new StringReader(logInput));

            String currentLine;
            String finalCount1 = "ERR";
            String finalCount2 = "ERR";
            try {
                while ((currentLine = brSortida.readLine()) != null) {
                    writerErr.write(currentLine);
                    writerErr.newLine();
                    writerErr.flush();

                    writerWarn.write(currentLine);
                    writerWarn.newLine();
                    writerWarn.flush();
                }

                // Si termina el proceso hijo sin errores, enviamos el comando de salida para recibir el resultado
                if (p1.isAlive()) {
                    writerErr.write("COMMAND_EXITPROC");
                    writerErr.newLine();
                    writerErr.flush();
                    currentLine = readerErr.readLine();
                    if (currentLine != null) {
                        System.out.println(currentLine + " ERRORS TROBATS");
                        finalCount1 = currentLine;
                    }
                }
                if (p2.isAlive()) {
                    writerWarn.write("COMMAND_EXITPROC");
                    writerWarn.newLine();
                    writerWarn.flush();
                    currentLine = readerWarn.readLine();
                    if (currentLine != null) {
                        System.out.println(currentLine + " WARNINGS TROBATS");
                        finalCount2 = currentLine;
                    }
                }
            } catch (IOException e) {
                // Si el hijo se cierra por una línea en blanco, lo muestra por consola
                System.out.println("Avís Filtrelog: Un procés fill s'ha tancat de manera abrupta");
                if (p1.isAlive()) p1.destroyForcibly();
                if (p2.isAlive()) p2.destroyForcibly();
            }

            int exitCode1 = 1;
            int exitCode2 = 1;
            int finalExitCode = 1;
            if (p1.isAlive() && p2.isAlive()) {
                exitCode1 = p1.waitFor();
                System.out.println("EXIT_CODE (ErrorLog) = " + exitCode1);
                exitCode2 = p2.waitFor();
                System.out.println("EXIT_CODE (WarnLog) = " + exitCode2);
            }
            if (exitCode1 + exitCode2 == 0){
                finalExitCode = 0;
            }

            // Finalmente, se imprime el resultado final
            System.out.println("RESULTAT: ERRORS=" + finalCount1 + " | WARNINGS=" + finalCount2 + " | EXIT_CODE=" + finalExitCode);

            if (p1.isAlive()) writerErr.close();
            if (p2.isAlive()) writerWarn.close();
            readerErr.close();
            readerWarn.close();
            brSortida.close();

            if (exitCode1 + exitCode2 > 0){
                System.exit(1);
            }
        } catch (IOException e) {
            System.out.println("Error IOException: " + e.getMessage());
        } catch (InterruptedException e) {
            System.out.println("Error InterruptedException: " + e.getMessage());
        }
    }
}