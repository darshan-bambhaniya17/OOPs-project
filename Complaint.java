public class Complaint 
{
    private static int counter = 1;
    private int id;
    private student studentObj;
    private String description;
    private String status;

    public Complaint(student studentObj, String description) 
    {
        this.id = counter++;
        this.studentObj = studentObj;
        this.description = description;
        this.status = "Pending";
    }

    public int getId() 
    {
        return id;
    }

    public student getStudent() 
    {
        return studentObj;
    }

    public String getDescription() 
    {
        return description;
    }

    public String getStatus() 
    {
        return status;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }
    
    @Override
    public String toString() 
    {
        return "Complaint ID: " + id +
                "\nStudent: " + studentObj.getName() + " (" + studentObj.getEmail() + ")" +
                "\nDescription: " + description +
                "\nStatus: " + status;
    }


}
