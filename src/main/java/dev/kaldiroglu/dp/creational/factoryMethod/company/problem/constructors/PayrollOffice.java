package dev.kaldiroglu.dp.creational.factoryMethod.company.problem.constructors;

/**
 * A class that represents the payroll office in a company.
 * @author akin
 *
 */
public class PayrollOffice {

	public void paySalary(Employee employee) {
		String type = employee.getClass().getSimpleName();
		String name = employee.getName();
		String department = employee.getDepartment();
		double salary = employee.calculateSalary();
		
		System.out.println("Paying " + salary + " to " + type + " " + name + " in " + department);
	}
}
