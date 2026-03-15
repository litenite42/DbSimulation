import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;

class NoActiveTransactionException extends Exception {
   public NoActiveTransactionException() {
      super("No active transactions found.");
   }
}

class Transaction {
   Map<String, String> changes;
   boolean isActive;
   
   public Transaction() {
      this.changes = new HashMap<String, String>();
      this.isActive = true;
   }
}

class DbSimulator {
   Map<String, String> db;
   ArrayList<Transaction> transactions;
   
   public DbSimulator() {
      db = new HashMap<String, String>();
      transactions = new ArrayList<Transaction>();
   }
   // begin, count, and get are the only ones to work when
   // no active transaction
   /**
     * Begin a new transaction
     */
   public void begin() throws Exception {
      this.transactions.add(new Transaction());
   }
   
   /**
     * gets the deepest nested value for key from value then persisted db
     * if no active transactions are found.
     */
   public String get(String key) {
         String currentValue = null;
         
        
    for (Transaction t : this.transactions) {
        if (!t.isActive || !t.changes.containsKey(key)) continue;
        currentValue = t.changes.get(key);
    }

    if (currentValue != null) {
        return currentValue;
    }
         return this.db.getOrDefault(key, null);
      
   }
   
   /**
     * count number of persisted entries in db
     */ 
   public int count(){
      return this.db.keySet().size();
   }
   
   public void add(String key, String value) throws Exception {
      if (this.transactions.isEmpty()) 
         throw new NoActiveTransactionException();
         
      Transaction t = this.transactions.get(this.transactions.size() - 1);
      if (t.changes.containsKey(key)) {
         t.changes.replace(key, value);
      } else {
         t.changes.put(key, value);
      }
   }
   
   public void commit() throws Exception {
    if (this.transactions.isEmpty())
        throw new NoActiveTransactionException();

    // If this is the outermost transaction, commit to DB
    if (this.transactions.size() == 1) {
        Transaction t = this.transactions.get(0);
        for (String key : t.changes.keySet()) {
            this.db.put(key, t.changes.get(key));
        }
        this.transactions.clear();
        return;
    }

    // Otherwise merge into the parent transaction
    int last = this.transactions.size() - 1;
    Transaction child = this.transactions.get(last);
    Transaction parent = this.transactions.get(last - 1);

    for (String key : child.changes.keySet()) {
        parent.changes.put(key, child.changes.get(key));
    }

    // Remove the committed child transaction
    this.transactions.remove(last);
}

   
   public void rollback() throws Exception {
      if (this.transactions.isEmpty()) 
         throw new NoActiveTransactionException();
      
      Transaction trans = this.transactions.get(this.transactions.size() - 1);   
      this.transactions.remove(trans);
   }
}

public class DbSimulatorRunner {
   public static void main(String[] args) {
      System.out.println("Hello world!");
      DbSimulator sim = new DbSimulator();
      
      System.out.println("Current count: " + sim.count());
      System.out.println("Has key 'a' been stored? " + sim.get("a"));
      
      try {
         sim.begin();
         sim.add("a", "hello");
         System.out.println("Count: " + sim.count());
         sim.begin();
         sim.add("a", "world");
         sim.add("b", "check");
         sim.rollback();
         sim.commit();
         System.out.println("Has key 'a' been stored? " + sim.get("a"));
         System.out.println("Count: " + sim.count());
         System.out.println("Has key 'a' been stored? " + sim.get("a"));
      } catch (Exception e) {
         e.printStackTrace();
      }
   }
}