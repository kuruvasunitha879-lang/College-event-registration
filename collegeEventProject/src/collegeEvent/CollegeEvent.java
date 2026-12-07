package collegeEvent;

import java.time.LocalDate;
public class CollegeEvent {
    private final int id;
    private String title;
    private LocalDate date;
    private String category; 
    private int capacity;
    public CollegeEvent(int id, String title, LocalDate date, String category, int capacity) 
    {
        this.id = id; this.title = title; this.date = date;
        this.category = category; this.capacity = capacity;
    }
    public int getId() 
    {	
    		return id;
    	}
    public String getTitle() 
    {
    		return title; 
    	}
    public LocalDate getDate()
    {
    		return date;
    	}
    public String getCategory() 
    {
    		return category; 
    	}
    public int getCapacity()
    {
    		return capacity;
    	}
    public void showDetails(int activeCount) {
        System.out.println("Event ID: " + id + " | " + title + " | " + date + " | " + category +
            " | Capacity: " + capacity + " | Active: " + activeCount + " | Places left: " + (capacity - activeCount));
    }
}