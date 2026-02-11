import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.Deque;

public class HtmlAnalyzer {

    public static void main(String[] args) {

        if (args.length != 1) {
            System.out.println("URL connection error");
            return;
        }

        String urlString = args[0];

        Deque<String> stack = new ArrayDeque<>();

        int currentDepth = 0;
        int maxDepth = -1;
        String deepestText = null;

        try {
            URL url = new URL(urlString);

            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(url.openStream()))) {

                String line;

                while ((line = br.readLine()) != null) {

                    line = line.trim();

                    if (line.isEmpty())
                        continue;

                    // closing tag
                    if (isClosingTag(line)) {
                        String tag = extractTagName(line);

                        if (stack.isEmpty() || !stack.peek().equals(tag)) {
                            System.out.println("malformed HTML");
                            return;
                        }

                        stack.pop();
                        currentDepth--;
                    }
                    // opening tag
                    else if (isOpeningTag(line)) {
                        String tag = extractTagName(line);
                        stack.push(tag);
                        currentDepth++;
                    }
                    // text line
                    else {
                        if (currentDepth > maxDepth) {
                            maxDepth = currentDepth;
                            deepestText = line;
                        }
                    }
                }
            }

            // unclosed tags
            if (!stack.isEmpty()) {
                System.out.println("malformed HTML");
                return;
            }

            if (deepestText != null) {
                System.out.println(deepestText);
            }

        } catch (Exception e) {
            System.out.println("URL connection error");
        }
    }

    private static boolean isOpeningTag(String line) {
        return line.startsWith("<")
                && line.endsWith(">")
                && !line.startsWith("</");
    }

    private static boolean isClosingTag(String line) {
        return line.startsWith("</")
                && line.endsWith(">");
    }

    private static String extractTagName(String line) {
        if (line.startsWith("</")) {
            return line.substring(2, line.length() - 1);
        } else {
            return line.substring(1, line.length() - 1);
        }
    }
}
