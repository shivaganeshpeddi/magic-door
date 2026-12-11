import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.StringTokenizer;

public class Main {

    static class Edge {
        int to, doorIdx, cost, reqKey;

        Edge(int to, int doorIdx, int cost, int reqKey) {
            this.to = to;
            this.doorIdx = doorIdx;
            this.cost = cost;
            this.reqKey = reqKey;
        }
    }

    static class State implements Comparable<State> {
        int room, keys, unlocked, disabled, cost;

        State(int room, int keys, int unlocked, int disabled, int cost) {
            this.room = room;
            this.keys = keys;
            this.unlocked = unlocked;
            this.disabled = disabled;
            this.cost = cost;
        }

        @Override
        public int compareTo(State other) {
            return Integer.compare(this.cost, other.cost);
        }
    }

    static BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;

    static String next() throws Exception {
        while (st == null || !st.hasMoreTokens()) {
            String line = br.readLine();
            if (line == null) {
                return null;
            }
            st = new StringTokenizer(line);
        }
        return st.nextToken();
    }

    static int nextInt() throws Exception {
        return Integer.parseInt(next());
    }

    static long encodeState(int room, int keys, int unlocked, int disabled) {
        return ((long) room << 48)
             | ((long) (keys & 0xFF) << 40)
             | ((long) (unlocked & 0xFFFFF) << 20)
             | ((long) (disabled & 0xFFFFF));
    }

    public static void main(String[] args) throws Exception {
        String first = next();
        if (first == null) {
            return;
        }
        int N = Integer.parseInt(first);
        int M = nextInt();
        int S = nextInt();
        int D = nextInt();
        int E = nextInt();
        int K = nextInt();
        int P = nextInt();

        List<List<Edge>> adj = new ArrayList<>(N + 1);
        for (int i = 0; i <= N; i++) {
            adj.add(new ArrayList<>());
        }

        for (int i = 0; i < M; i++) {
            int u = nextInt();
            int v = nextInt();
            int c = nextInt();
            int r = nextInt();
            adj.get(u).add(new Edge(v, i, c, r));
            adj.get(v).add(new Edge(u, i, c, r));
        }

        int[] roomKeys = new int[N + 1];
        for (int i = 0; i < K; i++) {
            int keyRoom = nextInt();
            roomKeys[keyRoom] |= (1 << i);
        }

        int[] roomUnlockDoors = new int[N + 1];
        int[] roomDisableDoors = new int[N + 1];
        for (int i = 0; i < P; i++) {
            int swRoom = nextInt();
            int L = nextInt();
            for (int j = 0; j < L; j++) {
                int doorNum = nextInt();
                roomUnlockDoors[swRoom] |= (1 << (doorNum - 1));
            }
            int B = nextInt();
            for (int j = 0; j < B; j++) {
                int doorNum = nextInt();
                roomDisableDoors[swRoom] |= (1 << (doorNum - 1));
            }
        }

        if (S == D) {
            System.out.print(0);
            return;
        }

        int initKeys = roomKeys[S];
        int initUnlocked = roomUnlockDoors[S];
        int initDisabled = roomDisableDoors[S];

        Map<Long, Integer> dist = new HashMap<>();
        PriorityQueue<State> pq = new PriorityQueue<>();

        long initStateKey = encodeState(S, initKeys, initUnlocked, initDisabled);
        dist.put(initStateKey, 0);
        pq.offer(new State(S, initKeys, initUnlocked, initDisabled, 0));

        while (!pq.isEmpty()) {
            State curr = pq.poll();
            long currStateKey = encodeState(curr.room, curr.keys, curr.unlocked, curr.disabled);

            if (curr.cost > dist.getOrDefault(currStateKey, Integer.MAX_VALUE)) {
                continue;
            }

            if (curr.room == D) {
                System.out.print(curr.cost);
                return;
            }

            for (Edge e : adj.get(curr.room)) {
                int nextCost = curr.cost + e.cost;
                if (nextCost > E) {
                    continue;
                }
                if ((curr.disabled & (1 << e.doorIdx)) != 0) {
                    continue;
                }

                int nextKeys = curr.keys;
                int nextUnlocked = curr.unlocked;

                if (e.reqKey > 0 && (curr.unlocked & (1 << e.doorIdx)) == 0) {
                    int keyBit = 1 << (e.reqKey - 1);
                    if ((curr.keys & keyBit) == 0) {
                        continue;
                    }
                    nextKeys = curr.keys & ~keyBit;
                    nextUnlocked = curr.unlocked | (1 << e.doorIdx);
                }

                // Entering room e.to: picking up keys / turning switches is idempotent via bitwise OR
                nextKeys |= roomKeys[e.to];
                nextUnlocked |= roomUnlockDoors[e.to];
                int nextDisabled = curr.disabled | roomDisableDoors[e.to];

                long nextStateKey = encodeState(e.to, nextKeys, nextUnlocked, nextDisabled);
                if (nextCost < dist.getOrDefault(nextStateKey, Integer.MAX_VALUE)) {
                    dist.put(nextStateKey, nextCost);
                    pq.offer(new State(e.to, nextKeys, nextUnlocked, nextDisabled, nextCost));
                }
            }
        }

        System.out.print(-1);
    }
}
