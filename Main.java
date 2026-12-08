import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

public class Main {
    static boolean inCode = false;
    static String listType = "";
    static String paragraph = "";
    static String quote = "";

    public static void main(String[] args) {
        String filepath = "C:\\Users\\ksura\\Desktop\\README.md";
        if (args.length > 0) {
            filepath = args[0];
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(filepath))) {
            System.out.println("<!DOCTYPE html>");
            System.out.println("<html>");
            System.out.println("<head><meta charset=\"UTF-8\"><title>Converted Document</title></head>");
            System.out.println("<body>");

            String line;
            while ((line = reader.readLine()) != null) {
                processLine(line);
            }

            if (inCode) {
                System.out.println("</code></pre>");
            }
            closeAll();

            System.out.println("</body>");
            System.out.println("</html>");
        }
        catch (FileNotFoundException e) {
            System.out.println("Couldnt locate");
        }
        catch (IOException e) {
            System.out.println("Something went wrong");
        }
    }
    public static void processLine(String line) {
        String t = line.trim();
        if (inCode) {
            if (t.startsWith("```")) {
                System.out.println("</code></pre>");
                inCode = false;
            } else {
                System.out.println(escape(line));
            }
            return;
        }
        if (t.startsWith("```")) {
            closeAll();
            System.out.print("<pre><code>");
            inCode = true;
            return;
        }
        if (t.equals("")) {
            closeAll();
            return;
        }
        if (t.startsWith("#")) {
            int level = 0;
            while (level < t.length() && t.charAt(level) == '#') {
                level++;
            }
            if (level <= 6 && level < t.length() && t.charAt(level) == ' ') {
                closeAll();
                String text = t.substring(level + 1).trim();
                System.out.println("<h" + level + ">" + inline(text) + "</h" + level + ">");
                return;
            }
        }
        if (isHorizontalRule(t)) {
            closeAll();
            System.out.println("<hr>");
            return;
        }
        if (t.startsWith(">")) {
            flushParagraph();
            flushList();
            String content = t.substring(1).trim();
            if (quote.equals("")) {
                quote = content;
            } else {
                quote = quote + " " + content;
            }
            return;
        }
        if (t.startsWith("- ") || t.startsWith("* ") || t.startsWith("+ ")) {
            flushParagraph();
            flushQuote();
            if (!listType.equals("ul")) {
                flushList();
                System.out.println("<ul>");
                listType = "ul";
            }
            System.out.println("  <li>" + inline(t.substring(2).trim()) + "</li>");
            return;
        }
        int dot = t.indexOf(". ");
        if (dot > 0 && isNumber(t.substring(0, dot))) {
            flushParagraph();
            flushQuote();
            if (!listType.equals("ol")) {
                flushList();
                System.out.println("<ol>");
                listType = "ol";
            }
            System.out.println("  <li>" + inline(t.substring(dot + 2).trim()) + "</li>");
            return;
        }
        flushList();
        flushQuote();
        if (paragraph.equals("")) {
            paragraph = t;
        } else {
            paragraph = paragraph + " " + t;
        }
    }
    public static boolean isHorizontalRule(String t) {
        return t.length() >= 3 && t.replace("-", "").equals("");
    }
    public static boolean isNumber(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }
    public static void flushParagraph() {
        if (!paragraph.equals("")) {
            System.out.println("<p>" + inline(paragraph) + "</p>");
            paragraph = "";
        }
    }

    public static void flushList() {
        if (!listType.equals("")) {
            System.out.println("</" + listType + ">");
            listType = "";
        }
    }

    public static void flushQuote() {
        if (!quote.equals("")) {
            System.out.println("<blockquote><p>" + inline(quote) + "</p></blockquote>");
            quote = "";
        }
    }

    public static void closeAll() {
        flushParagraph();
        flushList();
        flushQuote();
    }
    public static String inline(String s) {
        String result = "";
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '`') {
                int end = s.indexOf('`', i + 1);
                if (end != -1) {
                    result += "<code>" + escape(s.substring(i + 1, end)) + "</code>";
                    i = end + 1;
                    continue;
                }
            }
            else if (c == '[') {
                int closeBracket = s.indexOf(']', i + 1);
                if (closeBracket != -1 && closeBracket + 1 < s.length()
                        && s.charAt(closeBracket + 1) == '(') {
                    int closeParen = s.indexOf(')', closeBracket + 2);
                    if (closeParen != -1 && closeParen > closeBracket + 2
                            && s.substring(closeBracket + 2, closeParen).indexOf(' ') == -1) {
                        String text = s.substring(i + 1, closeBracket);
                        String url = s.substring(closeBracket + 2, closeParen);
                        result += "<a href=\"" + escape(url) + "\">" + inline(text) + "</a>";
                        i = closeParen + 1;
                        continue;
                    }
                }
            }
            else if (s.startsWith("**", i)) {
                int end = s.indexOf("**", i + 2);
                if (end > i + 2 && s.charAt(i + 2) != ' ') {
                    result += "<strong>" + inline(s.substring(i + 2, end)) + "</strong>";
                    i = end + 2;
                } else {
                    result += "**";
                    i += 2;
                }
                continue;
            }
            else if (c == '*') {
                int end = s.indexOf('*', i + 1);
                if (end > i + 1 && s.charAt(i + 1) != ' ' && s.charAt(end - 1) != ' ') {
                    result += "<em>" + inline(s.substring(i + 1, end)) + "</em>";
                    i = end + 1;
                    continue;
                }
            }
            result += escape(String.valueOf(c));
            i++;
        }
        return result;
    }

    public static String escape(String s) {
        s = s.replace("&", "&amp;");
        s = s.replace("<", "&lt;");
        s = s.replace(">", "&gt;");
        return s;
    }
}