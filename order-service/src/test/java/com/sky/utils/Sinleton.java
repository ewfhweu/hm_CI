package com.sky.utils;

import io.reactivex.Single;

public class Sinleton {
//    饿汉
//    private static  Sinleton instance;
//    private Sinleton(){
//    }
//    public static synchronized Sinleton getInstance(){
//        if (instance==null){
//            instance=new Sinleton();
//        }
//        return instance;
//    }


    //懒汉
    private static volatile Sinleton instance;
    private Sinleton(){

    }
    private static synchronized Sinleton getInstance(){
        if(instance==null){
            synchronized (Sinleton.class){
                if(instance==null){
                    instance=new Sinleton();
                }
            }
        }
        return instance;
    }

}
