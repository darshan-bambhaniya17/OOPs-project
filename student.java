import java.util.Scanner;
import java.util.ArrayList;
import java.util.HashMap;

public class student extends user {
    public int sem;
    public HashMap<course, String> grades = new HashMap<>();
    public ArrayList<course> currentCourses = new ArrayList<>();

    public student(String email, String psw, String name, int sem) {
        super(email, psw, name);
        this.sem = sem;
    }

    void menu(Scanner sc) {
        int choice;
        do {
            checkSemesterCompletion();
            System.out.println(
                    "\n" + Colors.CYAN_BOLD + "===== Student Menu (Semester " + sem + ") =====" + Colors.RESET);
            System.out.println("1. View Available Courses");
            System.out.println("2. Register for Course");
            System.out.println("3. Drop Course");
            System.out.println("4. View Schedule");
            System.out.println("5. Track Academic Progress");
            System.out.println("6. Submit Complaint");
            System.out.println("7. View My Complaints");
            System.out.println("8. Give Course Feedback");
            System.out.println("9. Logout");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    viewAvailableCourses();
                    break;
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
                case 4:
                    viewSchedule();
                    break;
                case 5:
                    trackProgress();
                    break;
                case 6:
                    submitComplaint(sc);
                    break;
                case 7:
                    viewMyComplaints();
                    break;
                case 8:
                    giveFeedback(sc);
                    break;
                case 9:
                    System.out.println("Logging out...");
                    break;
                default:
                    System.out.println(Colors.RED + "Invalid choice! Try again." + Colors.RESET);
            }
        } while (choice != 9);
    }

    public void checkSemesterCompletion() {
        if (!currentCourses.isEmpty()) {
            boolean allGraded = true;
            for (course c : currentCourses) {
                if (!grades.containsKey(c)) {
                    allGraded = false;
                    break;
                }
            }
            if (allGraded) {
                System.out.println(Colors.GREEN + "\nCongratulations! All grades for Semester " + sem
                        + " have been assigned." + Colors.RESET);
                currentCourses.clear();
                sem++;
                System.out.println(Colors.GREEN + "You are now promoted to Semester " + sem + "!" + Colors.RESET);
            }
        }
    }

    public void viewAvailableCourses() {
        System.out.println(
                "\n" + Colors.CYAN_BOLD + "===== Available Courses for Semester " + sem + " =====" + Colors.RESET);
        boolean found = false;
        for (course cr : admin.getCourses()) {
            if (cr.sem == this.sem) {
                System.out.print(cr);
                System.out.println("--------------");
                found = true;
            }
        }
        if (!found) {
            System.out.println(Colors.YELLOW + "No courses available for your current semester." + Colors.RESET);
        }
    }

    public void registerCourse(Scanner sc) throws CourseFullException {
        System.out.print("Enter Course Code to register: ");
        String code = sc.nextLine().trim();

        course targetCourse = null;
        for (course cr : admin.getCourses()) {
            if (cr.code.equalsIgnoreCase(code)) {
                targetCourse = cr;
                break;
            }
        }

        if (targetCourse == null) {
            System.out.println(Colors.RED + "Course not found!" + Colors.RESET);
            return;
        }

        if (targetCourse.sem != this.sem) {
            System.out.println(Colors.RED + "You can only register for courses in your current semester (Sem "
                    + this.sem + ")." + Colors.RESET);
            return;
        }

        if (currentCourses.contains(targetCourse) || grades.containsKey(targetCourse)) {
            System.out.println(Colors.RED + "You are already registered or have completed this course." + Colors.RESET);
            return;
        }

        if (targetCourse.isFull()) {
            throw new CourseFullException("Course enrollment limit reached for " + targetCourse.name + "!");
        }

        // Check prerequisites...............
        for (String reqCode : targetCourse.preReq) {
            boolean reqMet = false;
            for (course completed : grades.keySet()) {
                if (completed.code.equalsIgnoreCase(reqCode) && !grades.get(completed).equals("F")) {
                    reqMet = true;
                    break;
                }
            }
            if (!reqMet) {
                System.out.println(Colors.RED + "Prerequisite not met: " + reqCode + Colors.RESET);
                return;
            }
        }

        int currentCredits = 0;
        for (course c : currentCourses)
            currentCredits += c.credit;
        if (currentCredits + targetCourse.credit > 20) {
            System.out.println(Colors.RED + "Credit limit exceeded! You can take a maximum of 20 credits per semester."
                    + Colors.RESET);
            return;
        }

        currentCourses.add(targetCourse);
        targetCourse.addStudent(this);
        DatabaseHelper.addRegistration(this.email, targetCourse.code);
        System.out.println(Colors.GREEN + "Successfully registered for " + targetCourse.name + Colors.RESET);
    }

    public void registerCourseGUI(String code) throws Exception {
        course targetCourse = null;
        for (course cr : admin.getCourses()) {
            if (cr.code.equalsIgnoreCase(code)) {
                targetCourse = cr;
                break;
            }
        }
        if (targetCourse == null) throw new Exception("Course not found!");
        if (targetCourse.sem != this.sem) throw new Exception("You can only register for courses in your sem (" + this.sem + ").");
        if (currentCourses.contains(targetCourse) || grades.containsKey(targetCourse)) throw new Exception("Already registered/completed.");
        if (targetCourse.isFull()) throw new CourseFullException("Course full!");

        for (String reqCode : targetCourse.preReq) {
            boolean reqMet = false;
            for (course completed : grades.keySet()) {
                if (completed.code.equalsIgnoreCase(reqCode) && !grades.get(completed).equals("F")) {
                    reqMet = true; break;
                }
            }
            if (!reqMet) throw new Exception("Prerequisite not met: " + reqCode);
        }

        int currentCredits = 0;
        for (course c : currentCourses) currentCredits += c.credit;
        if (currentCredits + targetCourse.credit > 20) throw new Exception("Credit limit (20) exceeded!");

        currentCourses.add(targetCourse);
        targetCourse.addStudent(this);
        DatabaseHelper.addRegistration(this.email, targetCourse.code);
    }

    public void dropCourse(Scanner sc) throws DropDeadlinePassedException {
        if (course.dropDeadlinePassed) {
            throw new DropDeadlinePassedException("The deadline to drop courses for this semester has passed!");
        }

        System.out.print("Enter Course Code to drop: ");
        String code = sc.nextLine().trim();

        course targetCourse = null;
        for (course cr : currentCourses) {
            if (cr.code.equalsIgnoreCase(code)) {
                targetCourse = cr;
                break;
            }
        }

        if (targetCourse == null) {
            System.out.println(Colors.RED + "You are not registered for this course." + Colors.RESET);
            return;
        }

        System.out.print("Are you sure you want to drop " + targetCourse.name + "? (y/n): ");
        String conf = sc.nextLine();
        if (conf.equalsIgnoreCase("y")) {
            currentCourses.remove(targetCourse);
            targetCourse.removeStudent(this);
            DatabaseHelper.removeRegistration(this.email, targetCourse.code);
            System.out.println(Colors.GREEN + "Course dropped successfully." + Colors.RESET);
        } else {
            System.out.println(Colors.YELLOW + "Drop cancelled." + Colors.RESET);
        }
    }

    public void dropCourseGUI(String code) throws Exception {
        if (course.dropDeadlinePassed) throw new DropDeadlinePassedException("Deadline passed!");
        course target = null;
        for (course cr : currentCourses) {
            if (cr.code.equalsIgnoreCase(code)) { target = cr; break; }
        }
        if (target == null) throw new Exception("Not registered for this course.");
        currentCourses.remove(target);
        target.removeStudent(this);
        DatabaseHelper.removeRegistration(this.email, target.code);
    }

    public void viewSchedule() {
        System.out.println("\n" + Colors.CYAN_BOLD + "===== Weekly Schedule =====" + Colors.RESET);
        if (currentCourses.isEmpty()) {
            System.out.println(Colors.YELLOW + "You are not registered for any courses." + Colors.RESET);
            return;
        }
        for (course cr : currentCourses) {
            System.out.println(cr.code + " - " + cr.name);
            System.out.println("Timing: " + cr.classTiming);
            System.out.println("Professor: " + (cr.professor != null ? cr.professor.getName() : "TBD"));
            System.out.println("--------------");
        }
    }

    public void trackProgress() {
        System.out.println("\n" + Colors.CYAN_BOLD + "===== Academic Progress =====" + Colors.RESET);
        if (grades.isEmpty()) {
            System.out.println(Colors.YELLOW + "No completed courses yet." + Colors.RESET);
            return;
        }

        int totalCredits = 0;
        int totalPoints = 0;

        for (course cr : grades.keySet()) {
            String grade = grades.get(cr);
            int points = getGradePoints(grade);
            System.out.println(cr.code + " | " + cr.name + " | Credits: " + cr.credit + " | Grade: " + grade);
            totalCredits += cr.credit;
            totalPoints += points * cr.credit;
        }

        if (totalCredits > 0) {
            double cgpa = (double) totalPoints / totalCredits;
            System.out.printf("\nTotal Credits Completed: %d\n", totalCredits);
            System.out.printf("CGPA: %.2f\n", cgpa);
        }
    }

    public int getGradePoints(String grade) {
        switch (grade.toUpperCase()) {
            case "A+":
                return 10;
            case "A":
                return 9;
            case "B":
                return 8;
            case "C":
                return 7;
            case "D":
                return 6;
            case "E":
                return 5;
            case "F":
                return 0;
            default:
                return 0;
        }
    }

    public void submitComplaint(Scanner sc) {
        System.out.print("Enter description of your complaint: ");
        String desc = sc.nextLine();
        Complaint c = new Complaint(this, desc);
        Main.complaints.add(c);
        DatabaseHelper.saveComplaint(c);
        System.out.println(Colors.GREEN + "Complaint submitted successfully! ID: " + c.getId() + Colors.RESET);
    }

    public void submitComplaintGUI(String desc) {
        Complaint c = new Complaint(this, desc);
        Main.complaints.add(c);
        DatabaseHelper.saveComplaint(c);
    }

    public void viewMyComplaints() {
        System.out.println("\n" + Colors.CYAN_BOLD + "===== My Complaints =====" + Colors.RESET);
        boolean found = false;
        for (Complaint c : Main.complaints) {
            if (c.getStudent().getEmail().equals(this.email)) {
                System.out.println("ID: " + c.getId() + " | Status: " + c.getStatus());
                System.out.println("Desc: " + c.getDescription());
                System.out.println("--------------");
                found = true;
            }
        }
        if (!found) {
            System.out.println(Colors.YELLOW + "No complaints found." + Colors.RESET);
        }
    }

    public void giveFeedback(Scanner sc) {
        System.out.print("Enter Course Code to give feedback: ");
        String code = sc.nextLine().trim();
        course target = null;
        for (course cr : grades.keySet()) {
            if (cr.code.equalsIgnoreCase(code)) {
                target = cr;
                break;
            }
        }
        if (target == null) {
            System.out.println(Colors.RED + "You have not completed this course or invalid code." + Colors.RESET);
            return;
        }

        System.out.println("1. Give Numeric Rating (1-5)");
        System.out.println("2. Give Textual Feedback");
        int type = sc.nextInt();
        sc.nextLine();

        if (type == 1) {
            System.out.print("Enter rating (1-5): ");
            int rating = sc.nextInt();
            sc.nextLine();
            target.feedbacks.add(new Feedback<Integer>(this, rating));
        } else {
            System.out.print("Enter comment: ");
            String comment = sc.nextLine();
            target.feedbacks.add(new Feedback<String>(this, comment));
        }
        System.out.println(Colors.GREEN + "Feedback submitted successfully." + Colors.RESET);
    }

    public void giveFeedbackGUI(String code, String feedback, Integer rating) throws Exception {
        course target = null;
        for (course cr : grades.keySet()) {
            if (cr.code.equalsIgnoreCase(code)) { target = cr; break; }
        }
        if (target == null) throw new Exception("You haven't completed this course.");
        if (rating != null) target.feedbacks.add(new Feedback<Integer>(this, rating));
        else target.feedbacks.add(new Feedback<String>(this, feedback));
        DatabaseHelper.saveFeedback(this.email, code, feedback, rating);
    }
}
