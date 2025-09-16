package projects;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

import projects.entity.Project;
import projects.exception.DbException;
import projects.service.ProjectService;

public class ProjectsApp {
	private Scanner scanner = new Scanner(System.in);
	private ProjectService projectService = new ProjectService();
	private Project curProject;

	// DbConnection.getConnection()

	// @formatter:off	
	
	//Edit Below to Add/Remove Menu Options
	private List<String> operations = List.of(
			"1) Add Project",
			"2) List Projects",
			"3) Select Project",
			"4) Update Project Details",
			"5) Delete Project"
			);
	//@formatter:on	

	//Menu Selection Options
	public static void main(String[] args) {
		new ProjectsApp().processUserSelections();
	}

	private void processUserSelections() {
		boolean done = false;

		while (!done) {
			try {
				int selection = getUserSelection();

				switch (selection) {
				case -1:
					done = exitMenu();
					break;

				case 1:
					createProjects();
					break;

				case 2:
					listProjects();
					break;

				case 3:
					selectProjects();
					break;

				case 4:
					updateProjectDetails();
					break;

				case 5:
					deleteProject();

				default:
					System.out.println("\n" + selection + " is not a valid selection. Try again.");
					break;
				}
			} catch (Exception e) {
				System.out.println("\nError: " + e + " Try again.");
			}
		}

	}

// Methods for Delete and Update
	private void deleteProject() {
		listProjects();

		Integer projectId = getIntInput("Enter the ID of the Project to delete");
		projectService.deleteProject(projectId);
		System.out.println("Project " + projectId + " was deleted successfully.");

		if (Objects.nonNull(curProject) && curProject.getProjectId().equals(projectId)) {
		 curProject = null;
		}
	}

	private void updateProjectDetails() {
		if (Objects.isNull(curProject)) {
			System.out.println("\nPlease select a Project.");
			return;
		}

		String projectName = getStringInput("Enter the Project Name [" + curProject.getProjectName() + "}");

		BigDecimal estimatedHours = getDecimalInput(
				"Enter the Estimated Hours [" + curProject.getEstimatedHours() + "]");

		BigDecimal actualHours = getDecimalInput("Enter the Actual Hours [" + curProject.getActualHours() + "]");

		Integer difficulty = getIntInput("Enter Project Difficulty (1-5) [" + curProject.getDifficulty() + "]");

		String notes = getStringInput("Enter the Project Notes [" + curProject.getNotes() + "]");

		Project project = new Project();

		project.setProjectId(curProject.getProjectId());
		project.setProjectName(Objects.isNull(projectName) ? curProject.getProjectName() : projectName);

		project.setEstimatedHours(Objects.isNull(estimatedHours) ? curProject.getEstimatedHours() : estimatedHours);

		project.setActualHours(Objects.isNull(actualHours) ? curProject.getActualHours() : actualHours);
		project.setDifficulty(Objects.isNull(difficulty) ? curProject.getDifficulty() : difficulty);
		project.setNotes(Objects.isNull(notes) ? curProject.getNotes() : notes);

		projectService.modifyProjectDetails(project);

		curProject = projectService.fetchProjectById(curProject.getProjectId());
	}

	// List/Select/Create are used for Project Set Up

	private void listProjects() {
		List<Project> projects = projectService.fetchAllProjects();

		System.out.println("\nProjects: ");

		projects.forEach(project -> System.out.println(" " + project.getProjectId() + project.getProjectName()));
	}

	private void selectProjects() {
		listProjects();
		Integer projectId = getIntInput("Enter a Project ID to select a Project");
		curProject = null;
		curProject = projectService.fetchProjectById(projectId);
	}

	private void createProjects() {
		String projectName = getStringInput("Enter the Project Name");
		String notes = getStringInput("Enter Project Notes");
		BigDecimal estimatedHours = getDecimalInput("Enter Estimated Hours");
		BigDecimal actualHours = getDecimalInput("Enter Actual Hours");
		Integer difficulty = getIntInput("Enter Project Difficulty (1-5)");

		Project project = new Project();

		project.setProjectName(projectName);
		project.setNotes(notes);
		project.setEstimatedHours(estimatedHours);
		project.setActualHours(actualHours);
		project.setDifficulty(difficulty);

		Project dbProject = projectService.addProject(project);
		System.out.println("Project Creation Success: " + dbProject);

	}

	// User Input and Menu Navigation Pt1
	private BigDecimal getDecimalInput(String prompt) {
		String input = getStringInput(prompt);

		if (Objects.isNull(input)) {
			return null;
		}

		try {

			return new BigDecimal(input).setScale(2);
		} catch (NumberFormatException e) {
			throw new DbException(input + " is not a valid decimal number.");
		}
	}

	private boolean exitMenu() {
		System.out.println("\nExiting Menu, See Ya!");
		return true;
	}

	private int getUserSelection() {
		printOperations();

		Integer input = getIntInput("Enter a menu selection");

		return Objects.isNull(input) ? -1 : input;
	}

	private Integer getIntInput(String prompt) {
		String input = getStringInput(prompt);

		if (Objects.isNull(input)) {
			return null;
		}

		try {
			return Integer.parseInt(input);
		} catch (NumberFormatException e) {
			throw new DbException(input + " is not a valid number.");
		}
	}

	private String getStringInput(String prompt) {
		System.out.print(prompt + ": ");
		String line = scanner.nextLine();

		return line.isBlank() ? null : line.trim();
	}

//  User Input and Menu Navigation Pt2
	private void printOperations() {
		System.out.println();
		System.out.println("\nThese are the current options. Press the Enter key to quit:");

		operations.forEach(line -> System.out.println("   " + line));

		if (Objects.isNull(curProject)) {
			System.out.println("You are not working with a Project");
		} else {
			System.out.println("You are working with Project: " + curProject);
		}
	}

	private void addProjects() {

	}

	private void createTables() {
		projectService.createAndPopulateTables();
		System.out.println("\nTables created and populated!");
	}

	private int getOperation() {
		printOperations();
		Integer op = getIntInput("Enter an Operation Number (Enter to Quit)");

		return Objects.isNull(op) ? -1 : op;
	}
}// End of Class
