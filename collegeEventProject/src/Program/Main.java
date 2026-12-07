package Program;

import java.util.*;

import EventService.EventService;
import FileManager.FileManager;
import Registration.Registration;
import collegeEvent.CollegeEvent;
import collegeEventProject.RegistrationStatus;
import collegeEventProject.Student;

import java.time.LocalDate;
public class Main {
    static Scanner sc = new Scanner(System.in);
    static EventService service = new EventService();
    public static void main(String[] args) {
        try
        { 
        		service.loadAll();
        	} 
        catch(Exception e)
        {
        		System.out.println("File Error: "+e.getMessage());
        		return; 
        	}
        while(true) {
            System.out.println("\n--- MAIN MENU ---\n1. Register student\n2. Admin menu\n3. Student menu\n0. Exit");
            System.out.print("Choice: "); String ch = sc.nextLine().trim();
            if(ch.equals("1")) registerStudent();
            else if(ch.equals("2")) adminMenu();
            else if(ch.equals("3")) studentMenu();
            else if(ch.equals("0")) { System.out.println("Bye!"); return; }
            else System.out.println("Invalid choice, try again.");
        }
    }
    static void registerStudent() {
        System.out.print("Enter name: "); String name = sc.nextLine();
        System.out.print("Enter department: "); String dept = sc.nextLine();
        try{ Student s = service.addStudent(name, dept); System.out.println("Student registered! ID: "+s.getId()); s.showProfile(); }
        catch(Exception e){ System.out.println("Error: "+e.getMessage()); }
    }
    static void adminMenu() {
        while(true) {
            System.out.println("\n--- ADMIN MENU ---\n1. Add event\n2. View events\n3. View students\n4. View event participants\n5. View reports\n0. Back");
            System.out.print("Choice: "); String ch = sc.nextLine().trim();
            if(ch.equals("0")) return;
            try {
                if(ch.equals("1")) {
                    System.out.print("Title: "); String title = sc.nextLine();
                    System.out.print("Date (yyyy-MM-dd): "); LocalDate date = LocalDate.parse(sc.nextLine().trim());
                    System.out.println("Category: 1.Technical 2.Cultural 3.Sports 4.Other"); System.out.print("Choice 1-4: ");
                    int cat = Integer.parseInt(sc.nextLine().trim());
                    if(cat<1||cat>4){ System.out.println("Invalid category"); continue; }
                    System.out.print("Capacity 1-1000: "); int cap = Integer.parseInt(sc.nextLine().trim());
                    CollegeEvent e = service.addEvent(title, date, EventService.CATEGORIES[cat-1], cap);
                    System.out.println("Event added! ID: "+e.getId());
                } else if(ch.equals("2")) {
                    if(service.getEvents().isEmpty()) System.out.println("No records found.");
                    for(CollegeEvent e: service.getEvents()) e.showDetails(service.countActive(e.getId()));
                } else if(ch.equals("3")) {
                    if(service.getStudents().isEmpty()) System.out.println("No records found.");
                    for(Student s: service.getStudents()) s.showProfile();
                } else if(ch.equals("4")) {
                    System.out.print("Enter Event ID: "); int eid = Integer.parseInt(sc.nextLine().trim());
                    boolean any=false;
                    for(Registration r: service.getRegistrations()) if(r.getEventId()==eid && r.getStatus()==RegistrationStatus.ACTIVE) {
                        Student s = service.findStudent(r.getStudentId()); if(s!=null) { s.showProfile(); any=true; }
                    }
                    if(!any) System.out.println("No participants found.");
                } else if(ch.equals("5")) {
                    String rep = service.buildReport(); System.out.println(rep);
                    System.out.print("Save report? (y/n): "); if(sc.nextLine().trim().equalsIgnoreCase("y")){ FileManager.saveReport(rep); System.out.println("Report saved to data/report.txt"); }
                } else System.out.println("Invalid choice");
            } catch(Exception e){ System.out.println("Error: "+e.getMessage()); }
        }
    }
    static void studentMenu() {
        System.out.print("Enter student ID: ");
        int sid; try{ sid = Integer.parseInt(sc.nextLine().trim()); } catch(Exception e){ System.out.println("Invalid ID"); return; }
        Student me = service.findStudent(sid); if(me==null){ System.out.println("Student not found"); return; }
        me.showProfile();
        while(true) {
            System.out.println("\n--- STUDENT MENU ---\n1. View events\n2. Register for event\n3. Cancel my registration\n4. View my registration history\n0. Back");
            System.out.print("Choice: "); String ch = sc.nextLine().trim();
            if(ch.equals("0")) return;
            try {
                if(ch.equals("1")) {
                    if(service.getEvents().isEmpty()) System.out.println("No records found.");
                    for(CollegeEvent e: service.getEvents()) e.showDetails(service.countActive(e.getId()));
                } else if(ch.equals("2")) {
                    System.out.print("Register for event ID: "); int eid = Integer.parseInt(sc.nextLine().trim());
                    Registration r = service.register(sid, eid);
                    System.out.println("Registration "+r.getId()+" saved. Status: ACTIVE");
                    CollegeEvent e = service.findEvent(eid); System.out.println("Places left: "+(e.getCapacity()-service.countActive(eid)));
                } else if(ch.equals("3")) {
                    System.out.print("Cancel registration ID: "); int rid = Integer.parseInt(sc.nextLine().trim());
                    Registration r = service.cancel(rid, sid);
                    System.out.println("Registration saved. Status: CANCELLED");
                    CollegeEvent e = service.findEvent(r.getEventId()); System.out.println("Places left: "+(e.getCapacity()-service.countActive(e.getId())));
                } else if(ch.equals("4")) {
                    boolean any=false;
                    for(Registration r: service.getRegistrations()) if(r.getStudentId()==sid) {
                        CollegeEvent e = service.findEvent(r.getEventId());
                        System.out.println("Reg ID: "+r.getId()+" | Event: "+(e!=null?e.getTitle():"?")+" | Status: "+r.getStatus()); any=true;
                    }
                    if(!any) System.out.println("No records found.");
                } else System.out.println("Invalid choice");
            } catch(Exception e)
            { 
            		System.out.println("Error: "+e.getMessage());
            	}
        }
    }
}