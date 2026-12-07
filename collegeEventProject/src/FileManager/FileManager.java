package FileManager;

import java.io.*; import java.nio.charset.StandardCharsets;
import java.nio.file.*; import java.time.LocalDate;
import java.util.*;

import Registration.Registration;
import collegeEvent.CollegeEvent;
import collegeEventProject.RegistrationStatus;
import collegeEventProject.Student;
public class FileManager {
    public static final Path DATA_DIR = Paths.get("data");
    public static final Path STUDENTS = DATA_DIR.resolve("students.txt");
    public static final Path EVENTS = DATA_DIR.resolve("events.txt");
    public static final Path REGS = DATA_DIR.resolve("registrations.txt");
    public static final Path REPORT = DATA_DIR.resolve("report.txt");

    public static void ensureDataDir() throws IOException { Files.createDirectories(DATA_DIR); }

    private static void saveAtomic(Path target, List<String> lines) throws IOException {
        Path tmp = target.resolveSibling(target.getFileName() + ".tmp");
        try (BufferedWriter w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            for(String l : lines) { w.write(l); w.newLine(); }
        }
        Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
    }
    public static void saveStudents(List<Student> list) throws IOException {
        List<String> lines = new ArrayList<>();
        for(Student s : list) lines.add(s.getId()+"|"+s.getName()+"|"+s.getDepartment());
        saveAtomic(STUDENTS, lines);
    }
    public static void saveEvents(List<CollegeEvent> list) throws IOException {
        List<String> lines = new ArrayList<>();
        for(CollegeEvent e : list) lines.add(e.getId()+"|"+e.getTitle()+"|"+e.getDate()+"|"+e.getCategory()+"|"+e.getCapacity());
        saveAtomic(EVENTS, lines);
    }
    public static void saveRegistrations(List<Registration> list) throws IOException {
        List<String> lines = new ArrayList<>();
        for(Registration r : list) lines.add(r.getId()+"|"+r.getStudentId()+"|"+r.getEventId()+"|"+r.getStatus());
        saveAtomic(REGS, lines);
    }
    public static void saveReport(String report) throws IOException {
        try(BufferedWriter w = Files.newBufferedWriter(REPORT, StandardCharsets.UTF_8)) { w.write(report); }
    }
    public static List<Student> loadStudents() throws IOException {
        List<Student> list = new ArrayList<>(); Set<Integer> ids = new HashSet<>();
        if(!Files.exists(STUDENTS)) return list;
        List<String> lines = Files.readAllLines(STUDENTS, StandardCharsets.UTF_8);
        for(int i=0;i<lines.size();i++) {
            String line = lines.get(i); if(line.isBlank()) continue;
            String[] f = line.split("\\|", -1);
            if(f.length!=3) throw new IOException("students.txt line "+(i+1)+" invalid field count");
            int id = Integer.parseInt(f[0].trim());
            if(id<=0 || !ids.add(id)) throw new IOException("students.txt line "+(i+1)+" duplicate/invalid ID");
            list.add(new Student(id, f[1], f[2]));
        }
        return list;
    }
    public static List<CollegeEvent> loadEvents() throws IOException {
        List<CollegeEvent> list = new ArrayList<>(); Set<Integer> ids = new HashSet<>();
        if(!Files.exists(EVENTS)) return list;
        List<String> lines = Files.readAllLines(EVENTS, StandardCharsets.UTF_8);
        for(int i=0;i<lines.size();i++) {
            String line = lines.get(i); if(line.isBlank()) continue;
            String[] f = line.split("\\|", -1);
            if(f.length!=5) throw new IOException("events.txt line "+(i+1)+" invalid");
            int id = Integer.parseInt(f[0].trim());
            if(id<=0 || !ids.add(id)) throw new IOException("events.txt duplicate ID line "+(i+1));
            LocalDate d = LocalDate.parse(f[2].trim());
            int cap = Integer.parseInt(f[4].trim());
            list.add(new CollegeEvent(id, f[1], d, f[3], cap));
        }
        return list;
    }
    public static List<Registration> loadRegistrations(List<Student> students, List<CollegeEvent> events) throws IOException {
        List<Registration> list = new ArrayList<>(); Set<Integer> ids = new HashSet<>();
        Set<Integer> sIds = new HashSet<>(); for(Student s: students) sIds.add(s.getId());
        Set<Integer> eIds = new HashSet<>(); for(CollegeEvent e: events) eIds.add(e.getId());
        if(!Files.exists(REGS)) return list;
        List<String> lines = Files.readAllLines(REGS, StandardCharsets.UTF_8);
        for(int i=0;i<lines.size();i++) {
            String line = lines.get(i); if(line.isBlank()) continue;
            String[] f = line.split("\\|", -1);
            if(f.length!=4) throw new IOException("registrations.txt line "+(i+1)+" invalid");
            int id = Integer.parseInt(f[0].trim());
            int sid = Integer.parseInt(f[1].trim());
            int eid = Integer.parseInt(f[2].trim());
            if(id<=0 || !ids.add(id)) throw new IOException("registrations.txt duplicate ID");
            if(!sIds.contains(sid) || !eIds.contains(eid)) throw new IOException("registrations.txt line "+(i+1)+" bad reference");
            list.add(new Registration(id, sid, eid, RegistrationStatus.valueOf(f[3].trim())));
        }
        return list;
    }
}