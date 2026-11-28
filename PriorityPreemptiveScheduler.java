import java.util.ArrayList;
import java.util.List;

/**
 * Priority (Preemptive). The simulation moves the clock 1 ms at a time.
 * Every ms it picks the ready process with the lowest priority number, so a new process
 * with a strictly better priority takes the CPU automatically (that is the preemption).
 */
public class PriorityPreemptiveScheduler implements CpuScheduler {

    @Override
    public String getName() {
        return "Priority (Preemptive)";
    }

    @Override
    public boolean usesPriority() {
        return true;
    }

    @Override
    public CpuResult schedule(List<CpuProcess> input, int idleTime) {
        // Work on copies so the caller's list is not changed
        List<CpuProcess> procs = new ArrayList<>();
        for (CpuProcess p : input) {
            procs.add(new CpuProcess(p.pid, p.arrival, p.burst, p.priority));
        }

        int n = procs.size();
        int[] remaining = new int[n];            // burst time still left for each process
        for (int i = 0; i < n; i++) {
            remaining[i] = procs.get(i).burst;
        }

        CpuResult result = new CpuResult(procs);
        int time = 0;
        int done = 0;
        int cpuFreeAt = 0;                       // the CPU is idle until this time (idle time after a finish)

        while (done < n) {
            int chosen = -1;
            if (time >= cpuFreeAt) {
                for (int i = 0; i < n; i++) {
                    CpuProcess p = procs.get(i);
                    if (remaining[i] > 0 && p.arrival <= time) {
                        if (chosen == -1
                                || p.priority < procs.get(chosen).priority
                                || (p.priority == procs.get(chosen).priority
                                    && p.arrival < procs.get(chosen).arrival)) {
                            chosen = i;
                        }
                    }
                }
            }

            
            if (chosen == -1) {
                result.addSegment(CpuResult.IDLE, time, time + 1);
            } else {
                result.addSegment(procs.get(chosen).pid, time, time + 1);
                remaining[chosen]--;
                if (remaining[chosen] == 0) {
                    procs.get(chosen).completion = time + 1;
                    done++;
                    cpuFreeAt = time + 1 + idleTime;  
                }
            }
            time++;
        }
        return result;
    }
}
