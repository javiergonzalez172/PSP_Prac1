import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;

public class FiltreLog {
    public static void main(String[] args) {
        String[] wordsearch = args.length > 0 ? args : new String[]{"ERROR"};

        int errorCount = 0;
        int warnCount = 0;
        boolean hasInput = false;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(System.in))) {
            String input;
            while ((input = br.readLine()) != null) {
                hasInput = true;
                if (input.isBlank()) {
                    System.err.println("[ERROR] Text buit");
                    System.exit(1);
                }
                if (input.equals("COMMAND_EXITPROC")) {
                    break;
                }
                if (input.contains("ERROR") && Arrays.asList(wordsearch).contains("ERROR")) {
                    errorCount++;
                }
                if (input.contains("WARNING") && Arrays.asList(wordsearch).contains("WARNING")) {
                    warnCount++;
                }
            }

            if (!hasInput) {
                System.err.println("[ERROR] No s'ha rebut cap entrada");
                System.exit(1);
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Error de lectura/escritura en el procés fill: " + e.getMessage());
            System.exit(1);
        } finally {
            String result = "";
            if (Arrays.asList(wordsearch).contains("ERROR")) {
                result += errorCount;
            }
            if (Arrays.asList(wordsearch).contains("WARNING")) {
                result += warnCount;
            }
            System.out.println(result);
            System.exit(0);
        }
    }
}