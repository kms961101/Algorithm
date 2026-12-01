import java.io.*;
import java.util.*;

public class Main {
    static class Node{
        int x, y;
        int val; // 거북이 : 종료시간, 화산 : 압력
        int maxPress;
        boolean isAlive;

        Node(int x, int y){
            this.x = x;
            this.y = y;
            this.val = 0;
            this.isAlive = true;
        }

        Node(int x, int y, int maxPress){
            this.x = x;
            this.y = y;
            this.val = 0;
            this.maxPress = maxPress;
            this.isAlive = false;
        }


    }
    static final int INF = 987654321;
    static int N, M, K;
    static int[][] map, fire;
    static ArrayList<Node> turtles = new ArrayList<>();
    static ArrayList<Node> volcanos = new ArrayList<>();
    static int[] dx = {0, 1, 0, -1};
    static int[] dy = {1, 0, -1, 0};
    public static void main(String[] args) throws IOException{
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());

        N = Integer.parseInt(st.nextToken());
        M = Integer.parseInt(st.nextToken());
        K = Integer.parseInt(st.nextToken());

        map = new int[N][N];
        fire = new int[N][N];

        for(int i = 0; i < N; i++){
            st = new StringTokenizer(br.readLine());
            for(int j = 0; j < N; j++){
                map[i][j] = Integer.parseInt(st.nextToken());
            }
        }

        for(int i = 0; i < M; i++){
            st = new StringTokenizer(br.readLine());
            int x = Integer.parseInt(st.nextToken());
            int y = Integer.parseInt(st.nextToken());
            turtles.add(new Node(x, y));
            map[x][y] = -1;
        }

        for(int i = 0; i < K; i++){
            st = new StringTokenizer(br.readLine());
            int x = Integer.parseInt(st.nextToken());
            int y = Integer.parseInt(st.nextToken());
            int maxPress = Integer.parseInt(st.nextToken());
            volcanos.add(new Node(x, y, maxPress));
        }

        for(int t = 1; t <= 100; t++){
            // 1. 완료 됬는지 체크
            //if(isEnd()) break;

            // 1. 이동
            move(t);

            // 2. 압력 증가
            addPress();

            // 3. 분출
            press();

            // 4. 초기화
            clear();
        }

        for(int i = 0; i < turtles.size(); i++){
            System.out.println(turtles.get(i).val == 0? -1 : turtles.get(i).val);
        }
    }

    static void addPress(){
        for(int i = 0; i < volcanos.size(); i++){
            volcanos.get(i).val += 10;
        }
    }


    static void clear(){
        for(int i = 0; i < volcanos.size(); i++){
            Node volcano = volcanos.get(i);

            if(volcano.isAlive){
                volcano.isAlive = false;
                volcano.val = 0;
            }
        }
    }

    static void press(){
        int[][] pressMap = new int[N][N];
        boolean isPressed = false;

        // 1. 열기 전파
        for(int i = 0; i < volcanos.size(); i++){
            Node volcano = volcanos.get(i);
            // 분출 했거나, 임계치가 되지 않으면 패스
            if(volcano.isAlive || volcano.val < volcano.maxPress) continue;
            // 분출 표시
            volcano.isAlive = true;
            isPressed = true;

            for(int j = 0; j < 4; j++){
                int fire = volcano.maxPress / 2;
                boolean isEnd = true;
                int nx = volcano.x + dx[j];
                int ny = volcano.y + dy[j];
                while(true){
                    if(!isIn(nx, ny) || map[nx][ny] == 1 || fire <= 0) break;
                    pressMap[nx][ny] += fire;
                    fire /= 2;

                    nx += dx[j];
                    ny += dy[j];
                }
            }
        }

        // 2. 연쇄 반응

        while(isPressed){
            isPressed = false;

            for(int i = 0; i < volcanos.size(); i++){
                Node volcano = volcanos.get(i);
                // 분출 했거나, 임계치가 되지 않으면 패스
                if(volcano.isAlive || volcano.val + pressMap[volcano.x][volcano.y] < volcano.maxPress) continue;

                volcano.isAlive = true;
                isPressed = true;

                for(int j = 0; j < 4; j++){
                    int fire = volcano.maxPress / 2;
                    boolean isEnd = true;
                    int nx = volcano.x + dx[j];
                    int ny = volcano.y + dy[j];
                    while(true){
                        if(!isIn(nx, ny) || map[nx][ny] == 1 || fire <= 0) break;
                        pressMap[nx][ny] += fire;
                        fire /= 2;

                        nx += dx[j];
                        ny += dy[j];
                    }
                }
            }
        }

        int[][] fire = new int[N][N];

        for(int i = 0; i < volcanos.size(); i++){
            Node volcano = volcanos.get(i);
            if(volcano.isAlive) fire[volcano.x][volcano.y] = volcano.val;
            //pressMap[volcano.x][volcano.y] += volcano.val;
        }

        // 3. 화석화
        for(int i = 0; i < turtles.size(); i++){
            Node turtle = turtles.get(i);

            if(pressMap[turtle.x][turtle.y] + fire[turtle.x][turtle.y] >= 20){
                turtle.isAlive = false;
                map[turtle.x][turtle.y] = -2;
            }
        }

    }

    static boolean isEnd(){
        boolean flag = true;
        for(int i = 0; i < turtles.size(); i++){
            if(turtles.get(i).val != 0) flag = false;
        }
        return flag;
    }

    static void move(int time){
        for(int i = 0; i < turtles.size(); i++){
            Node turtle = turtles.get(i);
            // 화석이거나, 도착했으면 종료
            if(!turtle.isAlive || turtle.val != 0) continue;

            Queue<Node> q = new LinkedList<>();
            boolean[][] visited = new boolean[N][N];
            q.add(new Node(N - 1, N - 1));

            int[][] dist = new int[N][N];
            for(int j = 0; j < N; j++) Arrays.fill(dist[j], INF);
            dist[N - 1][N - 1] = 0;

            while(!q.isEmpty()){
                Node next = q.poll();

                for(int j = 0; j < 4; j++){
                    int nx = next.x + dx[j];
                    int ny = next.y + dy[j];
                    if(!isIn(nx, ny) || visited[nx][ny]) continue;
                    if(!(nx == turtle.x && ny == turtle.y) && map[nx][ny] != 0) continue;
                    if(dist[nx][ny] < dist[next.x][next.y] + 1 || visited[nx][ny]) continue;
                    visited[nx][ny] = true;
                    dist[nx][ny] = dist[next.x][next.y] + 1;
                    q.add(new Node(nx, ny));
                }
            }

            if(dist[turtle.x][turtle.y] == INF) continue;

            int nextX = turtle.x, nextY = turtle.y, min = INF;
            for(int j = 0; j < 4; j++){
                int nx = turtle.x + dx[j];
                int ny = turtle.y + dy[j];
                if(!isIn(nx, ny) || map[nx][ny] != 0) continue;
                if(min > dist[nx][ny]){
                    nextX = nx; nextY = ny; min = dist[nx][ny];
                }
            }

            map[turtle.x][turtle.y] = 0;

            if(nextX == N - 1 && nextY == N - 1){
                turtle.val = time;
                continue;
            }
            turtle.x = nextX; turtle.y = nextY;
            map[turtle.x][turtle.y] = -1;
        }
    }

    static boolean isIn(int x, int y){
        return 0 <= x && x < N && 0 <= y && y < N;
    }
}
