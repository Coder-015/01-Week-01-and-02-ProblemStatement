import java.util.*;

public class weekly {

    /* ---------------- Problem 1 ---------------- */
    static class UsernameChecker {
        HashMap<String,Integer> users = new HashMap<>();
        HashMap<String,Integer> attempts = new HashMap<>();

        boolean checkAvailability(String username){
            attempts.put(username,attempts.getOrDefault(username,0)+1);
            return !users.containsKey(username);
        }

        List<String> suggest(String username){
            return Arrays.asList(username+"1",username+"2",username.replace("_","."));
        }

        String getMostAttempted(){
            return Collections.max(attempts.entrySet(),
                    Map.Entry.comparingByValue()).getKey();
        }
    }

    /* ---------------- Problem 2 ---------------- */
    static class FlashSaleInventory {
        HashMap<String,Integer> stock = new HashMap<>();
        Queue<Integer> waiting = new LinkedList<>();

        synchronized void purchase(String product,int user){
            int s = stock.getOrDefault(product,0);
            if(s>0){
                stock.put(product,s-1);
                System.out.println("Purchase success, remaining "+(s-1));
            }
            else{
                waiting.add(user);
                System.out.println("Added to waiting list position "+waiting.size());
            }
        }
    }

    /* ---------------- Problem 3 ---------------- */
    static class DNSEntry{
        String ip;
        long expiry;
        DNSEntry(String ip,long ttl){
            this.ip=ip;
            expiry=System.currentTimeMillis()+ttl;
        }
    }

    static class DNSCache{
        HashMap<String,DNSEntry> cache = new HashMap<>();

        String resolve(String domain){
            DNSEntry e=cache.get(domain);
            if(e!=null && System.currentTimeMillis()<e.expiry)
                return "Cache HIT "+e.ip;

            String ip="172.0.0."+new Random().nextInt(255);
            cache.put(domain,new DNSEntry(ip,5000));
            return "Cache MISS "+ip;
        }
    }

    /* ---------------- Problem 4 ---------------- */
    static class PlagiarismDetector {

        Set<String> ngrams(String text,int n){
            String[] words=text.split(" ");
            Set<String> set=new HashSet<>();
            for(int i=0;i<=words.length-n;i++){
                String g="";
                for(int j=0;j<n;j++) g+=words[i+j]+" ";
                set.add(g.trim());
            }
            return set;
        }

        double similarity(String a,String b){
            Set<String> s1=ngrams(a,3);
            Set<String> s2=ngrams(b,3);
            s1.retainAll(s2);
            return (double)s1.size()/Math.max(1,s2.size())*100;
        }
    }

    /* ---------------- Problem 5 ---------------- */
    static class WebsiteAnalytics{
        HashMap<String,Integer> views=new HashMap<>();
        HashMap<String,Set<String>> visitors=new HashMap<>();

        void process(String url,String user){
            views.put(url,views.getOrDefault(url,0)+1);
            visitors.putIfAbsent(url,new HashSet<>());
            visitors.get(url).add(user);
        }

        void showTop(){
            views.entrySet().stream()
                    .sorted((a,b)->b.getValue()-a.getValue())
                    .limit(3)
                    .forEach(System.out::println);
        }
    }

    /* ---------------- Problem 6 ---------------- */
    static class TokenBucket{
        int tokens=5;
    }

    static class RateLimiter{
        HashMap<String,TokenBucket> map=new HashMap<>();

        boolean allow(String client){
            TokenBucket b=map.computeIfAbsent(client,k->new TokenBucket());
            if(b.tokens>0){
                b.tokens--;
                return true;
            }
            return false;
        }
    }

    /* ---------------- Problem 7 ---------------- */
    static class Autocomplete{
        HashMap<String,Integer> freq=new HashMap<>();

        List<String> search(String prefix){
            List<String> list=new ArrayList<>();
            for(String q:freq.keySet())
                if(q.startsWith(prefix)) list.add(q);

            list.sort((a,b)->freq.get(b)-freq.get(a));
            return list.subList(0,Math.min(3,list.size()));
        }
    }

    /* ---------------- Problem 8 ---------------- */
    static class ParkingLot{
        String[] table=new String[10];

        int hash(String plate){
            return Math.abs(plate.hashCode())%10;
        }

        void park(String plate){
            int i=hash(plate);
            while(table[i]!=null) i=(i+1)%10;
            table[i]=plate;
            System.out.println("Parked at "+i);
        }
    }

    /* ---------------- Problem 9 ---------------- */
    static class TwoSumSolver{
        void twoSum(int[] arr,int target){
            HashMap<Integer,Integer> map=new HashMap<>();
            for(int i=0;i<arr.length;i++){
                int c=target-arr[i];
                if(map.containsKey(c))
                    System.out.println("Pair "+map.get(c)+" "+i);
                map.put(arr[i],i);
            }
        }
    }

    /* ---------------- Problem 10 ---------------- */
    static class MultiLevelCache{

        LinkedHashMap<String,String> L1=
                new LinkedHashMap<>(10,0.75f,true){
                    protected boolean removeEldestEntry(Map.Entry e){
                        return size()>3;
                    }
                };

        HashMap<String,String> DB=new HashMap<>();

        String get(String id){
            if(L1.containsKey(id)) return "L1 HIT";
            if(DB.containsKey(id)){
                L1.put(id,DB.get(id));
                return "DB HIT → moved to L1";
            }
            return "NOT FOUND";
        }
    }

    /* ---------------- MAIN ---------------- */
    public static void main(String[] args){

        System.out.println("Problem1 Username Check");
        UsernameChecker u=new UsernameChecker();
        u.users.put("john_doe",1);
        System.out.println(u.checkAvailability("john_doe"));
        System.out.println(u.suggest("john_doe"));

        System.out.println("\nProblem2 Flash Sale");
        FlashSaleInventory f=new FlashSaleInventory();
        f.stock.put("IPHONE",2);
        f.purchase("IPHONE",101);
        f.purchase("IPHONE",102);
        f.purchase("IPHONE",103);

        System.out.println("\nProblem3 DNS Cache");
        DNSCache dns=new DNSCache();
        System.out.println(dns.resolve("google.com"));
        System.out.println(dns.resolve("google.com"));

        System.out.println("\nProblem4 Plagiarism");
        PlagiarismDetector p=new PlagiarismDetector();
        System.out.println(p.similarity(
                "java is a programming language",
                "java is a powerful programming language"));

        System.out.println("\nProblem5 Analytics");
        WebsiteAnalytics w=new WebsiteAnalytics();
        w.process("/news","u1");
        w.process("/news","u2");
        w.process("/sports","u3");
        w.showTop();

        System.out.println("\nProblem6 Rate Limit");
        RateLimiter r=new RateLimiter();
        for(int i=0;i<6;i++)
            System.out.println(r.allow("client1"));

        System.out.println("\nProblem7 Autocomplete");
        Autocomplete a=new Autocomplete();
        a.freq.put("java tutorial",100);
        a.freq.put("javascript",80);
        a.freq.put("java download",60);
        System.out.println(a.search("jav"));

        System.out.println("\nProblem8 Parking");
        ParkingLot pl=new ParkingLot();
        pl.park("ABC123");
        pl.park("XYZ999");

        System.out.println("\nProblem9 Two Sum");
        TwoSumSolver t=new TwoSumSolver();
        t.twoSum(new int[]{500,300,200},500);

        System.out.println("\nProblem10 Cache");
        MultiLevelCache c=new MultiLevelCache();
        c.DB.put("v1","video1");
        System.out.println(c.get("v1"));
        System.out.println(c.get("v1"));
    }
}
