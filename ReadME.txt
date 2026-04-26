Campus Event Management System Instructions

Login Credentials
Default Users
Students (3):

S001 - Thabisile Thwala

S002 - Jane Smith

S003 - Bob Williams

Staff (2):

ST001 - Prof. Dumisani

ST002 - Dr. King

No passwords required - just enter the User ID and select the correct role.

How to Use the Program
Step 1: Login
text
Choose option: 1 (Existing User)
Enter User ID: ST001 (Prof Dumisani)
Select Role: Staff
Step 2: Create Events (Staff Only)
From Staff Menu:

text
Choose option: 1 (Create Event)

Enter Event ID: 101
Enter Event Name: Java Programming Workshop
Enter Date (dd/mm/yyyy): 15/06/2026
Enter Time (hh:mm): 09:30
Enter Location: Computer Lab 2
Enter Max Participants: 50

→ Event created successfully!
Create multiple events: Repeat the process

Example events to create:

text
ID: 101 - Java Programming Workshop | 15/06/2026 | 09:30 | Computer Lab 2 | 50 spots
ID: 102 - Welcome Party | 20/06/2026 | 18:30 | Student Center | 100 spots
ID: 103 - Study Workshop | 25/06/2026 | 14:00 | Library | 3 spots (for testing waitlist)
Step 3: View Events (Everyone)
As Staff: Option 4 - View All Events
As Student: Option 1 - View Available Events

Output:

text
ID: 101 | Java Programming Workshop  | 15/06/2026 09:30 | Computer Lab 2 | 0/50 | Waitlist: 0
ID: 102 | Welcome Party | 20/06/2026 18:30 | Student Center | 0/100 | Waitlist: 0
Step 4: Register for Event (Students Only)
From Student Menu:

text
Option 1: View Events (to see available Event IDs)
Option 2: Register for Event
Enter Event ID: 101

→ Successfully registered for Tech Career Fair!
If event is full:

text
→ Event is full. You have been added to the waitlist!
Step 5: Check Registration Status (Students Only)
text
Option 4: View My Registration Status
Enter Event ID: 101

→ Registration Status: Registered
Step 6: Cancel Registration (Students Only)
text
Option 3: Cancel Registration
Enter Event ID: 101

→ Registration cancelled successfully!
If someone was on waitlist:

text
=== NOTIFICATION ===
Registration cancelled. Student S003 has been promoted 
from the waitlist to the event!
Staff Complete Menu
text
1. Create Event - Add new event
2. Update Event - Change name/time/location
3. Cancel Event - Remove event completely
4. View All Events - See all with counts
5. View Participants - See who's registered/waitlisted
6. Search Events - By name or date
7. Sort Events - By name or date
8. Logout
Student Complete Menu
text
1. View Available Events - See all events
2. Register for Event - Join an event
3. Cancel Registration - Leave event/waitlist
4. View Registration Status - Check if registered/waitlisted
5. Search Events - Find events by name/date
6. Logout
Important Rules
Only Staff can create events - Students can only register

Events must be created first - No events exist initially

Date format: dd/mm/yyyy (25/12/2026)

Time format: HH:mm (14:30 for 2:30 PM)

Event IDs must be unique - Use different numbers

Can't register twice for same event

Testing the Waitlist Feature
Create event with small capacity (Staff):

text
Event ID: 200
Max Participants: 2
Register 3 students (Student accounts):

S001 → Registered (spot 1)

S002 → Registered (spot 2 - event full)

S003 → Waitlisted (position 1)

Cancel first student (S001):

S003 automatically promoted from waitlist

Notification appears

Quick Troubleshooting
Problem	Solution

No events showing	Login as Staff and create events first
Can't register	Make sure you're logged in as Student
Date error	Use format: 25/12/2026 (not 12/25/2026)
Time error	Use 24-hour: 14:30 (not 2:30 PM)
Wrong role	Check: S001=Student, ST001=Staff