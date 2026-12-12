
import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
 
public class CarQueue {
   private Queue<Integer> queue;
   private Random random;
   private Lock queueLock;
   private Condition queueNotEmpty;

   public CarQueue() {
      queue = new LinkedList<Integer>();
      random = new Random();
      queueLock = new ReentrantLock();
      queueNotEmpty = queueLock.newCondition();
 
      for (int i = 0; i < 6; i++)
         queue.add(random.nextInt(4));
   }
 
   public void addToQueue() {
      class QueueRunnable implements Runnable {
         public void run() {
            try
            {
               while (true) {
                  queueLock.lock();
                  try
                  {
                     queue.add(random.nextInt(4));
                     queueNotEmpty.signalAll();
                  }
                  finally
                  {
                     queueLock.unlock();
                  }
                  
                  Thread.sleep(500);
               }
            }
            catch (InterruptedException exception)
            {
            }
         }
      }
 
      Runnable r = new QueueRunnable();
      Thread t = new Thread(r);
      t.start();
   }
 
   public Integer deleteQueue() throws InterruptedException {
	   
      queueLock.lock();
      try 
      {
         while (queue.isEmpty())
            queueNotEmpty.await();
         return queue.remove();
      }
      finally
      {
         queueLock.unlock();
      }
      
   }
}