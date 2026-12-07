package Admin;

import collegeEventProject.User;

public class Admin extends User {
    public Admin(int id, String name) { super(id, name); }
    @Override 
    public void showProfile() 
    {
        System.out.println("Admin | ID: " + getId() + " | Name: " + getName());
    }
}