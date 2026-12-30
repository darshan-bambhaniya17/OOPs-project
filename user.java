import java.util.Scanner;

abstract class user 
{
    protected String email;
    protected String psw;
    protected String name;

    public user(String email, String psw,String name) 
    {
        this.email = email;
        this.psw = psw;
        this.name=name;
    }

    public String getEmail() 
    {
        return email;
    }

    public String getPassword() 
    {
        return psw;
    }

    public String getName()
    {
        return name;
    }

    public boolean authenticate(String email, String psw) 
    {
        return this.email.equals(email) && this.psw.equals(psw);
    }

    abstract void menu(Scanner sc);
}