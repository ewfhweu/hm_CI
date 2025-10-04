package com.hmdp;

import java.util.concurrent.*;

public class BlockingQueueExample {
    public static void main(String[] args) {
        BlockingQueue<Integer> queue=new ArrayBlockingQueue<>(5);
        ExecutorService es= Executors.newCachedThreadPool();
        Runnable producer=()->{
            try{
                for(int i=1;i<=20;i++){
                    queue.put(i);
                    System.out.println(Thread.currentThread().getName()+"produced"+i);
                    Thread.sleep(100);
                }
            }catch(InterruptedException e){
                Thread.currentThread().interrupt();
            }
        };

        Runnable consumer=()->{
            try{
                while(true){
                    Integer val= queue.take();//阻塞到直到有元素
                    System.out.println(Thread.currentThread().getName()+"consumed"+val);
                    Thread.sleep(200);
                }
            }catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
        };
        es.submit(producer);
        es.submit(producer);
        es.submit(consumer);
        es.submit(consumer);
        Executors.newSingleThreadScheduledExecutor()
                .schedule(()->es.shutdownNow(),8,TimeUnit.SECONDS);

    }
}
