import java.io.*;
import java.util.*;

public class Main {
    static class Item{
        int val;
        boolean isAlive;

        Item(){}
        Item(int val, boolean isAlive){
            this.val = val;
            this.isAlive = isAlive;
        }
    }
    static final int INF = 987654321;
    static final int K = 3000;
    static int N, Q;
    public static void main(String[] args) throws IOException{
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        ArrayList<Item> items = new ArrayList<>();
        // 인덱스 1번부터 시작
        items.add(new Item());
        Q = Integer.parseInt(br.readLine());

        StringTokenizer st = new StringTokenizer(br.readLine());
        int cnt = Integer.parseInt(st.nextToken());
        N = Integer.parseInt(st.nextToken());
        for(int n = 0; n < N; n++){
            int val = Integer.parseInt(st.nextToken());
            items.add(new Item(val, true));
        }

        for(int q = 0; q < Q - 1; q++){
            st = new StringTokenizer(br.readLine());
            int cmd = Integer.parseInt(st.nextToken());

            if(cmd == 2){ // 추가
                int val = Integer.parseInt(st.nextToken());
                items.add(new Item(val, true));
            }
            else if(cmd == 3){ // 폐기
                int idx = Integer.parseInt(st.nextToken());

                if(items.size() <= idx){
                    System.out.println(-1);
                    continue;
                }

                if(items.get(idx).isAlive){
                    items.get(idx).isAlive = false;
                    System.out.println(items.get(idx).val);
                }
                else{
                    System.out.println(-1);
                }
            }
            else if(cmd == 4){ // 블랜딩
                int val = Integer.parseInt(st.nextToken());

                int[] dp = new int[K + 1];
                Arrays.fill(dp, INF);

                dp[0] = 0;

                for(int k = 1; k <= val; k++){
                    for(int idx = 1; idx < items.size(); idx++){
                        Item item = items.get(idx);
                        if(item.isAlive && k - item.val >= 0){
                            dp[k] = Math.min(dp[k - item.val] + 1, dp[k]);
                        }
                    }
                }

                System.out.println(dp[val] == INF ? -1 : dp[val]);
            }
            else{ // 조합
                int val = Integer.parseInt(st.nextToken());
                ArrayList<Integer> vals = new ArrayList<>();
                int[] subfix = new int[K + 2];
                int[] freq = new int[K + 2];

                for(int i = 1; i < items.size(); i++){
                    Item item = items.get(i);
                    if(item.isAlive){
                        vals.add(item.val);
                        freq[item.val]++;
                    }
                }

                for(int i = K; i > 0; i--){
                    subfix[i] = subfix[i + 1] + freq[i];
                }

                int n = vals.size();
                long ans = 0;
                for(int i = 0; i < n; i++){
                    for(int j = 0; j < n; j++){
                        int need = val - vals.get(i) - vals.get(j);
                        if(need <= 0) ans += n;
                        else if(need <= K) ans += subfix[need];
                    }
                }

                System.out.println(ans);
            }
        }
    }
}
