import java.util.Scanner;
import java.util.ArrayList;

public class TA extends student {
    ArrayList<course> assistingCourses = new ArrayList<>();

    public TA(String email, String psw, String name, int sem) {
        super(email, psw, name, sem);
    }

    @Override
    void menu(Scanner sc) {
        int choice;
        do {
            checkSemesterCompletion();
            System.out.println("\n\033[1;36m===== TA Menu (Semester " + sem + ") =====\033[0m");
            System.out.println("\033[1;36m--- Student Functions ---\033[0m");
            System.out.println("1. View Available Courses");
            System.out.println("2. Register for Course");
            System.out.println("3. Drop Course");
            System.out.println("4. View Schedule");
            System.out.println("5. Track Academic Progress");
            System.out.println("6. Submit Complaint");
            System.out.println("7. View My Complaints");
            System.out.println("8. Give Course Feedback");
            System.out.println("\033[1;36m--- TA Functions ---\033[0m");
            System.out.println("9. View Assisting Courses");
            System.out.println("10. View Enrolled Students");
            System.out.println("11. Upload Grades");
            System.out.println("12. Logout");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch(choice) {
                case 1: viewAvailableCourses(); break;
                case 2:
                    try {
                        registerCourse(sc);
                    } catch (CourseFullException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 3:
                    try {
                        dropCourse(sc);
                    } catch (DropDeadlinePassedException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 4: viewSchedule(); break;
                case 5: trackProgress(); break;
                case 6: submitComplaint(sc); break;
                case 7: viewMyComplaints(); break;
                case 8: giveFeedback(sc); break;
                case 9: viewAssistingCourses(); break;
                case 10: viewEnrolledStudents(sc); break;
                case 11: uploadGrades(sc); break;
                case 12: System.out.println("Logging out..."); break;
                default: System.out.println("Invalid choice! Try again.");
            }
        } while(choice != 12);
    }

    void viewAssistingCourses() {
        System.out.println("\n\033[1;36m===== Assisting Courses =====\033[0m");
        if (assistingCourses.isEmpty()) {
            System.out.println("No courses assigned yet.");
            return;
        }
        for (course c : assistingCourses) {
            System.out.println(c.code + " - " + c.name + " | Enrolled: " + c.enrolledStudents.size());
        }
    }

    void viewEnrolledStudents(Scanner sc) {
        System.out.print("Enter Course Code to view students: ");
        String code = sc.nextLine().trim();
        
        course target = null;
        for (course c : assistingCourses) {
            if (c.code.equalsIgnoreCase(code)) {
                target = c; break;
            }
        }

        if (target == null) {
            System.out.println("You are not assisting this course.");
            return;
        }

        System.out.println("\n\033[1;36m--- Enrolled Students for " + target.name + " ---\033[0m");
        for (student s : target.enrolledStudents) {
            System.out.println(s.getName() + " (" + s.getEmail() + ")");
        }
    }

    void uploadGrades(Scanner sc) {
        System.out.print("Enter Course Code to upload grades: ");
        String code = sc.nextLine().trim();
        
        course target = null;
        for (course c : assistingCourses) {
            if (c.code.equalsIgnoreCase(code)) {
                target = c; break;
            }
        }

        if (target == null) {
            System.out.println("You are not assisting this course.");
            return;
        }

        System.out.println("Enter grades for following students:");
        for (student s : target.enrolledStudents) {
            if (!s.grades.containsKey(target)) {
                System.out.print(s.getName() + ": ");
                s.grades.put(target, sc.nextLine().toUpperCase());
            }
        }
        System.out.println("Grades uploaded successfully.");
    }
}
