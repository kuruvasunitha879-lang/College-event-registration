package Registration;

import collegeEventProject.RegistrationStatus;

public class Registration {
    private final int id;
    private final int studentId; private final int eventId;
    private RegistrationStatus status;
    public Registration(int id, int studentId, int eventId, RegistrationStatus status) {
        this.id = id; this.studentId = studentId; this.eventId = eventId; this.status = status;
    }
    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getEventId() { return eventId; }
    public RegistrationStatus getStatus() { return status; }
    public void cancel() { this.status = RegistrationStatus.CANCELLED; }
}