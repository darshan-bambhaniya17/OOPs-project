import java.util.Scanner;
import java.util.ArrayList;

public class prof extends user {
    public ArrayList<course> assignedCourses = new ArrayList<>();

    public prof(String email, String psw, String name) {
        super(email, psw, name);
    }

    void menu(Scanner sc) {
        int choice;
        do {
            System.out.println("\n" + Colors.CYAN_BOLD + "===== Professor Menu =====" + Colors.RESET);
            System.out.println("1. View Assigned Courses");
            System.out.println("2. Update Course Details");
            System.out.println("3. View Enrolled Students");
            System.out.println("4. Upload Grades");
            System.out.println("5. View Course Feedback");
            System.out.println("6. Logout");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch(choice) {
                case 1: viewAssignedCourses(); break;
                case 2: updateCourseDetails(sc); break;
                case 3: viewEnrolledStudents(sc); break;
                case 4: uploadGrades(sc); break;
                case 5: viewFeedback(sc); break;
                case 6: System.out.println("Logging out..."); break;
                default: System.out.println(Colors.RED + "Invalid choice! Try again." + Colors.RESET);
            }
        } while(choice != 6);
    }

    public void viewAssignedCourses() {
        System.out.println("\n" + Colors.CYAN_BOLD + "===== Assigned Courses =====" + Colors.RESET);
        if (assignedCourses.isEmpty()) {
            System.out.println(Colors.YELLOW + "No courses assigned yet." + Colors.RESET);
            return;
        }
        for (course c : assignedCourses) {
            System.out.println(c.code + " - " + c.name);
            System.out.println("Semester: " + c.sem + " | Credits: " + c.credit);
            System.out.println("Timing: " + c.classTiming);
            System.out.println("Limit: " + c.enrollmentLimit + " | Enrolled: " + c.enrolledStudents.size());
            System.out.println("Syllabus: " + c.syllabus);
            System.out.println("--------------");
        }
    }

    public void updateCourseDetails(Scanner sc) {
        System.out.print("Enter Course Code to update: ");
        String code = sc.nextLine().trim();
        
        course target = null;
        for (course c : assignedCourses) {
            if (c.code.equalsIgnoreCase(code)) {
                target = c;
                break;
            }
        }

        if (target == null) {
            System.out.println(Colors.RED + "You are not assigned to this course." + Colors.RESET);
            return;
        }

        System.out.print("Enter new syllabus: ");
        target.syllabus = sc.nextLine();
        System.out.print("Enter new class timings: ");
        target.classTiming = sc.nextLine();
        System.out.print("Enter new enrollment limit: ");
        target.enrollmentLimit = sc.nextInt();
        sc.nextLine();

        System.out.println(Colors.GREEN + "Course details updated successfully." + Colors.RESET);
        DatabaseHelper.updateCourse(target);
    }

    public void updateCourseDetailsGUI(String code, String syllabus, String timings, int limit) throws Exception {
        course target = null;
        for (course c : assignedCourses) if (c.code.equalsIgnoreCase(code)) { target = c; break; }
        if (target == null) throw new Exception("Course not assigned to you.");
        target.syllabus = syllabus;
        target.classTiming = timings;
        target.enrollmentLimit = limit;
        DatabaseHelper.updateCourse(target);
    }

    public void viewEnrolledStudents(Scanner sc) {
        System.out.print("Enter Course Code to view students: ");
        String code = sc.nextLine().trim();
        
        course target = null;
        for (course c : assignedCourses) {
            if (c.code.equalsIgnoreCase(code)) {
                target = c;
                break;
            }
        }

        if (target == null) {
            System.out.println(Colors.RED + "You are not assigned to this course." + Colors.RESET);
            return;
        }

        System.out.println("\n" + Colors.CYAN_BOLD + "--- Enrolled Students for " + target.name + " ---" + Colors.RESET);
        if (target.enrolledStudents.isEmpty()) {
            System.out.println(Colors.YELLOW + "No students enrolled." + Colors.RESET);
            return;
        }

        for (student s : target.enrolledStudents) {
            System.out.println("Name: " + s.getName() + " | Email: " + s.getEmail() + " | Sem: " + s.sem);
        }
    }

    public void uploadGrades(Scanner sc) {
        System.out.print("Enter Course Code to upload grades: ");
        String code = sc.nextLine().trim();
        
        course target = null;
        for (course c : assignedCourses) {
            if (c.code.equalsIgnoreCase(code)) {
                target = c;
                break;
            }
        }

        if (target == null) {
            System.out.println(Colors.RED + "You are not assigned to this course." + Colors.RESET);
            return;
        }

        if (target.enrolledStudents.isEmpty()) {
            System.out.println(Colors.YELLOW + "No students enrolled to grade." + Colors.RESET);
            return;
        }

        System.out.println("Enter grades for following students (A+, A, B, C, D, E, F):");
        for (student s : target.enrolledStudents) {
            if (!s.grades.containsKey(target)) {
                System.out.print(s.getName() + " (" + s.getEmail() + "): ");
                String grade = sc.nextLine().toUpperCase();
                s.grades.put(target, grade);
                DatabaseHelper.updateGrade(s.getEmail(), target.code, grade);
            }
        }
        System.out.println(Colors.GREEN + "Grades uploaded successfully." + Colors.RESET);
    }

    public void uploadGradeGUI(String courseCode, String studentEmail, String grade) throws Exception {
        course target = null;
        for (course c : assignedCourses) if (c.code.equalsIgnoreCase(courseCode)) { target = c; break; }
        if (target == null) throw new Exception("Course not assigned to you.");
        
        student targetS = null;
        for (student s : target.enrolledStudents) if (s.getEmail().equalsIgnoreCase(studentEmail)) { targetS = s; break; }
        if (targetS == null) throw new Exception("Student not enrolled in this course.");
        
        targetS.grades.put(target, grade);
        DatabaseHelper.updateGrade(studentEmail, courseCode, grade);
    }

    public void viewFeedback(Scanner sc) {
        System.out.print("Enter Course Code to view feedback: ");
        String code = sc.nextLine().trim();
        course target = null;
        for (course c : assignedCourses) {
            if (c.code.equalsIgnoreCase(code)) {
                target = c; break;
            }
        }
        if (target == null) {
            System.out.println(Colors.RED + "Course not found in your assignments." + Colors.RESET);
            return;
        }

        System.out.println("\n" + Colors.CYAN_BOLD + "--- Feedback for " + target.name + " ---" + Colors.RESET);
        if (target.feedbacks.isEmpty()) {
            System.out.println(Colors.YELLOW + "No feedback available." + Colors.RESET);
            return;
        }
        for (Feedback<?> fb : target.feedbacks) {
            System.out.println(fb);
            System.out.println("---");
        }
    }
}
