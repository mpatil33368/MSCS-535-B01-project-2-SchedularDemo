package com.example.scheduler;

import java.io.*;
import java.util.*;

public class SchedulerDemo {
    static class Process {
        int pid, arrival, burst, remaining, priority;
        Process(int pid, int arrival, int burst, int priority) {
            this.pid = pid; this.arrival = arrival; this.burst = burst; this.remaining = burst; this.priority = priority;
        }
        Process copy() { return new Process(pid, arrival, burst, priority); }
    }

    public static void main(String[] args) throws Exception {
        List<Process> processes = new ArrayList<>();
        processes.add(new Process(1, 0, 5, 2));
        processes.add(new Process(2, 1, 3, 1));
        processes.add(new Process(3, 2, 8, 3));
        processes.add(new Process(4, 3, 6, 2));

        new File("scheduler_outputs").mkdirs();
        simulateRoundRobin(processes, 2, "scheduler_outputs/rr_trace.txt");
        simulatePreemptivePriority(processes, "scheduler_outputs/priority_trace.txt");
        System.out.println("Simulation complete. Check scheduler_outputs folder.");
    }

    static void simulateRoundRobin(List<Process> list, int quantum, String traceFile) throws IOException {
        List<Process> procs = new ArrayList<>();
        for (Process p : list) procs.add(p.copy());
        procs.sort(Comparator.comparingInt(p -> p.arrival));
        Queue<Process> q = new LinkedList<>();
        int time = 0, i = 0;
        List<String> trace = new ArrayList<>();
        while (!procs.isEmpty() || !q.isEmpty()) {
            while (i < procs.size() && procs.get(i).arrival <= time) q.add(procs.remove(i));
            if (q.isEmpty()) { time++; continue; }
            Process cur = q.poll();
            int run = Math.min(cur.remaining, quantum);
            time += run;
            cur.remaining -= run;
            trace.add("time " + time + ": P" + cur.pid + " ran " + run + " units");
            if (cur.remaining > 0) q.add(cur);
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(traceFile))) {
            for (String s : trace) bw.write(s + "\n");
        }
    }

    static void simulatePreemptivePriority(List<Process> list, String traceFile) throws IOException {
        List<Process> procs = new ArrayList<>();
        for (Process p : list) procs.add(p.copy());
        procs.sort(Comparator.comparingInt(p -> p.arrival));
        PriorityQueue<Process> pq = new PriorityQueue<>((a,b)->b.priority-a.priority);
        int time = 0, i = 0;
        List<String> trace = new ArrayList<>();
        while (!procs.isEmpty() || !pq.isEmpty()) {
            while (i < procs.size() && procs.get(i).arrival <= time) pq.add(procs.remove(i));
            if (pq.isEmpty()) { time++; continue; }
            Process cur = pq.poll();
            cur.remaining--;
            time++;
            trace.add("time " + time + ": P" + cur.pid + " ran 1 unit (pr=" + cur.priority + ")");
            if (cur.remaining > 0) pq.add(cur);
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(traceFile))) {
            for (String s : trace) bw.write(s + "\n");
        }
    }
}
