package dev.kaldiroglu.dp.behavioral.iterator.orgchart.problem.callback;

import dev.kaldiroglu.dp.behavioral.iterator.orgchart.domain.Employee;

/**
 * The small company that stage three and the change report run on, built from
 * {@link CallbackDepartment}s.
 */
public final class SampleCompany {

    private SampleCompany() {
    }

    public static CallbackDepartment build(String salesHead) {
        return build(salesHead, "Can", "Elif");
    }

    public static CallbackDepartment build(String salesHead, String exporter, String supporter) {
        CallbackDepartment sales = new CallbackDepartment("Sales")
                .add(new Employee(salesHead, "head of sales"))
                .add(new Employee("Ali", "sales"))
                .add(new CallbackDepartment("Export").add(new Employee(exporter, "export")));
        CallbackDepartment operations = new CallbackDepartment("Operations")
                .add(new Employee("Mert", "head of operations"))
                .add(new CallbackDepartment("Support").add(new Employee(supporter, "support")));
        return new CallbackDepartment("Head office")
                .add(new Employee("Ayse", "CEO")).add(sales).add(operations);
    }
}
