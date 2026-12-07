package collegeEventProject;

public class Student extends User {
    private String department;
    public Student(int id, String name, String department) {
        super(id, name); this.department = department;
    }
    public String getDepartment() 
    {
    		return department; 
    }
    public void setDepartment(String d) 
    {
    		this.department = d;
    	}
    @Override 
    public void showProfile() {
        System.out.println("Student | ID: " + getId() + " | Name: " + getName() + " | Dept: " + department);
    }
}