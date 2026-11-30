# Laundromat Simulator

## Overview

This Java application simulates a laundromat with two large washers, two small washers, and four dryers. Each equipment type has its own FIFO waiting queue.

Users enter their name and select an equipment type. If a matching machine is available, they receive it immediately. Otherwise, they join the corresponding queue. Clicking **Finish** completes the current cycle and assigns the next waiting visitor.

Users can also select **Dry after washing**. After washing, the system automatically assigns them to an available dryer or adds them to the end of the dryer queue.

## Requirements

- Java 17
- Eclipse IDE
- The course's CS2-Support project for tests using `student.TestCase`
- JUnit support for running the test suite

## Setup and Run

1. Clone or download this repository.
2. Import the project into Eclipse.
3. Set the project's JRE and compiler compliance level to Java 17.
4. Import the course's CS2-Support project if it is not already in the workspace.
5. Open **Project Properties → Java Build Path → Projects** and add **CS2-Support** to the classpath.
6. Save all files and allow Eclipse to build the project. Ensure **Project → Build Automatically** is enabled.
7. Right-click `LaundryApp.java` and select **Run As → Java Application**.

All application classes belong to the `Laundry` package.

## Running Tests

In Eclipse, right-click a test file and select **Run As → JUnit Test**. Select the project and use the same command to run its tests together.

The test files are:

- `LinkedQueueTest.java`
- `VisitorTest.java`
- `MachineTest.java`
- `LaundryModelTest.java`
- `LaundryControllerTest.java`
- `LaundryViewTest.java`

Model and Queue tests can run without opening the application. Tests that create Swing windows require a graphical environment.

## Using the Application

1. Enter a visitor's name.
2. Select **Large Washer**, **Small Washer**, or **Dryer**.
3. For washing requests, optionally select **Dry after washing**.
4. Click **Register**.
5. View the assignment or waiting list.
6. Click **Finish** beside an occupied machine to complete its cycle.

The automatic-drying option is disabled for direct dryer requests. For visitors who did not select automatic drying, the existing manual **Send finished visitor to dryer** button remains available.

## Design

### Model

- `LinkedQueue<T>` implements a singly linked FIFO queue.
- `Visitor` stores the visitor's ID, name, original equipment selection, and drying preference.
- `MachineType` identifies the three equipment categories.
- `Machine` stores one machine's identity and current visitor.
- `LaundryModel` owns the queues and machines and handles validation, assignment, completion, and drying transfers.

### View

`LaundryView` displays registration controls, machine status, waiting lists, and messages. It does not implement scheduling rules.

### Controller

`LaundryController` forwards user actions to the model and refreshes the view. `LaundryApp` creates and connects the application components.

The model contains no Swing code. Machine queries return detached snapshots, and waiting-list queries return separate lists, protecting internal state from external changes.

## Final Feature: Automatic Wash-to-Dry Transfer

We added a drying preference to `Visitor` and an overloaded `requestMachine()` method. When washing finishes, `LaundryModel` checks the preference and automatically requests dryer service.

Transfers preserve FIFO order by joining the end of the existing dryer queue. A visitor cannot request drying again after already transferring. Completing a dryer cycle does not trigger another transfer.

This feature changed `Visitor`, `LaundryModel`, `LaundryView`, and `LaundryController`. It did not require changes to `LinkedQueue`, `Machine`, or `MachineType`, matching our design prediction.

## Input Validation

The model rejects:

- Null, empty, or whitespace-only names.
- Names longer than 50 characters after trimming.
- Names containing control characters.
- Missing equipment selections.
- Unknown machine IDs.
- Completion requests for idle machines.
- Invalid or duplicate dryer-transfer requests.
- Automatic-drying requests combined with direct dryer registration.

Duplicate names are allowed because each registration receives a unique visitor ID. The controller displays validation errors without terminating the application.

## Scope and Limitations

Cycle completion is manually simulated using **Finish**; the application does not measure elapsed time. Consecutive Finish actions can complete successive visitors.

The manual dryer button remembers only the most recent wash-only visitor who finished washing. Automatic transfers do not depend on this manual selection.

Simulated cycle durations, estimated waiting times, machine breakdowns, and queue switching were not included in the final scope.

## Individual Reflections

Each member's individual reflection is stored in the repository's `writeups/` folder.

## Final Attribution

| File | Member(s) | Contribution |
|---|---|---|
| `MachineType.java` | Wenxin | Implemented and documented equipment types with GenAI assistance. |
| `Machine.java` | Wenxin | Implemented machine state, assignment, release, and validation with GenAI assistance. |
| `LaundryModel.java` | Wenxin | Implemented scheduling, validation, dryer requests, automatic transfers, and state snapshots with GenAI assistance. |
| `MachineTest.java` | Wenxin | Developed machine-state and exception tests with GenAI assistance. |
| `LaundryModelTest.java` | Wenxin | Developed model tests and automatic-transfer cases with GenAI assistance. |
| `LaundryApp.java` | Wenxin | Added the application entry point with GenAI assistance. |
| `LinkedQueue.java` | Yug | Implemented the singly linked FIFO queue. |
| `LinkedQueueTest.java` | Yug, Wenxin | Yug wrote the tests; Wenxin converted them to the course's `student.TestCase` format with GenAI assistance. |
| `Visitor.java` | Yug, Wenxin | Yug wrote the original class; Wenxin added the drying preference, constructor overload, final fields, and documentation with GenAI assistance. |
| `VisitorTest.java` | Yug, Wenxin | Yug wrote the original tests; Wenxin updated the test format and added drying-preference tests with GenAI assistance. |
| `LaundryView.java` | Ashwin, Wenxin | Ashwin wrote the original interface; Wenxin added the automatic-drying controls with GenAI assistance. |
| `LaundryController.java` | Ashwin, Wenxin | Ashwin wrote the original controller; Wenxin connected the drying preference and updated completion messages with GenAI assistance. |
| `LaundryControllerTest.java` | Ashwin | Developed controller tests. |
| `LaundryViewTest.java` | Ashwin | Developed view tests. |

## GenAI Use Since Deliverable 4

Wenxin Zhang used ChatGPT throughout the project to brainstorm ideas, refine the laundromat simulator’s scope, define the MVP and stretch goal, and review class design and MVC boundaries. It helped generate and review Java methods, explain code, write Javadoc comments, suggest and draft tests, and connect automatic drying across the model, view, and controller. I also used it to draft README reflections and GenAI acknowledgments.
Ashwin used ChatGPT to help with my LaundryView and LaundryController classes and JUnit tests. I first asked for help outlining the classes, then requested sample code and tests. I changed my prompts to match our project's coding style and cover more branches, especially after adding automatic drying. I kept the useful code and ideas but reviewed and adjusted them to fit our project. ChatGPT helped with organizing code and finding test cases, but I still needed to check for errors and make sure everything worked together.
Yug used ChatGPT to help complete the final testing for LaundryQueue and Visitor class. It also helped to find error in my code. I also used it to create some part of the presentation such as finding key difference between our scope and spec.

