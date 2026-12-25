package hospital.report;

import hospital.model.Patient;
import hospital.model.TreatmentStatus;
import hospital.model.UrgencyLevel;
import hospital.simulation.PatientRecord;
import hospital.simulation.SimulationResult;
import hospital.simulation.StrategyComparison;
import hospital.simulation.WaitingStatistics;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;

/** Formats patients and simulation results as console tables. It contains no simulation logic. */
public class ReportPrinter {
    private final PrintStream out;

    public ReportPrinter(PrintStream out) {
        this.out = out;
    }

    public void title(String text) {
        line("");
        line("=== " + text + " ===");
    }

    public void line(String text) {
        out.println(text);
    }

    /** Formats with a fixed locale, so decimals look the same on every computer. */
    private void row(String format, Object... values) {
        out.println(String.format(Locale.ROOT, format, values));
    }

    public void patients(List<Patient> patients) {
        if (patients.isEmpty()) {
            line("No patients to show.");
            return;
        }
        row("%-6s %-24s %-16s %8s  %-12s %8s", "ID", "Name", "Urgency", "Arrival", "Status", "Wait");
        for (Patient p : patients) {
            row("%-6d %-24s %-16s %8d  %-12s %8d", p.getId(), p.getName(), p.getUrgency(),
                    p.getArrivalTime(), p.getStatus(), p.getWaitingTime());
        }
        line("Total: " + patients.size() + " patient(s). Times are in minutes.");
    }

    public void patientDetails(Patient p) {
        row("Patient ID      : %d", p.getId());
        row("Name            : %s", p.getName());
        row("Urgency level   : %s", p.getUrgency());
        row("Arrival time    : minute %d", p.getArrivalTime());
        row("Treatment status: %s", p.getStatus());
        row("Waiting time    : %d minutes", p.getWaitingTime());
        row("Treatment length: %d minutes", p.getUrgency().getTreatmentMinutes());
    }

    public void records(List<PatientRecord> records) {
        if (records.isEmpty()) {
            line("No patients to show.");
            return;
        }
        row("%-6s %-24s %-16s %8s %8s %8s %8s", "ID", "Name", "Urgency", "Arrival", "Start", "Finish", "Wait");
        for (PatientRecord r : records) {
            row("%-6d %-24s %-16s %8d %8s %8s %8d", r.getPatientId(), r.getPatientName(), r.getUrgency(),
                    r.getArrivalTime(), time(r.getStartTime()), time(r.getFinishTime()), r.getWaitingTime());
        }
        line("Total: " + records.size() + " patient(s). Times are in minutes.");
    }

    private static String time(int minute) {
        return minute == PatientRecord.NOT_STARTED ? "-" : Integer.toString(minute);
    }

    public void summary(SimulationResult result) {
        row("Strategy               : %s", result.getStrategy());
        row("Doctors                : %d", result.getDoctors());
        row("Total simulation time  : %d minutes", result.getEndTime());
        for (TreatmentStatus status : TreatmentStatus.values()) {
            row("%-23s: %d", status, result.withStatus(status).size());
        }
        row("Average waiting time   : %.2f minutes", result.getOverall().getAverage());
        row("Maximum waiting time   : %d minutes", result.getOverall().getMaximum());
    }

    public void urgencyStatistics(SimulationResult result) {
        row("%-16s %9s %12s %12s", "Urgency", "Patients", "Avg wait", "Max wait");
        for (UrgencyLevel level : UrgencyLevel.values()) {
            statisticsRow(level.toString(), result.getStatistics(level));
        }
        statisticsRow("Overall", result.getOverall());
    }

    private void statisticsRow(String label, WaitingStatistics s) {
        row("%-16s %9d %12.2f %12d", label, s.getCount(), s.getAverage(), s.getMaximum());
    }

    public void comparison(StrategyComparison comparison) {
        SimulationResult priority = comparison.getPriority();
        SimulationResult fifo = comparison.getFifo();
        row("Same %d patients, %d doctor(s), same treatment times.", priority.getRecords().size(), priority.getDoctors());
        line("");
        row("%-16s %8s | %10s %10s | %10s %10s", "Waiting time", "Patients", "PQ avg", "FIFO avg", "PQ max", "FIFO max");
        for (UrgencyLevel level : UrgencyLevel.values()) {
            comparisonRow(level.toString(), priority.getStatistics(level), fifo.getStatistics(level));
        }
        comparisonRow("Overall", priority.getOverall(), fifo.getOverall());
        line("");
        row("%-24s %14s %14s", "", priority.getStrategy(), fifo.getStrategy());
        row("%-24s %14d %14d", "Treated patients", priority.withStatus(TreatmentStatus.TREATED).size(),
                fifo.withStatus(TreatmentStatus.TREATED).size());
        row("%-24s %14d %14d", "Total simulation time", priority.getEndTime(), fifo.getEndTime());
        line("");
        conclusion(priority, fifo);
    }

    private void comparisonRow(String label, WaitingStatistics priority, WaitingStatistics fifo) {
        row("%-16s %8d | %10.2f %10.2f | %10d %10d", label, priority.getCount(), priority.getAverage(),
                fifo.getAverage(), priority.getMaximum(), fifo.getMaximum());
    }

    /** States only what the numbers of this run show. */
    private void conclusion(SimulationResult priority, SimulationResult fifo) {
        for (UrgencyLevel level : UrgencyLevel.values()) {
            if (priority.getStatistics(level).getCount() == 0) {
                continue;
            }
            double difference = fifo.getStatistics(level).getAverage() - priority.getStatistics(level).getAverage();
            if (Math.abs(difference) < 0.005) {
                row("%-16s: same average wait with both strategies.", level);
            } else {
                row("%-16s: %.2f minutes %s on average with the Priority Queue.", level,
                        Math.abs(difference), difference > 0 ? "shorter" : "longer");
            }
        }
    }

    /** Waiting time of every critical patient under both strategies. */
    public void criticalPatients(StrategyComparison comparison) {
        List<PatientRecord> critical = comparison.getPriority().criticalPatients();
        if (critical.isEmpty()) {
            line("There are no critical patients in this dataset.");
            return;
        }
        row("%-6s %-24s %8s %9s %9s", "ID", "Name", "Arrival", "PQ wait", "FIFO wait");
        for (PatientRecord p : critical) {
            for (PatientRecord f : comparison.getFifo().criticalPatients()) {
                if (f.getPatientId() == p.getPatientId()) {
                    row("%-6d %-24s %8d %9d %9d", p.getPatientId(), p.getPatientName(), p.getArrivalTime(),
                            p.getWaitingTime(), f.getWaitingTime());
                }
            }
        }
    }
}
