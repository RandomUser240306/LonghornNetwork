# LonghornNetwork
## ECE 422C Lab 4, 5, and 6: Networking with Fellow Longhorns!

### Longhorn Network

### Overview
This project simulates a social network called **Longhorn Network**, where students are matched with roommates and find referral paths for internships.

### Key Objectives
1. Implement the **Gale-Shapley** algorithm for roommate assignment.
2. Find internship referral paths using **Dijkstra’s algorithm**.
3. Use **multithreading** to simulate real-time actions like friend requests and chatting.

---

#### Folder Structure
- `src/`: Contains the main code files.
- `testing/`: Contains `input_sample.txt` and `output_sample.txt`: Sample input and output file format.
- `README.md`: Project instructions.

## React Implementation (for extra credit)

#### OS used: Windows 11, Java version 17

#### Setup Instructions:

1. Make sure npm and Java are installed on your computer, gson JAR should be included when you downloaded this code. If it isn't, install JAR into src/libraries.
2. cd into LonghornNetwork folder
3. run "scripts/build_server.bat" to compile Java files
4. run "scripts/client_setup.bat" to install React module dependencies
5. run "scripts/run_client.bat" to start React app
6. run "scripts/run_server.bat" to start Java server
7. Use "Import Data" in app to add testcases. The program uses the number of testcases done to determine the testcase number, so do them in order. "testing/" has "textcase1.txt", "textcase2.txt", and "textcase3.txt".
8. The Longhorn Network is now set up to use.

### AI Usage

I heavily used ChatGPT for both the frontend-backend networking and designing the UI. I first converted my NetworkUI into something that only dealt with Strings, extracting all the backend work into ClientHandler. I then asked ChatGPT to write a React UI based on my NetworkUI that uses HTTP commands, and to write a NetworkLabServer that deals with communicating with the React UI. ChatGPT was good at code generation, UI design, and brainstorming ideas. However, it worked best when given leading questions, so it was my job to plan out how I wanted the code to be structured and debug to figure out the most likely reasons for code issues.

### Future Use of React

I think React should just replace the current Swing content. Especially since UI design and networking/multithreading are taught very close to each other, it makes sense to have a Java+React project, where students are forced to use networking to link the two languages. 