// SIS.java
// Final Project Template – Student Information System (SIS)
// One file only. No GUI, no README, no JUnit.

import java.util.*;

public class SIS {

  // ======== Domain ========
  static class Student {
    String id;
    String name;
    String major;
    ArrayList<Double> grades = new ArrayList<>();

    Student(String id, String name, String major) {
      this.id = id; this.name = name; this.major = major;
    }

    // TODO: add a grade (0..100), done
    void addGrade(double g) { 
        if (g >= 0 && g <= 100) {
            grades.add(g);
        }
    }

    // TODO: return average or Double.NaN if no grades, done
    double average() { 
        if (grades.isEmpty()) {
            return Double.NaN; 
        }
        
        double total = 0;
        
        for (double g : grades) {
            total += g;
        }
        
        return total / grades.size();
    }

    @Override public String toString() { 
        return "ID: " + id + ", Name: " + name + ", Major: " + major; 
    }
  }

  // ======== BST keyed by Student.id (recursive ops expected) ========
  static class StudentBST {
    static class Node { Student s; Node left, right; Node(Student s){ this.s = s; } }
    private Node root;

    // TODO: public boolean insert(Student s), done
    public boolean insert(Student s) {
        if (find(s.id) != null) {
            return false;
        }
        
        root = insert(root, s);
        return true;
    }
    
    private Node insert(Node node, Student s) {
        if (node == null){
            return new Node(s);
        }
        
        if (s.id.compareTo(node.s.id) < 0) {
            node.left = insert(node.left, s);
        }
        
        else if (s.id.compareTo(node.s.id) > 0){
            node.right = insert(node.right, s);
        }
        
        return node;
    }

    // TODO: public Student find(String id), done
    public Student find(String id) {
        return find(root,id); 
    }
    
    private Student find(Node node, String id) {
        if (node == null) {
            return null;
        }
        
        if (id.compareTo(node.s.id) < 0) {
            return find(node.left, id);
        }
        
        else if (id.compareTo(node.s.id) > 0) {
            return find(node.right, id);
        }
        
        else {
            return node.s;
        }
    }

    // TODO: public boolean delete(String id), done
    public boolean delete(String id) {
        if (find(id) == null) {
            return false;
        }
        
        root = delete(root, id);
        return true;
    }
    
    private Node delete(Node node, String id) {
        if (node == null) {
            return null;
        }
        
        if (id.compareTo(node.s.id) < 0) {
            node.left = delete(node.left, id);
        }
        
        else if (id.compareTo(node.s.id) > 0) {
            node.right = delete(node.right, id);
        }
        
        else{
            if (node.left == null) {
                return node.right;
            }
            
            else if (node.right == null) {
                return node.left;
            }
            
            Node current = node.right;
            
            while (current.left != null) {
                current = current.left;
            }
            
            node.s = current.s;
            node.right = delete(node.right, current.s.id);
        }
        
        return node;
    }

    // TODO: public void inOrder(Consumer<Student> f), done
    public void inOrder(java.util.function.Consumer<Student> f) {
        inOrder(root, f);
    }
    
    private void inOrder(Node node, java.util.function.Consumer<Student> f) {
        if (node != null) {
            inOrder(node.left, f);
            f.accept(node.s);
            inOrder(node.right, f);
        }
    } 
  }

  // ======== Manager / Facade ========
  static class StudentManager {
    private final StudentBST bst = new StudentBST();

    // TODO: return true if added; false if invalid/duplicate, done
    boolean addStudent(String id, String name, String major) {
        if (id.trim().isEmpty() || name.trim().isEmpty() || major.trim().isEmpty()) {
            return false;
        } 
        
        Student s = new Student(id, name, major);
        return bst.insert(s);
    }

    // TODO: edit if exists; return true/false, done
    boolean editStudent(String id, String newName, String newMajor) {
        Student s = bst.find(id);
        
        if (s == null || newName.trim().isEmpty() || newMajor.trim().isEmpty()) {
            return false;
        }
        
        s.name = newName;
        s.major = newMajor;
        return true;
    }

    boolean deleteStudent(String id) {
       return bst.delete(id);
    }

    Student getStudent(String id) {
        return bst.find(id); 
    }

    boolean addGrade(String id, double grade) {
        Student s = bst.find(id);
        
        if (s == null || !(grade >= 0 && grade <= 100)) {
            return false;
        }
        
        s.addGrade(grade);
        return true;
    }

    ArrayList<Double> getGrades(String id) {
      Student s = bst.find(id);
      
      if (s == null) {
          return null;
      }
      
      return new ArrayList<>(s.grades);
    }

    double getStudentAverage(String id) {
        Student s = bst.find(id);
        
        if (s == null) {
            return Double.NaN;
        }
        
        return s.average();
    }

    double getClassAverage() {
        double[] total = {0};
        int[] count = {0};
        
        bst.inOrder(s -> {
            if(!s.grades.isEmpty()) {
                total[0] += s.average();
                count[0] ++;
            }
        });
        
        if (count[0] == 0) {
            return Double.NaN;
        }
        
        return total[0] / count[0];
    }

    Student getHighestAverageStudent() {
        Student[] highest = {null};
        
        bst.inOrder(s -> {
            if (!s.grades.isEmpty()) {
                if (highest[0] == null || s.average() > highest[0].average()) {
                    highest[0] = s;
                }
            }
        });
        
        return highest[0];
    }

    void listAllStudents() {
    bst.inOrder(s -> {
        System.out.println(s);
    });
    }
  }

  // ======== Console Menu ========
  public static void main(String[] args) {
    Scanner sc = new Scanner(System.in);
    StudentManager sm = new StudentManager();

    while (true) {
      printMenu();
      int choice = readInt(sc, "Choose: ");
      switch (choice) {
        case 1 -> addStudentUI(sc, sm);
        case 2 -> editStudentUI(sc, sm);
        case 3 -> deleteStudentUI(sc, sm);
        case 4 -> viewStudentUI(sc, sm);
        case 5 -> addGradeUI(sc, sm);
        case 6 -> viewGradesUI(sc, sm);
        case 7 -> studentAverageUI(sc, sm);
        case 8 -> highestAverageUI(sm);
        case 9 -> classAverageUI(sm);
        case 10 -> { System.out.println("Exiting..."); return; }
        default -> System.out.println("Invalid choice.");
      }
    }
  }

  private static void printMenu() {
    System.out.println("\n--- Student Information System ---");
    System.out.println("1) Add Student");
    System.out.println("2) Edit Student");
    System.out.println("3) Delete Student");
    System.out.println("4) View Student");
    System.out.println("5) Add Grade");
    System.out.println("6) View Grades");
    System.out.println("7) Student Average");
    System.out.println("8) Highest Average Student");
    System.out.println("9) Class Average");
    System.out.println("10) Exit");
  }

  // ======== Minimal UI helpers (keep simple; students implement logic above) ========
  private static int readInt(Scanner sc, String prompt) {
    System.out.print(prompt);
    while (!sc.hasNextInt()) { sc.next(); System.out.print("Enter a number: "); }
    return sc.nextInt();
  }
  private static String readLine(Scanner sc, String prompt) {
    System.out.print(prompt);
    String s = sc.nextLine();
    if (s.isEmpty()) s = sc.nextLine(); // handle pending newline after nextInt()
    return s.trim();
  }
  private static double readDouble(Scanner sc, String prompt) {
    System.out.print(prompt);
    while (!sc.hasNextDouble()) { sc.next(); System.out.print("Enter a number: "); }
    return sc.nextDouble();
  }

  private static void addStudentUI(Scanner sc, StudentManager sm) {
    String id = readLine(sc, "Enter student ID: ");
    String name = readLine(sc, "Enter student name: ");
    String major = readLine(sc, "Enter student major: ");
    
    if (sm.addStudent(id, name, major)) {
        System.out.println("Student added.");
    }
    
    else {
        System.out.println("Invalid information or duplicate ID.");
    }
  }
  private static void editStudentUI(Scanner sc, StudentManager sm) {
    String id = readLine(sc, "Enter student ID: ");
    
    if (sm.getStudent(id) == null) {
        System.out.println("Student not found.");
        return;
    }
    
    String newName = readLine(sc, "Enter new name: ");
    String newMajor = readLine(sc, "Enter new major: ");
    
    if (sm.editStudent(id, newName, newMajor)) {
        System.out.println("Student updated.");
    }
    
    else {
        System.out.println("Invalid name or major.");
    }
  }
  private static void deleteStudentUI(Scanner sc, StudentManager sm) {
    String id = readLine(sc, "Enter student ID: ");
    
    if (sm.deleteStudent(id)) {
        System.out.println("Student deleted.");
    }
    
    else{
        System.out.println("Student not found.");
    }
  }
  private static void viewStudentUI(Scanner sc, StudentManager sm) {
    String id = readLine(sc, "Enter student ID: ");
    Student s = sm.getStudent(id);
    
    if (s == null) {
        System.out.println("Student not found.");
    }
    
    else{
        System.out.println(s);
    }
  }
  private static void addGradeUI(Scanner sc, StudentManager sm) {
    String id = readLine(sc, "Enter student ID: ");
    
    if (sm.getStudent(id) == null) {
        System.out.println("Student not found.");
        return;
    }
    
    double grade = readDouble(sc, "Enter grade: ");
    
    if (sm.addGrade(id, grade)) {
        System.out.println("Grade added.");
    }
    
    else{
        System.out.println("Invalid grade.");
    }
  }
  private static void viewGradesUI(Scanner sc, StudentManager sm) {
    String id = readLine(sc, "Enter student ID: ");
    ArrayList<Double> grades = sm.getGrades(id);
    
    if (grades == null) {
        System.out.println("Student not found.");
    }
    
    else if (grades.isEmpty()) {
        System.out.println("Student has no grades.");
    }
    
    else{
        System.out.println("Grades: " + grades);
    }
  }
  private static void studentAverageUI(Scanner sc, StudentManager sm) {
    String id = readLine(sc, "Enter student ID: ");
    
    if (sm.getStudent(id) == null) {
        System.out.println("Student not found.");
        return;
    }
    
    double average = sm.getStudentAverage(id);
    
    if (Double.isNaN(average)){
        System.out.println("Student has no grades.");
    }
    
    else{
        System.out.println("Student average: " + average);
    }
  }
  private static void highestAverageUI(StudentManager sm) {
    Student s = sm.getHighestAverageStudent();
    
    if (s == null) {
        System.out.println("No students with grades.");
    }
    
    else{
        System.out.println(s);
        System.out.println("Highest average: " + s.average());
    }
  }
  private static void classAverageUI(StudentManager sm) {
    double average = sm.getClassAverage();
    
    if (Double.isNaN(average)) {
        System.out.println("No grades.");
    }
    
    else {
        System.out.println("Class average: " + average);
    }
  }
}
