package EventService;
import java.util.*;

import FileManager.FileManager;
import Registration.Registration;
import collegeEvent.CollegeEvent;
import collegeEventProject.RegistrationStatus;
import collegeEventProject.Student;

import java.time.LocalDate;
public class EventService {
    public static final String[] CATEGORIES = {"Technical","Cultural","Sports","Other"};
    private List<Student> students = new ArrayList<>();
    private List<CollegeEvent> events = new ArrayList<>();
    private List<Registration> registrations = new ArrayList<>();
    private int nextStudentId=1, nextEventId=1, nextRegId=1;

    public void loadAll() throws Exception {
        FileManager.ensureDataDir();
        students = FileManager.loadStudents();
        events = FileManager.loadEvents();
        registrations = FileManager.loadRegistrations(students, events);
        nextStudentId = maxIdStudents()+1; nextEventId = maxIdEvents()+1; nextRegId = maxIdRegs()+1;
    }
    private int maxIdStudents(){ int m=0; for(Student s:students) m=Math.max(m,s.getId()); return m; }
    private int maxIdEvents(){ int m=0; for(CollegeEvent e:events) m=Math.max(m,e.getId()); return m; }
    private int maxIdRegs(){ int m=0; for(Registration r:registrations) m=Math.max(m,r.getId()); return m; }

    public Student addStudent(String name, String dept) throws Exception {
        if(name.isBlank()||dept.isBlank()||name.contains("|")||dept.contains("|")) throw new IllegalArgumentException("Invalid name/dept. No | allowed.");
        Student s = new Student(nextStudentId++, name.trim(), dept.trim());
        students.add(s);
        try{ FileManager.saveStudents(students); } catch(Exception e){ students.remove(s); nextStudentId--; throw e; }
        return s;
    }
    public CollegeEvent addEvent(String title, LocalDate date, String category, int capacity) throws Exception {
        if(title.isBlank()||title.contains("|")) throw new IllegalArgumentException("Invalid title");
        if(capacity<1||capacity>1000) throw new IllegalArgumentException("Capacity must be 1-1000");
        CollegeEvent e = new CollegeEvent(nextEventId++, title.trim(), date, category, capacity);
        events.add(e);
        try{ FileManager.saveEvents(events); } catch(Exception ex){ events.remove(e); nextEventId--; throw ex; }
        return e;
    }
    public Student findStudent(int id){ for(Student s:students) if(s.getId()==id) return s; return null; }
    public CollegeEvent findEvent(int id){ for(CollegeEvent e:events) if(e.getId()==id) return e; return null; }
    public int countActive(int eventId){ int c=0; for(Registration r:registrations) if(r.getEventId()==eventId && r.getStatus()==RegistrationStatus.ACTIVE) c++; return c; }

    public Registration register(int studentId, int eventId) throws Exception {
        CollegeEvent ev = findEvent(eventId); if(ev==null) throw new IllegalArgumentException("Event not found");
        for(Registration r:registrations) if(r.getStudentId()==studentId && r.getEventId()==eventId && r.getStatus()==RegistrationStatus.ACTIVE)
            throw new IllegalArgumentException("You already have an active registration.");
        if(countActive(eventId) >= ev.getCapacity()) throw new IllegalArgumentException("Event is full.");
        Registration r = new Registration(nextRegId++, studentId, eventId, RegistrationStatus.ACTIVE);
        registrations.add(r);
        try{ FileManager.saveRegistrations(registrations); } catch(Exception e){ registrations.remove(r); nextRegId--; throw e; }
        return r;
    }
    public Registration cancel(int regId, int studentId) throws Exception {
        for(Registration r:registrations) {
            if(r.getId()==regId) {
                if(r.getStudentId()!=studentId) throw new IllegalArgumentException("This registration belongs to another student.");
                if(r.getStatus()==RegistrationStatus.CANCELLED) throw new IllegalArgumentException("Already cancelled.");
                r.cancel(); FileManager.saveRegistrations(registrations); return r;
            }
        }
        throw new IllegalArgumentException("Registration not found");
    }
    public List<Student> getStudents(){ return students; }
    public List<CollegeEvent> getEvents(){ return events; }
    public List<Registration> getRegistrations(){ return registrations; }

    public String buildReport() {
        int[] counts = new int[CATEGORIES.length];
        for(CollegeEvent e: events) for(int i=0;i<CATEGORIES.length;i++) if(e.getCategory().equals(CATEGORIES[i])) counts[i]++;
        HashSet<String> depts = new HashSet<>();
        for(Registration r: registrations) if(r.getStatus()==RegistrationStatus.ACTIVE) {
            Student s = findStudent(r.getStudentId()); if(s!=null) depts.add(s.getDepartment().trim().toUpperCase(Locale.ROOT));
        }
        long cancelled = registrations.stream().filter(r->r.getStatus()==RegistrationStatus.CANCELLED).count();
        StringBuilder sb = new StringBuilder("--- EVENT REPORT ---\n");
        for(int i=0;i<CATEGORIES.length;i++) sb.append(CATEGORIES[i]).append(": ").append(counts[i]).append(" events\n");
        for(CollegeEvent e: events) sb.append(e.getTitle()).append(" | Active: ").append(countActive(e.getId())).append(" | Places left: ").append(e.getCapacity()-countActive(e.getId())).append("\n");
        sb.append("Distinct Participating Departments: ").append(depts.size()).append(" -> ").append(depts).append("\n");
        sb.append("Cancelled Registrations: ").append(cancelled).append("\n");
        return sb.toString();
    }
}
