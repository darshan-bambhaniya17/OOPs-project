import java.util.ArrayList;

public class course implements Comparable<course>
{
    public String name;
    public int sem;
    public int credit;
    public String code; //course code
    public ArrayList<String> preReq; // pre requisites
    
    public String syllabus;
    public String classTiming;
    public int enrollmentLimit;
    public prof professor;
    public ArrayList<student> enrolledStudents;
    public ArrayList<Feedback<?>> feedbacks; // Generic feedback list
    public static boolean dropDeadlinePassed = false; // For Exception tracking

    public course(String code, String name, int sem, int credit, ArrayList<String> preReq)
    {
        this.code = code;
        this.name = name;
        this.sem = sem;
        this.credit = credit;
        this.preReq = preReq;
        
        this.syllabus = "Syllabus not yet updated.";
        this.classTiming = "TBD";
        this.enrollmentLimit = 60; // Default limit
        this.professor = null;
        this.enrolledStudents = new ArrayList<>();
        this.feedbacks = new ArrayList<>();
    }

    public course(String name, int sem, int credit)
    {
        this("", name, sem, credit, new ArrayList<>());
    }
    
    public String toString()
    {
        return "Course Name: "+this.name+"\nCode: "+this.code+"\nCredits: "+this.credit+"\nPreRequisites: "+this.preReq+"\nprofessor: "+(this.professor != null ? this.professor.getName() : "Not assigned")+"\n";
    }

    public int compareTo(course c)
    {
        return this.sem - c.sem;
    }

    public boolean isFull() {
        return enrolledStudents.size() >= enrollmentLimit;
    }

    public void addStudent(student s) {
        if (!isFull() && !enrolledStudents.contains(s)) {
            enrolledStudents.add(s);
        }
    }

    public void removeStudent(student s) {
        enrolledStudents.remove(s);
    }
}
