package com.monomaxia.gnoseon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Questions for the Sudden Death mode «ΤΑΧΥΤΕΡΟ ΜΥΑΛΟ». They are made by code, not read from the
 * question files, in four equally likely categories: words and letters, arithmetic, logic and
 * patterns, time and measures. Every question has one right answer among four options.
 */
public final class FastMindQuestions {

    public static final String[] CATEGORIES = {"ΛΕΞΕΙΣ ΚΑΙ ΓΡΑΜΜΑΤΑ", "ΜΑΘΗΜΑΤΙΚΑ", "ΛΟΓΙΚΗ ΚΑΙ ΜΟΤΙΒΑ", "ΧΡΟΝΟΣ ΚΑΙ ΜΕΤΡΗΣΕΙΣ"};

    public static final class Question {
        public final String category;
        public final String prompt;
        public final String[] options;
        public final int correctIndex;
        public final String explanation;

        Question(String category, String prompt, String[] options, int correctIndex, String explanation) {
            this.category = category;
            this.prompt = prompt;
            this.options = options;
            this.correctIndex = correctIndex;
            this.explanation = explanation == null ? "" : explanation;
        }

        public String correctAnswer() {
            return options[correctIndex];
        }

        // A printable character that never appears in a question: control characters such as
        // U+001F are not valid in the XML file SharedPreferences writes.
        private static final String SEP = "␞";

        /** One line, for saving a round that is in progress. */
        public String encode() {
            StringBuilder b = new StringBuilder();
            b.append(category).append(SEP).append(prompt).append(SEP).append(explanation).append(SEP).append(correctIndex);
            for (String o : options) b.append(SEP).append(o);
            return b.toString();
        }

        /** The question saved by encode(), or null if the text is not one. */
        public static Question decode(String s) {
            if (s == null || s.isEmpty()) return null;
            try {
                String[] p = s.split(Pattern.quote(SEP), -1);
                if (p.length != 8) return null;
                int correct = Integer.parseInt(p[3]);
                if (correct < 0 || correct > 3) return null;
                return new Question(p[0], p[1], new String[]{p[4], p[5], p[6], p[7]}, correct, p[2]);
            } catch (Throwable t) {
                return null;
            }
        }
    }

    private FastMindQuestions() { }

    /** A new question from a random category. */
    public static Question generate(Random r) {
        for (int attempt = 0; attempt < 20; attempt++) {
            try {
                Question q;
                switch (r.nextInt(4)) {
                    case 0: q = words(r); break;
                    case 1: q = maths(r); break;
                    case 2: q = logic(r); break;
                    default: q = time(r); break;
                }
                if (q != null) return q;
            } catch (RuntimeException ignored) {
                // A generator that cannot make a valid question this time just tries again.
            }
        }
        return make(CATEGORIES[1], "Πόσο κάνει 7 × 8;", "56", list("54", "58", "63"), "");
    }

    // ---------------------------------------------------------------------------------------
    // 1. Words and letters

    static final String ALPHABET = "ΑΒΓΔΕΖΗΘΙΚΛΜΝΞΟΠΡΣΤΥΦΧΨΩ";

    // Common words, in capitals without accents, so every letter counts once and there is no
    // doubt about diphthongs or accents.
    static final String[] WORDS = {
            "ΘΕΣΣΑΛΟΝΙΚΗ", "ΚΑΛΗΜΕΡΑ", "ΠΑΠΑΓΑΛΟΣ", "ΠΟΔΟΣΦΑΙΡΟ", "ΤΗΛΕΟΡΑΣΗ", "ΑΥΤΟΚΙΝΗΤΟ", "ΘΑΛΑΣΣΑ",
            "ΠΑΡΑΘΥΡΟ", "ΒΙΒΛΙΟΘΗΚΗ", "ΚΑΡΠΟΥΖΙ", "ΜΠΑΝΑΝΑ", "ΠΟΡΤΟΚΑΛΙ", "ΣΟΚΟΛΑΤΑ", "ΕΛΕΦΑΝΤΑΣ",
            "ΚΑΜΗΛΟΠΑΡΔΑΛΗ", "ΑΕΡΟΠΛΑΝΟ", "ΛΕΩΦΟΡΕΙΟ", "ΠΟΔΗΛΑΤΟ", "ΜΑΘΗΜΑΤΙΚΑ", "ΓΕΩΓΡΑΦΙΑ", "ΙΣΤΟΡΙΑ",
            "ΚΑΛΟΚΑΙΡΙ", "ΧΕΙΜΩΝΑΣ", "ΦΘΙΝΟΠΩΡΟ", "ΑΝΟΙΞΗ", "ΚΥΡΙΑΚΗ", "ΠΑΡΑΣΚΕΥΗ", "ΔΕΚΕΜΒΡΙΟΣ",
            "ΣΕΠΤΕΜΒΡΙΟΣ", "ΦΕΒΡΟΥΑΡΙΟΣ", "ΚΟΥΖΙΝΑ", "ΚΡΕΒΑΤΟΚΑΜΑΡΑ", "ΜΠΑΛΚΟΝΙ", "ΤΡΑΠΕΖΙ", "ΚΑΡΕΚΛΑ",
            "ΚΑΘΡΕΦΤΗΣ", "ΟΜΠΡΕΛΑ", "ΠΑΠΟΥΤΣΙΑ", "ΓΥΑΛΙΑ", "ΚΙΘΑΡΑ", "ΠΙΑΝΟ", "ΤΡΑΓΟΥΔΙ", "ΘΕΑΤΡΟ",
            "ΚΙΝΗΜΑΤΟΓΡΑΦΟΣ", "ΜΟΥΣΕΙΟ", "ΝΟΣΟΚΟΜΕΙΟ", "ΣΧΟΛΕΙΟ", "ΠΑΝΕΠΙΣΤΗΜΙΟ", "ΑΘΗΝΑ", "ΠΑΤΡΑ",
            "ΗΡΑΚΛΕΙΟ", "ΛΑΡΙΣΑ", "ΚΑΛΑΜΑΤΑ", "ΚΕΡΚΥΡΑ", "ΣΑΝΤΟΡΙΝΗ", "ΜΥΚΟΝΟΣ", "ΡΟΔΟΣ", "ΚΡΗΤΗ",
            "ΟΛΥΜΠΟΣ", "ΑΚΡΟΠΟΛΗ", "ΠΑΡΘΕΝΩΝΑΣ", "ΧΕΛΩΝΑ", "ΔΕΛΦΙΝΙ", "ΚΑΓΚΟΥΡΟ", "ΚΡΟΚΟΔΕΙΛΟΣ",
            "ΠΕΤΑΛΟΥΔΑ", "ΜΕΛΙΣΣΑ", "ΑΛΕΠΟΥ", "ΛΙΟΝΤΑΡΙ", "ΤΙΓΡΗΣ", "ΑΛΟΓΟ", "ΠΡΟΒΑΤΟ", "ΚΟΤΟΠΟΥΛΟ",
            "ΣΚΥΛΟΣ", "ΝΤΟΜΑΤΑ", "ΑΓΓΟΥΡΙ", "ΚΡΕΜΜΥΔΙ", "ΜΑΡΟΥΛΙ", "ΠΑΤΑΤΑ", "ΚΟΛΟΚΥΘΙ", "ΜΕΛΙΤΖΑΝΑ",
            "ΜΑΚΑΡΟΝΙΑ", "ΠΑΓΩΤΟ", "ΠΟΡΤΟΚΑΛΑΔΑ", "ΛΕΜΟΝΑΔΑ", "ΣΟΥΒΛΑΚΙ", "ΜΟΥΣΑΚΑΣ", "ΠΑΣΤΙΤΣΙΟ",
            "ΤΥΡΟΠΙΤΑ", "ΣΠΑΝΑΚΟΠΙΤΑ", "ΚΟΥΛΟΥΡΙ", "ΥΠΟΛΟΓΙΣΤΗΣ", "ΚΙΝΗΤΟ", "ΠΛΗΚΤΡΟΛΟΓΙΟ", "ΦΩΤΟΓΡΑΦΙΑ",
            "ΕΦΗΜΕΡΙΔΑ", "ΠΕΡΙΟΔΙΚΟ", "ΗΛΙΟΒΑΣΙΛΕΜΑ", "ΚΕΡΑΥΝΟΣ", "ΒΡΟΧΗ", "ΧΙΟΝΙ", "ΣΥΝΝΕΦΟ", "ΑΣΤΕΡΙ",
            "ΦΕΓΓΑΡΙ", "ΠΛΑΝΗΤΗΣ", "ΔΙΑΣΤΗΜΑ", "ΑΣΤΡΟΝΑΥΤΗΣ", "ΒΟΥΝΟ", "ΠΟΤΑΜΙ", "ΛΙΜΝΗ", "ΔΑΣΟΣ",
            "ΕΡΗΜΟΣ", "ΝΗΣΙ", "ΠΑΡΑΛΙΑ", "ΚΑΡΑΒΙ", "ΛΙΜΑΝΙ", "ΦΑΡΟΣ", "ΓΕΦΥΡΑ", "ΔΡΟΜΟΣ", "ΠΛΑΤΕΙΑ",
            "ΓΕΙΤΟΝΙΑ", "ΟΙΚΟΓΕΝΕΙΑ", "ΓΙΑΓΙΑ", "ΠΑΠΠΟΥΣ", "ΑΔΕΡΦΟΣ", "ΞΑΔΕΡΦΗ", "ΔΑΣΚΑΛΟΣ", "ΓΙΑΤΡΟΣ",
            "ΜΑΓΕΙΡΑΣ", "ΠΥΡΟΣΒΕΣΤΗΣ", "ΑΣΤΥΝΟΜΙΚΟΣ", "ΠΟΔΟΣΦΑΙΡΙΣΤΗΣ", "ΚΟΛΥΜΒΗΣΗ", "ΜΑΡΑΘΩΝΙΟΣ",
            "ΠΡΩΤΑΘΛΗΜΑ", "ΔΙΑΙΤΗΤΗΣ", "ΣΦΥΡΙΧΤΡΑ", "ΚΑΠΕΛΟ", "ΚΑΛΤΣΑ", "ΜΠΟΥΚΑΛΙ", "ΠΟΤΗΡΙ", "ΚΟΥΤΑΛΙ",
            "ΜΑΧΑΙΡΙ", "ΠΙΡΟΥΝΙ", "ΚΑΤΣΑΡΟΛΑ", "ΨΥΓΕΙΟ", "ΚΛΙΜΑΤΙΣΤΙΚΟ", "ΚΑΝΑΠΕΣ", "ΜΑΞΙΛΑΡΙ", "ΚΟΥΒΕΡΤΑ"
    };

    private static Question words(Random r) {
        String c = CATEGORIES[0];
        String w = WORDS[r.nextInt(WORDS.length)];
        switch (r.nextInt(7)) {
            case 0:
                return number(r, c, "Πόσα γράμματα έχει η λέξη " + w + ";", w.length(), spaced(w), 1, -2, -1, 1, 2);
            case 1: {
                // A letter the word has at least twice when it can, so it is worth counting.
                List<Character> repeated = new ArrayList<>();
                List<Character> all = new ArrayList<>();
                for (int i = 0; i < w.length(); i++) {
                    char ch = w.charAt(i);
                    if (!all.contains(ch)) all.add(ch);
                    if (count(w, ch) >= 2 && !repeated.contains(ch)) repeated.add(ch);
                }
                List<Character> pool = repeated.isEmpty() ? all : repeated;
                char letter = pool.get(r.nextInt(pool.size()));
                return number(r, c, "Πόσα «" + letter + "» έχει η λέξη " + w + ";", count(w, letter), spaced(w), 1, -1, 1, 2, -2);
            }
            case 2: {
                int pos = 2 + r.nextInt(Math.min(w.length(), 7) - 1);
                char answer = w.charAt(pos - 1);
                return letterQuestion(r, c, "Ποιο είναι το " + pos + "ο γράμμα της λέξης " + w + ";", answer,
                        neighbours(w, pos - 1), spaced(w.substring(0, pos)) + " → " + answer);
            }
            case 3: {
                int pos = 2 + r.nextInt(3);
                int index = w.length() - pos;
                char answer = w.charAt(index);
                return letterQuestion(r, c, "Ποιο είναι το " + pos + "ο γράμμα από το τέλος της λέξης " + w + ";", answer,
                        neighbours(w, index), "… " + spaced(w.substring(index)) + " → " + answer);
            }
            case 4: {
                // Four words with the same first letter, so the order is decided further in.
                Map<Character, List<String>> byFirst = new HashMap<>();
                for (String x : WORDS) {
                    List<String> l = byFirst.get(x.charAt(0));
                    if (l == null) byFirst.put(x.charAt(0), l = new ArrayList<>());
                    l.add(x);
                }
                List<List<String>> groups = new ArrayList<>();
                for (List<String> l : byFirst.values()) if (l.size() >= 4) groups.add(l);
                List<String> group = new ArrayList<>(groups.get(r.nextInt(groups.size())));
                Collections.shuffle(group, r);
                List<String> four = new ArrayList<>(group.subList(0, 4));
                String first = Collections.min(four);
                four.remove(first);
                return make(c, "Ποια λέξη είναι πρώτη στην αλφαβητική σειρά;", first, four, "");
            }
            case 5: {
                int a = r.nextInt(ALPHABET.length() - 6);
                int b = a + 4 + r.nextInt(Math.min(6, ALPHABET.length() - a - 4));
                char from = ALPHABET.charAt(a);
                char to = ALPHABET.charAt(b);
                return number(r, c, "Πόσα γράμματα υπάρχουν ανάμεσα στο " + from + " και στο " + to + " στην αλφάβητο;",
                        b - a - 1, spaced(ALPHABET.substring(a + 1, b)), 1, -1, 1, 2, -2);
            }
            default: {
                int k = 2 + r.nextInt(4);
                int a = r.nextInt(ALPHABET.length() - k - 1);
                char from = ALPHABET.charAt(a);
                char answer = ALPHABET.charAt(a + k);
                return letterQuestion(r, c, "Ποιο γράμμα είναι " + k + " θέσεις μετά το " + from + " στην αλφάβητο;", answer,
                        neighbours(ALPHABET, a + k), spaced(ALPHABET.substring(a, a + k + 1)));
            }
        }
    }

    private static int count(String w, char ch) {
        int n = 0;
        for (int i = 0; i < w.length(); i++) if (w.charAt(i) == ch) n++;
        return n;
    }

    private static String spaced(String w) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < w.length(); i++) {
            if (i > 0) b.append(' ');
            b.append(w.charAt(i));
        }
        return b.toString();
    }

    /** The letters next to position i, the likeliest wrong answers. */
    private static List<Character> neighbours(String s, int i) {
        List<Character> l = new ArrayList<>();
        if (i - 1 >= 0) l.add(s.charAt(i - 1));
        if (i + 1 < s.length()) l.add(s.charAt(i + 1));
        if (i + 2 < s.length()) l.add(s.charAt(i + 2));
        return l;
    }

    private static Question letterQuestion(Random r, String category, String prompt, char answer, List<Character> likely, String explanation) {
        Set<String> wrong = new LinkedHashSet<>();
        for (char ch : likely) if (ch != answer && wrong.size() < 2) wrong.add(String.valueOf(ch));
        while (wrong.size() < 3) {
            char ch = ALPHABET.charAt(r.nextInt(ALPHABET.length()));
            if (ch != answer) wrong.add(String.valueOf(ch));
        }
        return make(category, prompt, String.valueOf(answer), new ArrayList<>(wrong), explanation);
    }

    // ---------------------------------------------------------------------------------------
    // 2. Arithmetic

    private static Question maths(Random r) {
        String c = CATEGORIES[1];
        switch (r.nextInt(12)) {
            case 0: {
                int a = between(r, 12, 89), b = between(r, 12, 89);
                return number(r, c, a + " + " + b + " = ?", a + b, "", 0, -10, 10, -1, 1, -2, 2);
            }
            case 1: {
                int a = between(r, 45, 150), b = between(r, 12, a - 8);
                return number(r, c, a + " − " + b + " = ?", a - b, "", 0, -10, 10, -1, 1, -2, 2);
            }
            case 2: {
                int a = between(r, 3, 9), b = between(r, 12, 19);
                return number(r, c, b + " × " + a + " = ?", a * b, "", 1, -a, a, -10, 10, -2, 2);
            }
            case 3: {
                int d = between(r, 3, 12), q = between(r, 4, 15);
                return number(r, c, (d * q) + " ÷ " + d + " = ?", q, "", 1, -1, 1, -2, 2);
            }
            case 4: {
                int[] percents = {10, 20, 25, 30, 40, 50, 75};
                int p = percents[r.nextInt(percents.length)];
                int base;
                do { base = 20 * between(r, 2, 20); } while (p * base % 100 != 0);
                return number(r, c, "Πόσο είναι το " + p + "% του " + fmt(base) + ";", p * base / 100, "", 1, -10, 10, -5, 5, -2, 2);
            }
            case 5: {
                int den = between(r, 2, 5), num = between(r, 1, den - 1), k = between(r, 3, 20);
                String article = num == 1 ? "το" : "τα";
                return number(r, c, "Πόσο είναι " + article + " " + num + "/" + den + " του " + (den * k) + ";", num * k,
                        (den * k) + " ÷ " + den + (num == 1 ? "" : " × " + num), 1, -k, k, -1, 1, -2, 2);
            }
            case 6: {
                int a = between(r, 3, 12), x = between(r, 4, 15);
                return number(r, c, a + " × ? = " + (a * x), x, "", 1, -1, 1, -2, 2);
            }
            case 7: {
                int n = between(r, 100, 999);
                int s = n / 100 + (n / 10) % 10 + n % 10;
                return number(r, c, "Ποιο είναι το άθροισμα των ψηφίων του " + n + ";", s,
                        (n / 100) + " + " + ((n / 10) % 10) + " + " + (n % 10), 0, -1, 1, -2, 2);
            }
            case 8: {
                if (r.nextBoolean()) {
                    int e = between(r, 3, 9);
                    int v = 1 << e;
                    return number(r, c, "Πόσο κάνει 2" + superscript(e) + ";", v, "", 1, -v / 2, v, -2, 2);
                }
                int b = between(r, 11, 20);
                return number(r, c, "Πόσο κάνει " + b + "²;", b * b, b + " × " + b, 1, -b, b, -10, 10, -1, 1);
            }
            case 9: {
                int[] notes = {5, 10, 20, 50};
                int pay = notes[r.nextInt(notes.length)];
                int price = 10 * between(r, pay * 3, pay * 9);
                int change = pay * 100 - price;
                List<String> wrong = distinctMoney(change, new int[]{-100, 100, -10, 10, -50, 50});
                return make(c, "Πληρώνεις με " + pay + "€ κάτι που κοστίζει " + money(price) + ". Πόσα ρέστα παίρνεις;",
                        money(change), pick(r, wrong, 3), "");
            }
            case 10: {
                int m = between(r, 10, 60), d1 = between(r, 3, 9), d2;
                do { d2 = between(r, 1, d1 - 1); } while (d1 == 2 * d2);
                int a = m - d1, b = m + d2, cc = m + d1 - d2;
                return number(r, c, "Ποιος είναι ο μέσος όρος των " + a + ", " + b + " και " + cc + ";", m,
                        "(" + a + " + " + b + " + " + cc + ") ÷ 3", 1, -1, 1, -2, 2, -5, 5);
            }
            default: {
                // Four products close to each other: which is the largest?
                int centre = between(r, 40, 100);
                List<int[]> pairs = new ArrayList<>();
                Set<Integer> values = new LinkedHashSet<>();
                for (int tries = 0; tries < 500 && pairs.size() < 4; tries++) {
                    int a = between(r, 3, 12), b = between(r, 3, 12);
                    int v = a * b;
                    if (Math.abs(v - centre) <= 12 && !values.contains(v)) {
                        values.add(v);
                        pairs.add(new int[]{a, b});
                    }
                }
                if (pairs.size() < 4) return null;
                int best = 0;
                for (int i = 1; i < 4; i++) if (pairs.get(i)[0] * pairs.get(i)[1] > pairs.get(best)[0] * pairs.get(best)[1]) best = i;
                List<String> wrong = new ArrayList<>();
                for (int i = 0; i < 4; i++) if (i != best) wrong.add(pairs.get(i)[0] + " × " + pairs.get(i)[1]);
                int[] p = pairs.get(best);
                return make(c, "Ποιο γινόμενο είναι το μεγαλύτερο;", p[0] + " × " + p[1], wrong,
                        p[0] + " × " + p[1] + " = " + (p[0] * p[1]));
            }
        }
    }

    private static String superscript(int n) {
        final String digits = "⁰¹²³⁴⁵⁶⁷⁸⁹";
        String s = String.valueOf(n);
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) b.append(digits.charAt(s.charAt(i) - '0'));
        return b.toString();
    }

    private static String money(int cents) {
        return (cents / 100) + "," + (cents % 100 < 10 ? "0" : "") + (cents % 100) + "€";
    }

    private static List<String> distinctMoney(int cents, int[] offsets) {
        List<String> l = new ArrayList<>();
        for (int off : offsets) {
            int v = cents + off;
            if (v > 0 && !l.contains(money(v))) l.add(money(v));
        }
        return l;
    }

    // ---------------------------------------------------------------------------------------
    // 3. Logic and patterns

    private static final String[] DIRECTIONS = {"Βόρεια", "Ανατολικά", "Νότια", "Δυτικά"};

    // {question, answer, wrong, wrong, wrong}
    private static final String[][] FAMILY = {
            {"Ο πατέρας της μητέρας σου είναι ο…", "Παππούς", "Θείος", "Προπάππους", "Πεθερός"},
            {"Η μητέρα του πατέρα σου είναι η…", "Γιαγιά", "Θεία", "Προγιαγιά", "Πεθερά"},
            {"Ο αδερφός της μητέρας σου είναι ο…", "Θείος", "Παππούς", "Ξάδερφος", "Ανιψιός"},
            {"Η αδερφή του πατέρα σου είναι η…", "Θεία", "Γιαγιά", "Ξαδέρφη", "Ανιψιά"},
            {"Ο γιος του θείου σου είναι ο…", "Ξάδερφος", "Ανιψιός", "Αδερφός", "Θείος"},
            {"Η κόρη της θείας σου είναι η…", "Ξαδέρφη", "Ανιψιά", "Αδερφή", "Θεία"},
            {"Ο γιος της αδερφής σου είναι ο…", "Ανιψιός", "Ξάδερφος", "Εγγονός", "Γαμπρός"},
            {"Η κόρη του αδερφού σου είναι η…", "Ανιψιά", "Ξαδέρφη", "Εγγονή", "Νύφη"},
            {"Ο άντρας της αδερφής σου είναι ο…", "Γαμπρός", "Πεθερός", "Ξάδερφος", "Ανιψιός"},
            {"Η γυναίκα του αδερφού σου είναι η…", "Νύφη", "Πεθερά", "Ξαδέρφη", "Ανιψιά"},
            {"Ο πατέρας του παππού σου είναι ο…", "Προπάππους", "Παππούς", "Θείος", "Πεθερός"},
            {"Ο γιος του γιου σου είναι ο…", "Εγγονός", "Ανιψιός", "Ξάδερφος", "Γαμπρός"},
            {"Η μητέρα της γυναίκας σου είναι η…", "Πεθερά", "Νύφη", "Θεία", "Γιαγιά"}
    };

    private static Question logic(Random r) {
        String c = CATEGORIES[2];
        switch (r.nextInt(11)) {
            case 0: {
                int s = between(r, 1, 30), d = between(r, 3, 12);
                int[] t = {s, s + d, s + 2 * d, s + 3 * d};
                return number(r, c, "Ποιος αριθμός συνεχίζει τη σειρά;\n" + seq(t) + ", ?", s + 4 * d, "+" + d + " κάθε φορά", 0, -1, 1, -2, 2, d);
            }
            case 1: {
                int ratio = r.nextBoolean() ? 2 : 3, s = between(r, 1, ratio == 2 ? 9 : 4);
                int[] t = {s, s * ratio, s * ratio * ratio, s * ratio * ratio * ratio};
                int ans = t[3] * ratio;
                return number(r, c, "Ποιος αριθμός συνεχίζει τη σειρά;\n" + seq(t) + ", ?", ans, "×" + ratio + " κάθε φορά",
                        1, -t[3] / 2, t[3] / 2, -2, 2, t[3]);
            }
            case 2: {
                int a = between(r, 1, 9), b = between(r, 1, 9), sa = between(r, 1, 3), sb = between(r, 1, 4);
                if (a == b && sa == sb) b += 2;
                int[] t = {a, b, a + sa, b + sb, a + 2 * sa};
                return number(r, c, "Ποιος αριθμός συνεχίζει τη σειρά;\n" + seq(t) + ", ?", b + 2 * sb,
                        "Δύο σειρές εναλλάξ: " + a + ", " + (a + sa) + ", " + (a + 2 * sa) + " και " + b + ", " + (b + sb) + ", " + (b + 2 * sb),
                        0, -1, 1, 2, -2, sa);
            }
            case 3: {
                int s = between(r, 1, 10), d = between(r, 1, 3);
                int[] t = new int[5];
                t[0] = s;
                for (int i = 1; i < 5; i++) t[i] = t[i - 1] + d + i - 1;
                int ans = t[4] + d + 4;
                return number(r, c, "Ποιος αριθμός συνεχίζει τη σειρά;\n" + seq(t) + ", ?", ans,
                        "Η διαφορά μεγαλώνει κατά 1: +" + d + ", +" + (d + 1) + ", +" + (d + 2) + "…", 0, -1, 1, -2, 2, 3);
            }
            case 4: {
                int s = between(r, 2, 20), d = between(r, 3, 10);
                int[] t = {s, s + d, s + 2 * d, s + 3 * d, s + 4 * d};
                int w = between(r, 1, 3);
                int correct = t[w];
                int[] shifts = {-2, -1, 1, 2};
                t[w] = correct + shifts[r.nextInt(shifts.length)];
                List<String> wrong = new ArrayList<>();
                for (int i = 1; i <= 4; i++) if (i != w) wrong.add(String.valueOf(t[i]));
                return make(c, "Ποιος αριθμός είναι λάθος στη σειρά;\n" + seq(t), String.valueOf(t[w]), wrong,
                        "+" + d + " κάθε φορά · έπρεπε να είναι " + correct);
            }
            case 5: {
                int k = r.nextBoolean() ? 2 : 3, a = r.nextInt(ALPHABET.length() - 4 * k);
                StringBuilder shown = new StringBuilder();
                for (int i = 0; i < 4; i++) shown.append(ALPHABET.charAt(a + i * k)).append(", ");
                int ans = a + 4 * k;
                List<Character> likely = new ArrayList<>();
                likely.add(ALPHABET.charAt(ans - 1));
                if (ans + 1 < ALPHABET.length()) likely.add(ALPHABET.charAt(ans + 1));
                return letterQuestion(r, c, "Ποιο γράμμα συνεχίζει τη σειρά;\n" + shown + "?", ALPHABET.charAt(ans), likely,
                        k == 2 ? "Παραλείπεται ένα γράμμα κάθε φορά" : "Παραλείπονται δύο γράμματα κάθε φορά");
            }
            case 6: {
                int dir = r.nextInt(4), turns = between(r, 2, 3);
                StringBuilder steps = new StringBuilder();
                int now = dir;
                for (int i = 0; i < turns; i++) {
                    boolean right = r.nextBoolean();
                    now = (now + (right ? 1 : 3)) % 4;
                    steps.append(i == 0 ? "" : (i == turns - 1 ? " και μετά " : ", μετά ")).append(right ? "δεξιά" : "αριστερά");
                }
                List<String> wrong = new ArrayList<>();
                for (int i = 0; i < 4; i++) if (i != now) wrong.add(DIRECTIONS[i]);
                return make(c, "Κοιτάς " + DIRECTIONS[dir].toLowerCase() + ". Στρίβεις " + steps + ". Πού κοιτάς τώρα;",
                        DIRECTIONS[now], wrong, "");
            }
            case 7: {
                int n = between(r, 3, 8);
                return number(r, c, "Πόσες χειραψίες γίνονται αν " + n + " άτομα χαιρετηθούν όλοι μεταξύ τους από μία φορά;",
                        n * (n - 1) / 2, n + " × " + (n - 1) + " ÷ 2", 1, n * (n - 1) / 2, -1, 1, n - n * (n - 1) / 2);
            }
            case 8: {
                int k = between(r, 2, 7);
                List<String> wrong = new ArrayList<>();
                wrong.add((k - 1) + "η");
                wrong.add((k + 1) + "η");
                wrong.add(k == 2 ? (k + 2) + "η" : (k - 2) + "η");
                return make(c, "Σε έναν αγώνα δρόμου προσπερνάς αυτόν που είναι " + k + "ος. Σε ποια θέση είσαι τώρα;",
                        k + "η", wrong, "Παίρνεις τη θέση του");
            }
            case 9: {
                String[] f = FAMILY[r.nextInt(FAMILY.length)];
                return make(c, f[0], f[1], list(f[2], f[3], f[4]), "");
            }
            default: {
                StringBuilder letters = new StringBuilder();
                int sum = 0;
                for (int i = 0; i < 3; i++) {
                    int v = 1 + r.nextInt(8);
                    sum += v;
                    letters.append(i == 0 ? "" : " + ").append(ALPHABET.charAt(v - 1));
                }
                return number(r, c, "Αν Α = 1, Β = 2, Γ = 3 και ούτω καθεξής, πόσο κάνει " + letters + ";", sum, "", 1, -1, 1, -2, 2);
            }
        }
    }

    private static String seq(int[] t) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < t.length; i++) b.append(i == 0 ? "" : ", ").append(t[i]);
        return b.toString();
    }

    // ---------------------------------------------------------------------------------------
    // 4. Time, calendar and measures

    private static final String[] DAYS = {"Δευτέρα", "Τρίτη", "Τετάρτη", "Πέμπτη", "Παρασκευή", "Σάββατο", "Κυριακή"};
    private static final String[] MONTHS = {"Ιανουάριος", "Φεβρουάριος", "Μάρτιος", "Απρίλιος", "Μάιος", "Ιούνιος",
            "Ιούλιος", "Αύγουστος", "Σεπτέμβριος", "Οκτώβριος", "Νοέμβριος", "Δεκέμβριος"};
    private static final int[] MONTH_DAYS = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};

    private static Question time(Random r) {
        String c = CATEGORIES[3];
        switch (r.nextInt(10)) {
            case 0: {
                int today = r.nextInt(7), n = between(r, 2, 20);
                boolean after = r.nextInt(3) > 0;
                int ans = after ? (today + n) % 7 : ((today - n) % 7 + 7) % 7;
                List<String> wrong = list(DAYS[(ans + 1) % 7], DAYS[(ans + 6) % 7], DAYS[(ans + 2) % 7]);
                String prompt = after
                        ? "Αν σήμερα είναι " + DAYS[today] + ", τι μέρα θα είναι σε " + n + " ημέρες;"
                        : "Αν σήμερα είναι " + DAYS[today] + ", τι μέρα ήταν πριν από " + n + " ημέρες;";
                return make(c, prompt, DAYS[ans], wrong, n % 7 == 0 ? n + " ημέρες = " + (n / 7) + (n == 7 ? " εβδομάδα" : " εβδομάδες") : "");
            }
            case 1: {
                int m = r.nextInt(12), n = between(r, 2, 11);
                boolean after = r.nextInt(3) > 0;
                int ans = after ? (m + n) % 12 : ((m - n) % 12 + 12) % 12;
                List<String> wrong = list(MONTHS[(ans + 1) % 12], MONTHS[(ans + 11) % 12], MONTHS[(ans + 2) % 12]);
                String prompt = "Ποιος μήνας είναι " + n + " μήνες " + (after ? "μετά τον " : "πριν από τον ") + accusative(MONTHS[m]) + ";";
                return make(c, prompt, MONTHS[ans], wrong, "");
            }
            case 2: {
                int start = between(r, 6, 20) * 60 + 5 * r.nextInt(12);
                int add = 5 * between(r, 3, 19);
                int end = (start + add) % (24 * 60);
                List<String> wrong = new ArrayList<>();
                for (int off : new int[]{-10, 10, 60, -60, 5}) {
                    String s = clock((end + off + 24 * 60) % (24 * 60));
                    if (!wrong.contains(s) && !s.equals(clock(end))) wrong.add(s);
                }
                return make(c, "Τι ώρα θα είναι " + add + " λεπτά μετά τις " + clock(start) + ";", clock(end), pick(r, wrong, 3), "");
            }
            case 3: {
                int[] quarters = {3, 5, 6, 7, 9, 10, 14, 18};
                int q = quarters[r.nextInt(quarters.length)];
                return number(r, c, "Πόσα λεπτά είναι οι " + decimal(q / 4.0) + " ώρες;", q * 15, decimal(q / 4.0) + " × 60",
                        1, -30, 30, -15, 15, -10, 10);
            }
            case 4: {
                int m = between(r, 2, 12);
                return number(r, c, "Πόσα δευτερόλεπτα είναι τα " + m + " λεπτά;", m * 60, m + " × 60", 1, -60, 60, -30, 30, -20, 20);
            }
            case 5: {
                int t = between(r, 3, 99);
                if (t % 10 == 0) t++;
                int grams = t * 100;
                return make(c, "Πόσα γραμμάρια είναι τα " + decimal(t / 10.0) + " κιλά;", fmt(grams),
                        list(fmt(grams / 10), fmt(grams * 10), fmt(grams + (r.nextBoolean() ? 100 : -100))), "1 κιλό = 1.000 γραμμάρια");
            }
            case 6: {
                int t = between(r, 3, 99);
                if (t % 10 == 0) t++;
                if (r.nextBoolean()) {
                    int metres = t * 100;
                    return make(c, "Πόσα μέτρα είναι τα " + decimal(t / 10.0) + " χιλιόμετρα;", fmt(metres),
                            list(fmt(metres / 10), fmt(metres * 10), fmt(metres + (r.nextBoolean() ? 100 : -100))), "1 χιλιόμετρο = 1.000 μέτρα");
                }
                int cm = t * 10;
                return make(c, "Πόσα εκατοστά είναι τα " + decimal(t / 10.0) + " μέτρα;", fmt(cm),
                        list(fmt(cm * 10), fmt(t), fmt(cm + (r.nextBoolean() ? 10 : -10))), "1 μέτρο = 100 εκατοστά");
            }
            case 7: {
                int[] speeds = {40, 60, 80, 90, 100, 120};
                int[] minutes = {15, 30, 45, 90, 120};
                int v, min;
                do {
                    v = speeds[r.nextInt(speeds.length)];
                    min = minutes[r.nextInt(minutes.length)];
                } while (v * min % 60 != 0);
                String duration = min == 90 ? "μιάμιση ώρα" : (min == 120 ? "2 ώρες" : min + " λεπτά");
                return number(r, c, "Με " + v + " χλμ./ώρα, πόσα χιλιόμετρα διανύεις σε " + duration + ";", v * min / 60, "",
                        1, -10, 10, -5, 5, -v / 4, v / 4);
            }
            case 8: {
                // February is left out: 28 or 29 days depends on the year.
                int a, b;
                do { a = r.nextInt(12); } while (a == 1);
                do { b = r.nextInt(12); } while (b == a || b == 1);
                if (a > b) { int x = a; a = b; b = x; }
                return number(r, c, "Πόσες ημέρες έχουν μαζί ο " + MONTHS[a] + " και ο " + MONTHS[b] + ";", MONTH_DAYS[a] + MONTH_DAYS[b],
                        MONTH_DAYS[a] + " + " + MONTH_DAYS[b], 1, -1, 1, -2, 2);
            }
            default: {
                if (r.nextBoolean()) {
                    int d = between(r, 2, 7);
                    return number(r, c, "Πόσες ώρες έχουν οι " + d + " ημέρες;", 24 * d, d + " × 24", 1, -12, 12, -24, 24, -2, 2);
                }
                int w = between(r, 3, 12);
                return number(r, c, "Πόσες ημέρες είναι οι " + w + " εβδομάδες;", 7 * w, w + " × 7", 1, -7, 7, -1, 1, -2, 2);
            }
        }
    }

    /** "Οκτώβριος" → "Οκτώβριο", for "μετά τον Οκτώβριο". */
    private static String accusative(String month) {
        return month.endsWith("ς") ? month.substring(0, month.length() - 1) : month;
    }

    private static String clock(int minutes) {
        int h = minutes / 60, m = minutes % 60;
        return h + ":" + (m < 10 ? "0" : "") + m;
    }

    // ---------------------------------------------------------------------------------------
    // Shared helpers

    static int between(Random r, int min, int max) {
        if (max < min) throw new IllegalArgumentException("empty range");
        return min + r.nextInt(max - min + 1);
    }

    /** 2500 → "2.500", the Greek way of writing thousands. */
    static String fmt(long n) {
        String s = String.valueOf(Math.abs(n));
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            if (i > 0 && (s.length() - i) % 3 == 0) b.append('.');
            b.append(s.charAt(i));
        }
        return (n < 0 ? "-" : "") + b;
    }

    /** 2.5 → "2,5", 0.75 → "0,75", 3.0 → "3". */
    static String decimal(double v) {
        String s = String.valueOf(v);
        if (s.endsWith(".0")) s = s.substring(0, s.length() - 2);
        return s.replace('.', ',');
    }

    private static List<String> list(String... values) {
        List<String> l = new ArrayList<>();
        Collections.addAll(l, values);
        return l;
    }

    private static List<String> pick(Random r, List<String> from, int n) {
        List<String> copy = new ArrayList<>(from);
        Collections.shuffle(copy, r);
        return new ArrayList<>(copy.subList(0, Math.min(n, copy.size())));
    }

    /**
     * A question whose answer is a whole number. Wrong options come from the offsets (the usual
     * mistakes), then from the nearest numbers if too few are left. Numbers below min are skipped.
     */
    private static Question number(Random r, String category, String prompt, int answer, String explanation, int min, int... offsets) {
        List<Integer> candidates = new ArrayList<>();
        for (int off : offsets) {
            int v = answer + off;
            if (off != 0 && v >= min && v != answer && !candidates.contains(v)) candidates.add(v);
        }
        Collections.shuffle(candidates, r);
        List<String> wrong = new ArrayList<>();
        for (int i = 0; i < candidates.size() && wrong.size() < 3; i++) wrong.add(fmt(candidates.get(i)));
        for (int step = 1; wrong.size() < 3 && step < 50; step++) {
            for (int v : new int[]{answer + step, answer - step}) {
                if (wrong.size() < 3 && v >= min && !wrong.contains(fmt(v))) wrong.add(fmt(v));
            }
        }
        return make(category, prompt, fmt(answer), wrong, explanation);
    }

    /** Shuffles the right answer in among three wrong ones. */
    private static Question make(String category, String prompt, String correct, List<String> wrong, String explanation) {
        Set<String> distinct = new LinkedHashSet<>(wrong);
        distinct.remove(correct);
        if (distinct.size() < 3) throw new IllegalStateException("not enough wrong options");
        List<String> options = new ArrayList<>(distinct).subList(0, 3);
        List<String> all = new ArrayList<>(options);
        all.add(correct);
        Collections.shuffle(all);
        return new Question(category, prompt, all.toArray(new String[0]), all.indexOf(correct), explanation);
    }
}
