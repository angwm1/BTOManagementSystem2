package edu.ntu.bto.control;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import edu.ntu.bto.model.Applicant;
import edu.ntu.bto.model.Application;
import edu.ntu.bto.model.HDBOfficer;
import edu.ntu.bto.model.Project;
import edu.ntu.bto.model.Registration;

class BookingRulesTest {
	private final List<Project> projects = new ArrayList<>();
	private final List<Application> applications = new ArrayList<>();
	private final List<Registration> registrations = new ArrayList<>();
	private final ApplicationControl applicationControl = new ApplicationControl(applications);
	private final ManagerControl managerControl = new ManagerControl(projects, applications, registrations);
	private final OfficerControl officerControl = new OfficerControl(registrations);
	private Project project;
	private HDBOfficer officer;

	@BeforeEach
	void setUp() {
		project = project("Acacia Breeze", 1);
		projects.add(project);
		officer = new HDBOfficer("T2109876H", 36, "Single");
		officerControl.registerToProject(officer, project);
		managerControl.approveOfficer(officer.getRegistrations().get(0));
	}

	private static Project project(String name, int officerSlots) {
		return new Project(name, "Yishun", "2-Room", 1, 350000, "3-Room", 1, 450000, "2026-01-01", "2026-03-01",
				"Jessica", officerSlots, "");
	}

	private Application apply(String nric, String flatType) {
		Applicant applicant = new Applicant(nric, 30, "Married");
		assertTrue(applicationControl.apply(applicant, project, flatType));
		return applicant.getApplication();
	}

	private Application booked(String nric) {
		Application app = apply(nric, "3-Room");
		managerControl.approveApplication(app);
		applicationControl.bookFlat(officer, app.getApplicant(), "3-Room");
		assertEquals(Application.Status.BOOKED, app.getStatus());
		return app;
	}

	@ParameterizedTest
	@CsvSource({ "Single,35,2-Room,true", "Single,34,2-Room,false", "Single,35,3-Room,false", "Married,21,2-Room,true",
			"Married,21,3-Room,true", "Married,20,3-Room,false" })
	void eligibilityDependsOnMaritalStatusAgeAndFlatType(String status, int age, String flatType, boolean allowed) {
		assertEquals(allowed, applicationControl.apply(new Applicant("S1234567A", age, status), project, flatType));
	}

	@Test
	void hiddenProjectsRejectApplications() {
		project.toggleVisibility();
		assertFalse(applicationControl.apply(new Applicant("S1234567A", 30, "Married"), project, "3-Room"));
	}

	@Test
	void approvalsNeverExceedUnits() {
		Application first = apply("S1234567A", "3-Room");
		Application second = apply("S1234567B", "3-Room");
		managerControl.approveApplication(first);
		managerControl.approveApplication(second);
		assertEquals(Application.Status.SUCCESSFUL, first.getStatus());
		assertEquals(Application.Status.UNSUCCESSFUL, second.getStatus());
	}

	@Test
	void bookingTakesOneUnit() {
		booked("S1234567A");
		assertEquals(0, project.getUnits("3-Room"));
		assertEquals(1, project.getUnits("2-Room"));
	}

	@Test
	void bookingAnotherFlatTypeIsRefusedAndKeepsTheApproval() {
		Application app = apply("S1234567A", "3-Room");
		managerControl.approveApplication(app);
		applicationControl.bookFlat(officer, app.getApplicant(), "2-Room");
		assertEquals(Application.Status.SUCCESSFUL, app.getStatus());
		assertEquals(1, project.getUnits("2-Room"));
	}

	@Test
	void onlyAnOfficerHandlingTheProjectCanBook() {
		Application app = apply("S1234567A", "3-Room");
		managerControl.approveApplication(app);
		applicationControl.bookFlat(new HDBOfficer("T1234567J", 29, "Married"), app.getApplicant(), "3-Room");
		assertEquals(Application.Status.SUCCESSFUL, app.getStatus());
	}

	@Test
	void withdrawalWaitsForTheManagerThenReturnsTheUnit() {
		Application app = booked("S1234567A");
		applicationControl.withdraw(app.getApplicant());
		assertEquals(Application.Status.BOOKED, app.getStatus());
		managerControl.approveWithdrawal(app);
		managerControl.approveWithdrawal(app);
		assertEquals(Application.Status.UNSUCCESSFUL, app.getStatus());
		assertEquals(1, project.getUnits("3-Room"));
	}

	@Test
	void rejectedWithdrawalKeepsTheBooking() {
		Application app = booked("S1234567A");
		applicationControl.withdraw(app.getApplicant());
		managerControl.rejectWithdrawal(app);
		assertEquals(Application.Status.BOOKED, app.getStatus());
		assertFalse(app.isWithdrawalRequested());
	}

	@Test
	void officerApprovalsNeverExceedSlots() {
		HDBOfficer second = new HDBOfficer("T1234567J", 29, "Married");
		officerControl.registerToProject(second, project);
		managerControl.approveOfficer(second.getRegistrations().get(0));
		assertEquals(Registration.Status.PENDING, second.getRegistrations().get(0).getStatus());
		assertEquals(0, project.getOfficerSlot());
	}

	@Test
	void officerCannotApplyForAProjectTheyHandle() {
		assertFalse(applicationControl.apply(officer, project, "2-Room"));
	}

	@Test
	void officerCannotApplyWhileTheirRegistrationIsWaiting() {
		HDBOfficer waiting = new HDBOfficer("T1234567J", 36, "Single");
		officerControl.registerToProject(waiting, project);
		assertFalse(applicationControl.apply(waiting, project, "2-Room"));
	}

	@Test
	void officerCannotBookTheirOwnFlat() {
		Application own = new Application(officer, project, "2-Room");
		own.setStatus(Application.Status.SUCCESSFUL);
		officer.setApplication(own);
		applicationControl.bookFlat(officer, officer, "2-Room");
		assertEquals(Application.Status.SUCCESSFUL, own.getStatus());
	}

	@Test
	void editingAProjectKeepsItsApplicationsAndVisibility() {
		Application app = apply("S1234567A", "3-Room");
		project.toggleVisibility();
		managerControl.editProject(project, "Acacia Breeze", "Bishan", "2-Room", 1, 350000, "3-Room", 1, 450000,
				"2026-01-01", "2026-03-01", "Jessica", 0, "");
		assertSame(projects.get(0), app.getProject());
		assertEquals("Bishan", app.getProject().getNeighborhood());
		assertFalse(project.isVisible());
	}
}
