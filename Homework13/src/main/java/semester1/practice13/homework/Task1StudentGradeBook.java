package semester1.practice13.homework;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

class StudentGradeBook {
    private String studentName;
    private HashMap<String, Integer> grades = new HashMap<>();

    public StudentGradeBook(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentName() {
        return studentName;
    }

    public boolean setGrade(String subject, int score) {
        if (subject == null || subject.trim().isEmpty() || score < 0 || score > 100) {
            return false;
        }
        grades.put(subject, score);
        return true;
    }

    public int getGrade(String subject) {
        return grades.getOrDefault(subject, 0);
    }

    public double getAverageGrade() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        int sum = 0;
        for (int score : grades.values()) {
            sum += score;
        }
        return (double) sum / grades.size();
    }

    public String getBestSubject() {
        if (grades.isEmpty()) {
            return "Немає";
        }
        String bestSubject = "Немає";
        int bestScore = -1;
        for (Map.Entry<String, Integer> entry : grades.entrySet()) {
            if (entry.getValue() > bestScore) {
                bestSubject = entry.getKey();
                bestScore = entry.getValue();
            }
        }
        return bestSubject;
    }

    public int removeFailingSubjects(int minPassScore) {
        int removed = 0;
        Iterator<Map.Entry<String, Integer>> iterator = grades.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Integer> entry = iterator.next();
            if (entry.getValue() < minPassScore) {
                iterator.remove();
                removed++;
            }
        }
        return removed;
    }

    public HashMap<String, Integer> getGradesCopy() {
        return new HashMap<>(grades);
    }
}

public class Task1StudentGradeBook {
    public static void main(String[] args) {
        StudentGradeBook book = new StudentGradeBook("Олександр Коваленко");
        book.setGrade("Java", 95);
        book.setGrade("Алгоритми", 82);
        book.setGrade("Вища математика", 54);
        book.setGrade("Бази даних", 89);
        book.setGrade("Фізика", 48);

        System.out.println("================ 🎓 ЕЛЕКТРОННИЙ ЖУРНАЛ СТУДЕНТА ================");
        System.out.println("Студент: " + book.getStudentName());
        if (!book.setGrade("Java", 120)) {
            System.out.println("  ⚠️ Відхилено некоректну оцінку: Java -> 120");
        }

        System.out.println();
        System.out.println("--- Стан до відсіву (" + book.getGradesCopy().size() + " предметів) ---");
        System.out.printf(Locale.US, "  • Середній бал:      %.2f%n", book.getAverageGrade());
        String bestSubject = book.getBestSubject();
        System.out.println("  • Найкращий предмет: " + bestSubject + " (" + book.getGrade(bestSubject) + ")");
        System.out.println("  • Оцінка з Англійська (getOrDefault): " + book.getGrade("Англійська"));

        System.out.println();
        System.out.println("--- Очищення нескладених предметів (< 60) через Iterator ---");
        HashMap<String, Integer> before = book.getGradesCopy();
        int removed = book.removeFailingSubjects(60);
        HashMap<String, Integer> after = book.getGradesCopy();
        ArrayList<String> removedSubjects = new ArrayList<>();
        for (String subject : before.keySet()) {
            if (!after.containsKey(subject)) {
                removedSubjects.add(subject);
            }
        }
        Collections.sort(removedSubjects);
        System.out.println("  🗑️ Видалено предметів: " + removed + " (" + String.join(", ", removedSubjects) + ")");
        System.out.println("  • Залишилось предметів: " + after.size());
        System.out.printf(Locale.US, "  • Новий середній бал:   %.2f%n", book.getAverageGrade());

        HashMap<String, Integer> copy = book.getGradesCopy();
        copy.clear();
        System.out.println();
        System.out.println("--- Перевірка захисної копії ---");
        System.out.println("  Розмір copy після clear(): " + copy.size() + " | Розмір у журналі: " + book.getGradesCopy().size() + " ✅");
        System.out.println("================================================================");
    }
}
