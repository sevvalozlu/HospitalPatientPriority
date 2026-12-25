# Hospital Patient Priority Management System

A console application in Java that simulates a hospital emergency department. It treats the same
patients with two strategies and compares the waiting times:

- **Priority Queue**: the most urgent patient is treated first.
- **FIFO Queue**: patients are treated in order of arrival.

GitHub repository: <https://github.com/sevvalozlu/HospitalPatientPriority>

## Objectives

- Register, generate, search and report on patients with five urgency levels.
- Treat patients by urgency, and by arrival time when the urgency is equal.
- Show with measurements what each strategy means for patients and for execution time.
- Apply heaps, queues, hash tables, comparators and sorting to a realistic problem.

## Technologies and libraries

| Item | Use |
|------|-----|
| Java 11 or newer | Programming language (built with `--release 11`, tested on Java 11 and 21) |
| Princeton algs4 | `MinPQ`, `MaxPQ`, `Queue`, `SeparateChainingHashST` |
| JUnit 5 (console 1.10.2) | Automated tests |
| IntelliJ IDEA | IDE; project files are included |

## Installation

1. Install a JDK, version 11 or newer. Check it with `java -version`.
2. Unzip the project. Both libraries are already in `lib/`, so nothing else is needed.

## IntelliJ IDEA setup

1. Choose **File > Open** and select the `HospitalPatientPriority` folder.
2. If IntelliJ asks for a JDK, choose version 11 or newer (**File > Project Structure > Project > SDK**).
3. Select the **Main** run configuration and press Run, or open `src/hospital/Main.java` and run it.
4. To run the tests, right-click the `test` folder and choose **Run 'All Tests'**.

If the source folders are not recognised, right-click `src` and choose **Mark Directory as > Sources
Root**, then mark `test` as **Test Sources Root**.

## Princeton algs4 setup

`lib/algs4.jar` is already linked to the project. It was compiled without changes from the authors'
repository, <https://github.com/kevin-wayne/algs4> (commit `7bb62c3`), and is licensed under GPLv3
(`lib/algs4-LICENSE.txt`). To use the jar from <https://algs4.cs.princeton.edu/code/> instead, replace
the file and keep the name. To link it by hand, open **File > Project Structure > Modules >
Dependencies**, press **+**, choose **JARs or Directories** and select `lib/algs4.jar`.

The textbook's `HashST` is published in algs4 as `SeparateChainingHashST`; this project uses that class.

## Compile and run

macOS and Linux:

```
sh scripts/build.sh
sh scripts/run.sh
```

Windows:

```
scripts\build.bat
scripts\run.bat
```

## Project structure

```
HospitalPatientPriority/
|-- README.md
|-- HospitalPatientPriority.iml, .idea/    IntelliJ IDEA project files
|-- data/patients.csv                      Dataset with 120 patients
|-- lib/                                   algs4 and JUnit
|-- scripts/                               build, run and test scripts
|-- src/hospital/
|   |-- Main.java
|   |-- model/                             Patients, levels, statuses, ordering
|   |-- structures/                        Own heap and own sort
|   |-- data/                              Registry, generator, CSV files
|   |-- simulation/                        Strategies, simulator, results
|   |-- report/                            Console tables
|   |-- ui/                                Menu and input
|   `-- benchmark/                         Execution time measurements
|-- test/hospital/                         JUnit tests
`-- docs/
    |-- Technical_Report.docx, .pdf
    |-- uml/                               Class diagram (PNG and PlantUML source)
    |-- charts/                            Charts used in the report
    |-- screenshots/                       Terminal screenshots of real runs
    `-- evidence/                          Real console output, test and benchmark results
```

## Classes

| Class | Responsibility |
|-------|----------------|
| `Main` | Starts the application |
| `model.Patient` | Patient data and its validation |
| `model.UrgencyLevel` | Levels 1 to 5 and their treatment time |
| `model.TreatmentStatus` | Not arrived, waiting, in treatment, treated |
| `model.PatientUrgencyComparator` | Urgency, then arrival time, then ID |
| `model.PatientArrivalComparator` | Arrival time, then ID |
| `model.InvalidPatientException` | Reports invalid patient data |
| `structures.BinaryMinHeap` | Own binary min heap; finds the next free doctor |
| `structures.MergeSort` | Own stable merge sort; orders arrivals, lists and the treated report |
| `data.PatientRegistry` | Patients in a hash table, keyed by ID |
| `data.PatientDataGenerator` | Reproducible random patients |
| `data.PatientCsvFile` | Loads and saves datasets |
| `simulation.HospitalSystem` | Current patients and latest results |
| `simulation.HospitalSimulator` | Runs a complete simulation, or up to a chosen minute |
| `simulation.SimulationRun` | One simulation in progress; treats one patient per step and logs treated patients in a `Queue` |
| `simulation.Strategy` | Priority or FIFO |
| `simulation.WaitingLine` | Interface shared by both queues |
| `simulation.PriorityWaitingLine` | Uses Princeton's `MinPQ` |
| `simulation.FifoWaitingLine` | Uses Princeton's `Queue` |
| `simulation.PatientRecord` | Immutable outcome for one patient |
| `simulation.WaitingStatistics` | Count, average and maximum |
| `simulation.SimulationResult` | Outcome of one run; longest waits with `MaxPQ` |
| `simulation.StrategyComparison` | Both strategies on the same patients |
| `report.ReportPrinter` | Formats tables |
| `ui.ConsoleMenu` | Main menu |
| `ui.InputReader` | Validated console input |
| `benchmark.PerformanceBenchmark` | Measures execution times |

All classes above were written for this project; only `lib/` contains library code. The code, tests and
documents were written with the AI assistant Claude (Anthropic).

## Dataset generation

Menu option 2 generates patients in memory; option 19 saves them. To recreate the supplied file, build
the project and run (use `;` instead of `:` on Windows):

```
java -cp out/production:lib/algs4.jar hospital.data.PatientDataGenerator data/patients.csv 120 2026
```

The arguments are file, number of patients and random seed. The same seed always gives the same patients.

## Tests

```
sh scripts/build.sh
sh scripts/test.sh
```

On Windows use `scripts\build.bat` and `scripts\test.bat`. Run from the project folder, because one test
reads `data/patients.csv`. The latest output is in `docs/evidence/test-results.txt`: 44 tests, all passed.

## Example menu usage

1. `20`, then Enter: load the supplied dataset.
2. `6`, Enter, then `200`: treat patients by priority and stop at minute 200.
3. `8` and `14`: see who is still waiting. `11` shows how many patients have each status.
4. `6`, Enter, Enter: treat everyone. Then `13`, `15`, `16` and `18` show the reports.
   Option 13 can list the patients in order of treatment or by waiting time.
5. `17`, Enter: compare both strategies.
6. `22`, Enter: treat only the next patient, by priority. Repeat `22` for the one after that, and use `8`
   to see the waiting list in between. Patients registered with `1` in between join the same run.

Treatment takes 30, 25, 20, 15 and 10 minutes for levels 1 to 5, and there are 2 doctors unless you
enter another number. Changing the patients clears the earlier results, except when a patient is
registered between two uses of option 22.

## Example output

Option 17 with the supplied dataset:

```
Same 120 patients, 2 doctor(s), same treatment times.

Waiting time     Patients |     PQ avg   FIFO avg |     PQ max   FIFO max
1 - Critical            9 |       8.67      69.44 |         20        115
2 - Very urgent        12 |       9.67      77.83 |         18        125
3 - Urgent             40 |      12.25      74.00 |         56        133
4 - Standard           33 |      85.61      80.12 |        271        125
5 - Non-urgent         26 |     399.92      78.65 |        732        129
Overall               120 |     115.89      76.73 |        732        133

                         Priority Queue     FIFO Queue
Treated patients                    120            120
Total simulation time              1086           1089

1 - Critical    : 60.78 minutes shorter on average with the Priority Queue.
2 - Very urgent : 68.17 minutes shorter on average with the Priority Queue.
3 - Urgent      : 61.75 minutes shorter on average with the Priority Queue.
4 - Standard    : 5.48 minutes longer on average with the Priority Queue.
5 - Non-urgent  : 321.27 minutes longer on average with the Priority Queue.
```
