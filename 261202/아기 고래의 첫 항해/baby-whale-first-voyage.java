import java.io.*;
import java.util.*;

public class Main {
    static class Node implements Comparable<Node>{
        int x, y, t;

        Node(int x, int y, int t){
            this.x = x;
            this.y = y;
            this.t = t;
        }

        @Override
        public int compareTo(Node n){
            return this.t - n.t;
        }
    }
    static final int INF = 987654321;
    static int N, r, c, d, turn;
    static int[] dxOne = {0, -1, 1, 0};
    static int[] dyOne = {1, 0, 0, -1};
    static int[] dxTwo = {-1, 0, 0, 1};
    static int[] dyTwo = {0, -1, 1, 0};
    static int[] dxPq = {0, 1, 0, -1};
    static int[] dyPq = {-1, 0, 1, 0};
    static int[][] map;
    static PriorityQueue<Node> ans = new PriorityQueue<>();
    static boolean[][] visited;
    public static void main(String[] args) throws IOException{
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());

        N = Integer.parseInt(st.nextToken());
        r = Integer.parseInt(st.nextToken()) - 1;
        c = Integer.parseInt(st.nextToken()) - 1;
        d = Integer.parseInt(st.nextToken()) % 4;

        turn = 1;
        map = new int[N][N];
        visited = new boolean[N][N];
        ans.add(new Node(r, c, turn));
        visited[r][c] = true;

        for(int i = 0; i < N; i++){
            st = new StringTokenizer(br.readLine());
            for(int j = 0; j < N; j++){
                map[i][j] = Integer.parseInt(st.nextToken());
            }
        }

        while(true){
            turn++;
            boolean isMove = findNearby();
             if(!isMove) moveNearbySee();
            if(isEnd()) break;
        }

        while(!ans.isEmpty()){
            Node next = ans.poll();
            System.out.println(++next.x + " " + ++next.y);
        }
    }

    static boolean isEnd(){
        for(int i = 0; i < N; i++){
            for(int j = 0; j < N; j++){
                if(map[i][j] != 1 && !visited[i][j]) return false;
            }
        }

        return true;
    }

    static void moveNearbySee(){
        int[][] dist = new int[N][N];
        boolean[][] check = new boolean[N][N];

        for(int i = 0; i < N; i++) Arrays.fill(dist[i], INF);
        dist[r][c] = 0;

        Deque<Node> q = new ArrayDeque<>();
        q.add(new Node(r, c, turn));
        check[r][c] = true;

        while(!q.isEmpty()){
            Node next = q.poll();

            for(int i = 0; i < 4; i++){
                int nx = dxOne[i] + next.x;
                int ny = dyOne[i] + next.y;

                if(!isIn(nx, ny) || check[nx][ny] || map[nx][ny] == 1) continue;
                if(dist[nx][ny] > dist[next.x][next.y] + 1){
                    dist[nx][ny] = dist[next.x][next.y] + 1;
                    check[nx][ny] = true;
                    q.add(new Node(nx, ny, turn));
                }
            }
        }

        int minX = r, minY = c, min = INF;

        for(int i = 0; i < N; i++){
            for(int j = 0; j < N; j++){
                if(dist[i][j] == 0 || visited[i][j]) continue;
                if(dist[i][j] < min){
                    minX = i; minY = j; min = dist[i][j];
                }
            }
        }

        dist = new int[N][N];
        check = new boolean[N][N];
        min = INF;
        int dir = 0;
        for(int i = 0; i < N; i++) Arrays.fill(dist[i], INF);
        dist[r][c] = 0;

        q = new ArrayDeque<>();
        q.add(new Node(r, c, turn));
        check[r][c] = true;

        while(!q.isEmpty()){
            Node next = q.poll();

            for(int i = 0; i < 4; i++){
                int nx = dxPq[i] + next.x;
                int ny = dyPq[i] + next.y;

                if(!isIn(nx, ny) || check[nx][ny] || map[nx][ny] == 1) continue;
                if(dist[nx][ny] > dist[next.x][next.y] + 1){
                    dist[nx][ny] = dist[next.x][next.y] + 1;
                    check[nx][ny] = true;
                    q.add(new Node(nx, ny, turn));
                    if(nx == minX && ny == minY && min > dist[nx][ny]){
                        min = dist[nx][ny];
                        dir = i;
                    }
                }
            }
        }

        if(dir == 0) d = 3;
        else if(dir == 1) d = 2;
        else if(dir == 2) d = 0;
        else d = 1;

        r = minX; c = minY;
        ans.add(new Node(r, c, turn));
        visited[r][c] = true;
    }

    static boolean findNearby(){
        boolean isRevearse = d > 1 ? true : false;
        int[] dx = dxOne;
        int[] dy = dyOne;
        if(d == 1 || d == 2){
            dx = dxTwo;
            dy = dyTwo;
        }


        int i = isRevearse ? 4 : -1;
        for(int k = 0; k < 4; k++){
            if(isRevearse) i--;
            else i++;

            int nx = dx[i] + r;
            int ny = dy[i] + c;

            if(!isIn(nx, ny) || map[nx][ny] == 1 || visited[nx][ny]) continue;

            r = nx; c = ny;
            for(int j = 0; j < 4; j++){
                if(dxOne[j] == dx[i] && dyOne[j] == dy[i]) d = j;
            }
            ans.add(new Node(r, c, turn));
            visited[r][c] = true;

            return true;
        }

        return false;
    }

    static boolean isIn(int x, int y){
        return 0 <= x && x < N && 0 <= y && y < N;
    }

}
