import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Scanner;

public class admin extends user
{
    private static final String AdminEmail = "admin@svnit";
    private static final String AdminPass = "svnit1961";
    private static final String name="Admin";

    public admin()
    {
        super(AdminEmail, AdminPass,name);
    }

    public static String getAdminEmail() { return AdminEmail; }
    public static String getAdminPass() { return AdminPass; }

    private static ArrayList<course> c = new ArrayList<>();

    public static ArrayList<course> getCourses() {
        return c;
    }

    static {
        // SEM 1
        c.add(new course("CS101", "Introduction to Computer Science", 1, 4, new ArrayList<>()));
        c.add(new course("CS102", "Introduction to Programming", 1, 4, new ArrayList<>()));
        c.add(new course("HS101", "English and Professional Communication", 1, 4, new ArrayList<>()));
        c.add(new course("EE101", "Basic Electrical and Electronics Engineering", 1, 4, new ArrayList<>()));
        c.add(new course("MA101", "Fundamentals of Engineering Mathematics", 1, 4, new ArrayList<>()));
        
        // SEM 2
        c.add(new course("CS201", "Data Structures", 2, 5,new ArrayList<>(Arrays.asList("CS102"))));
        c.add(new course("CS202", "Object Oriented Programming", 2, 4,new ArrayList<>(Arrays.asList())));
        c.add(new course("EN201", "Energy and Environmental Engineering", 2, 4,new ArrayList<>()));
        c.add(new course("MA201", "Linear Algebra and Statistics", 2, 4,new ArrayList<>(Arrays.asList("MA101"))));
        c.add(new course("EC201", "Digital Electronics and Logic Design", 2, 4,new ArrayList<>(Arrays.asList("EE101"))));
        c.add(new course("HS201", "Indian Value System", 2, 2,new ArrayList<>()));
    }

    void menu(Scanner sc)
    {
        int choice;
        do
        {
            System.out.println("\n" + Colors.CYAN_BOLD + "===== Admin Menu =====" + Colors.RESET);
            System.out.println("1. Manage Course Catalog");
            System.out.println("2. Manage Student Records");
            System.out.println("3. Assign Professor to Course");
            System.out.println("4. Handle Complaints");
            System.out.println("5. Admin Special Settings"); // Contains assign TA and deadline
            System.out.println("6. Logout");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch(choice)
            {
                case 1: courseCatalog(sc); break;
                case 2: studentRecords(sc); break;
                case 3: assignProfessor(sc); break;
                case 4: handleComplaints(sc); break;
                case 5: adminSettings(sc); break;
                case 6: System.out.println("Logging out..."); break;
                default: System.out.println(Colors.RED + "Invalid choice! Try again." + Colors.RESET);
            }
        } while(choice != 6);
    }

    public void adminSettings(Scanner sc) {
        int choice;
        do {
            System.out.println("\n" + Colors.CYAN_BOLD + "--- Admin Settings ---" + Colors.RESET);
            System.out.println("1. Assign Student as TA to a Course");
            System.out.println("2. Toggle Drop Deadline limit (Currently Deadline Passed: " + course.dropDeadlinePassed + ")");
            System.out.println("3. Back");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch(choice) {
                case 1: assignTA(sc); break;
                case 2:
                    course.dropDeadlinePassed = !course.dropDeadlinePassed;
                    DatabaseHelper.updateSettings("drop_deadline_passed", String.valueOf(course.dropDeadlinePassed));
                    System.out.println("Drop Deadline passed state is now: " + course.dropDeadlinePassed);
                    break;
                case 3: break;
                default: System.out.println(Colors.RED + "Invalid choice." + Colors.RESET);
            }
        } while (choice != 3);
    }

    public void assignTA(Scanner sc) {
        System.out.print("Enter Student Email to make TA: ");
        String email = sc.nextLine();
        student targetS = null;
        for (student s : Main.students) {
            if (s.getEmail().equalsIgnoreCase(email)) {
                targetS = s; break;
            }
        }
        if (targetS == null) { System.out.println(Colors.RED + "Student not found!" + Colors.RESET); return; }

        System.out.print("Enter Course Code: ");
        String code = sc.nextLine();
        course targetC = null;
        for (course cr : c) {
            if (cr.code.equalsIgnoreCase(code)) {
                targetC = cr; break;
            }
        }
        if (targetC == null) { System.out.println(Colors.RED + "Course not found!" + Colors.RESET); return; }

        TA targetTA = null;
        if (targetS instanceof TA) {
            targetTA = (TA) targetS;
        } else {
            // Replace student with TA in the list
            targetTA = new TA(targetS.getEmail(), targetS.getPassword(), targetS.getName(), targetS.sem);
            targetTA.grades = targetS.grades;
            targetTA.currentCourses = targetS.currentCourses;
            Main.students.remove(targetS);
            Main.students.add(targetTA);
        }

        targetTA.assistingCourses.add(targetC);
        DatabaseHelper.saveUser(targetTA, "TA", targetTA.sem);
        System.out.println(Colors.GREEN + targetTA.getName() + " is now a TA for " + targetC.name + Colors.RESET);
    }

    public void assignTAGUI(String studentEmail, String courseCode) throws Exception {
        student targetS = null;
        for (student s : Main.students) {
            if (s.getEmail().equalsIgnoreCase(studentEmail)) { targetS = s; break; }
        }
        if (targetS == null) throw new Exception("Student not found!");

        course targetC = null;
        for (course cr : c) {
            if (cr.code.equalsIgnoreCase(courseCode)) { targetC = cr; break; }
        }
        if (targetC == null) throw new Exception("Course not found!");

        TA targetTA = (targetS instanceof TA) ? (TA) targetS : new TA(targetS.getEmail(), targetS.getPassword(), targetS.getName(), targetS.sem);
        if (!(targetS instanceof TA)) {
            targetTA.grades = targetS.grades;
            targetTA.currentCourses = targetS.currentCourses;
            Main.students.remove(targetS);
            Main.students.add(targetTA);
        }
        if (!targetTA.assistingCourses.contains(targetC)) targetTA.assistingCourses.add(targetC);
        DatabaseHelper.saveUser(targetTA, "TA", targetTA.sem);
    }

    void courseCatalog(Scanner sc)
    {
        int choice;
        do
        {
            System.out.println("\n" + Colors.CYAN_BOLD + "--- Course Catalog ---" + Colors.RESET);
            System.out.println("1. View Courses");
            System.out.println("2. Add Course");
            System.out.println("3. Delete Course");
            System.out.println("4. Back");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch(choice)
            {
                case 1: viewCourse(); break;
                case 2:
                    System.out.print("Enter Course Code: ");
                    String code = sc.nextLine();
                    System.out.print("Enter Course Name: ");
                    String cname = sc.nextLine();
                    System.out.print("Enter Semester: ");
                    int sem = sc.nextInt();
                    System.out.print("Enter Credit: ");
                    int credit = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter prerequisites (comma separated codes, or blank): ");
                    String reqLine = sc.nextLine();
                    ArrayList<String> reqs = new ArrayList<>();
                    if (!reqLine.trim().isEmpty()) {
                        String[] reqArr = reqLine.split(",");
                        for (String r : reqArr) reqs.add(r.trim());
                    }
                    course newCourse = new course(code, cname, sem, credit, reqs);
                    c.add(newCourse);
                    Collections.sort(c);
                    DatabaseHelper.addCourse(newCourse);
                    System.out.println(Colors.GREEN + "Course added successfully." + Colors.RESET);
                    break;
                case 3:
                    System.out.print("Enter Course Code to delete: ");
                    String delCode = sc.nextLine();
                    course target = null;
                    for (course cr : c) {
                        if (cr.code.equalsIgnoreCase(delCode)) {
                            target = cr; break;
                        }
                    }
                    if (target != null) {
                        c.remove(target);
                        DatabaseHelper.deleteCourse(target.code);
                        System.out.println(Colors.GREEN + "Course deleted." + Colors.RESET);
                    } else {
                        System.out.println(Colors.RED + "Course not found." + Colors.RESET);
                    }
                    break;
                case 4: break;
                default: System.out.println(Colors.RED + "Invalid choice." + Colors.RESET);
            }
        } while(choice != 4);
    }

    void viewCourse()
    {
        if(c.isEmpty()) {
            System.out.println("\n" + Colors.YELLOW + "No courses available." + Colors.RESET + "\n");
            return;
        }

        System.out.println("\n" + Colors.CYAN_BOLD + "===== Available Courses =====" + Colors.RESET);
        for(course cr : c) {
            System.out.println(cr);
            System.out.println("-------------------");
        }
    }

    void studentRecords(Scanner sc) {
        int choice;
        do {
            System.out.println("\n" + Colors.CYAN_BOLD + "--- Student Records ---" + Colors.RESET);
            System.out.println("1. View All Students");
            System.out.println("2. Update Student Info (Name)");
            System.out.println("3. Back");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch(choice) {
                case 1:
                    if (Main.students.isEmpty()) {
                        System.out.println("No registered students.");
                    } else {
                        for (student s : Main.students) {
                            String type = (s instanceof TA) ? "[TA]" : "[Student]";
                            System.out.println(type + " Email: " + s.getEmail() + " | Name: " + s.getName() + " | Sem: " + s.sem);
                            System.out.println("Registered Courses: " + s.currentCourses.size());
                            System.out.println("Completed Courses: " + s.grades.size());
                            System.out.println("--------------");
                        }
                    }
                    break;
                case 2:
                    System.out.print("Enter Student Email: ");
                    String email = sc.nextLine();
                    student target = null;
                    for (student s : Main.students) {
                        if (s.getEmail().equalsIgnoreCase(email)) {
                            target = s; break;
                        }
                    }
                    if (target != null) {
                        System.out.print("Enter new name: ");
                        target.name = sc.nextLine();
                        System.out.println("Student info updated.");
                    } else {
                        System.out.println(Colors.RED + "Student not found." + Colors.RESET);
                    }
                    break;
                case 3: break;
                default: System.out.println("Invalid choice.");
            }
        } while(choice != 3);
    }

    void assignProfessor(Scanner sc) {
        System.out.println("\n" + Colors.CYAN_BOLD + "--- Assign Professor to Course ---" + Colors.RESET);
        System.out.print("Enter Course Code: ");
        String code = sc.nextLine();
        
        course targetC = null;
        for (course cr : c) {
            if (cr.code.equalsIgnoreCase(code)) {
                targetC = cr; break;
            }
        }
        if (targetC == null) {
            System.out.println(Colors.RED + "Course not found!" + Colors.RESET);
            return;
        }

        System.out.print("Enter Professor Email: ");
        String email = sc.nextLine();

        prof targetP = null;
        for (prof p : Main.professors) {
            if (p.getEmail().equalsIgnoreCase(email)) {
                targetP = p; break;
            }
        }
        if (targetP == null) {
            System.out.println(Colors.RED + "Professor not found!" + Colors.RESET);
            return;
        }

        targetC.professor = targetP;
        targetP.assignedCourses.add(targetC);
        System.out.println(Colors.GREEN + "Assigned " + targetP.getName() + " to " + targetC.name + Colors.RESET);
    }

    void handleComplaints(Scanner sc) {
        int choice;
        do {
            System.out.println("\n" + Colors.CYAN_BOLD + "--- Handle Complaints ---" + Colors.RESET);
            System.out.println("1. View Pending Complaints");
            System.out.println("2. View Resolved Complaints");
            System.out.println("3. Update Complaint Status");
            System.out.println("4. Back");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    for (Complaint comp : Main.complaints) {
                        if (comp.getStatus().equals("Pending")) {
                            System.out.println(comp);
                            System.out.println("--------------");
                        }
                    }
                    break;
                case 2:
                    for (Complaint comp : Main.complaints) {
                        if (comp.getStatus().equals("Resolved")) {
                            System.out.println(comp);
                            System.out.println("--------------");
                        }
                    }
                    break;
                case 3:
                    System.out.print("Enter Complaint ID to resolve: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    
                    Complaint target = null;
                    for (Complaint comp : Main.complaints) {
                        if (comp.getId() == id) {
                            target = comp; break;
                        }
                    }

                    if (target != null) {
                        System.out.print("Mark as Resolved? (y/n): ");
                        String conf = sc.nextLine();
                        if (conf.equalsIgnoreCase("y")) {
                            target.setStatus("Resolved");
                            DatabaseHelper.updateComplaintStatus(target.getId(), "Resolved");
                            System.out.println(Colors.GREEN + "Complaint status updated." + Colors.RESET);
                        }
                    } else {
                        System.out.println(Colors.RED + "Complaint ID not found." + Colors.RESET);
                    }
                    break;
                case 4: break;
                default: System.out.println(Colors.RED + "Invalid choice." + Colors.RESET);
            }
        } while (choice != 4);
    }
}