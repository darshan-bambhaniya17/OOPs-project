import java.util.ArrayList;
import java.util.Scanner;

public class Main
{
    // Lists to store registered students, professors, and complaints
    public static ArrayList<student> students = new ArrayList<>();
    public static ArrayList<prof> professors = new ArrayList<>();
    public static ArrayList<Complaint> complaints = new ArrayList<>();

    public static void main(String[] args)
    {
        Scanner sc = new Scanner(System.in);
        int choice = 0;

        System.out.println(Colors.CYAN_BOLD + "=========================================" + Colors.RESET);
        System.out.println(Colors.CYAN_BOLD + "       Welcome to SVNIT Portal" + Colors.RESET);
        System.out.println(Colors.CYAN_BOLD + "=========================================" + Colors.RESET);

        do
        {
            System.out.println("\n" + Colors.CYAN_BOLD + "--- Main Menu ---" + Colors.RESET);
            System.out.println("1. Login as Student / TA");
            System.out.println("2. Login as Professor");
            System.out.println("3. Login as Administrator");
            System.out.println("4. Sign Up as Student");
            System.out.println("5. Sign Up as Professor");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");
            if (sc.hasNextInt()) {
                choice = sc.nextInt();
                sc.nextLine();
            } else {
                sc.nextLine();
                System.out.println(Colors.RED + "Invalid input!" + Colors.RESET);
                continue;
            }

            switch(choice)
            {
                case 1:
                    loginStudent(sc);
                    break;
                case 2:
                    loginProfessor(sc);
                    break;
                case 3:
                    loginAdmin(sc);
                    break;
                case 4:
                    signUpStudent(sc);
                    break;
                case 5:
                    signUpProfessor(sc);
                    break;
                case 6:
                    System.out.println(Colors.GREEN + "Thank you for using SVNIT Portal. Goodbye!" + Colors.RESET);
                    break;
                default:
                    System.out.println(Colors.RED + "Invalid choice! Please try again." + Colors.RESET);
            }
        } while(choice != 6);

        sc.close();
    }


    static void signUpStudent(Scanner sc)
    {
        System.out.println("\n" + Colors.CYAN_BOLD + "--- Student Sign Up ---" + Colors.RESET);
        System.out.print("Enter your name: ");
        String name = sc.nextLine();
        System.out.print("Enter semester: ");
        int sem = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter email: ");
        String email = sc.nextLine();

        // Check if email is already registered
        for(student s : students)
        {
            if(s.getEmail().equals(email))
            {
                System.out.println(Colors.YELLOW + "This email is already registered! Please login instead." + Colors.RESET);
                return;
            }
        }

        System.out.print("Create password: ");
        String psw = sc.nextLine();
        System.out.print("Confirm password: ");
        String confirmPsw = sc.nextLine();

        if(!psw.equals(confirmPsw))
        {
            System.out.println(Colors.RED + "Passwords do not match! Sign up failed." + Colors.RESET);
            return;
        }

        students.add(new student(email, psw, name, sem));
        System.out.println(Colors.GREEN + name + ", you registered successfully! You can now login." + Colors.RESET);
    }

    static void signUpProfessor(Scanner sc)
    {
        System.out.println("\n" + Colors.CYAN_BOLD + "--- Professor Sign Up ---" + Colors.RESET);
        System.out.print("Enter your name: ");
        String name = sc.nextLine();
        System.out.print("Enter email: ");
        String email = sc.nextLine();

        // Check if email is already registered
        for(prof p : professors)
        {
            if(p.getEmail().equals(email))
            {
                System.out.println(Colors.YELLOW + "This email is already registered! Please login instead." + Colors.RESET);
                return;
            }
        }

        System.out.print("Create password: ");
        String psw = sc.nextLine();
        System.out.print("Confirm password: ");
        String confirmPsw = sc.nextLine();

        if(!psw.equals(confirmPsw))
        {
            System.out.println(Colors.RED + "Passwords do not match! Sign up failed." + Colors.RESET);
            return;
        }

        professors.add(new prof(email, psw, name));
        System.out.println(Colors.GREEN + "Professor registered successfully! You can now login." + Colors.RESET);
    }


    static void loginStudent(Scanner sc)
    {
        System.out.println("\n" + Colors.CYAN_BOLD + "--- Student / TA Login ---" + Colors.RESET);
        System.out.print("Enter email: ");
        String email = sc.nextLine();
        System.out.print("Enter password: ");
        String psw = sc.nextLine();

        try {
            boolean found = false;
            for(student s : students)
            {
                if(s.authenticate(email, psw))
                {
                    System.out.println(Colors.GREEN + "Login successful! Welcome, " + s.getName() + Colors.RESET);
                    s.menu(sc);
                    found = true;
                    return;
                }
            }
            if(!found) {
                throw new InvalidLoginException("Invalid email or password! Please try again or sign up first.");
            }
        } catch (InvalidLoginException e) {
            System.out.println(Colors.RED + "Error: " + e.getMessage() + Colors.RESET);
        }
    }

    static void loginProfessor(Scanner sc)
    {
        System.out.println("\n" + Colors.CYAN_BOLD + "--- Professor Login ---" + Colors.RESET);
        System.out.print("Enter email: ");
        String email = sc.nextLine();
        System.out.print("Enter password: ");
        String psw = sc.nextLine();

        try {
            boolean found = false;
            for(prof p : professors)
            {
                if(p.authenticate(email, psw))
                {
                    System.out.println(Colors.GREEN + "Login successful! Welcome, " + p.getName() + " sir/ma'am" + Colors.RESET);
                    p.menu(sc);
                    found = true;
                    return;
                }
            }
            if(!found) {
                throw new InvalidLoginException("Invalid email or password! Please try again or sign up first.");
            }
        } catch (InvalidLoginException e) {
            System.out.println(Colors.RED + "Error: " + e.getMessage() + Colors.RESET);
        }
    }

    static void loginAdmin(Scanner sc)
    {
        System.out.println("\n" + Colors.CYAN_BOLD + "--- Administrator Login ---" + Colors.RESET);
        System.out.print("Enter admin email: ");
        String email = sc.nextLine();
        System.out.print("Enter admin password: ");
        String psw = sc.nextLine();

        admin a = new admin();
        try {
            if(a.authenticate(email, psw))
            {
                System.out.println(Colors.GREEN + "Login successful! Welcome, Administrator." + Colors.RESET);
                a.menu(sc);
            }
            else
            {
                throw new InvalidLoginException("Invalid credentials! Access denied.");
            }
        } catch (InvalidLoginException e) {
            System.out.println(Colors.RED + "Error: " + e.getMessage() + Colors.RESET);
        }
    }
}
