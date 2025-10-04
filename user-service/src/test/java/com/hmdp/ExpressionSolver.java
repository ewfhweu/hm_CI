package com.hmdp;

import java.util.ArrayList;
import java.util.List;

public class ExpressionSolver {
    private static final double EPSION=1e-6;
    public static boolean canReachTarget(double[] nums,double target){
        List<Double> list=new ArrayList<>();
        for(double num:nums){
            list.add(num);
        }
        return dfs(list,target);
    }

    private static boolean dfs(List<Double> list, double target) {
        if(list.size()==1){
            return Math.abs(list.get(0)-target)<EPSION;
        }
        for(int i=0;i<list.size();i++){
            for(int j=0;j<list.size();j++){
                if(i==j) continue;
                List<Double> next=new ArrayList<>();
                for(int k=0;k<list.size();k++){
                    if(k!=i&&k!=j){
                        next.add(list.get(k));
                    }
                }
                for(double val:compute(list.get(i),list .get(j))){
                    next.add(val);
                    if(dfs(next,target)){
                        return true;
                    }
                    next.remove(next.size()-1);
                }
            }

        }
        return false;
    }

    private static List<Double> compute(double a,double b){
        List<Double> res=new ArrayList<>();
        res.add(a+b);
        res.add(a-b);
        res.add(b-a);
        res.add(a*b);
        if(Math.abs(b)>EPSION){
            res.add(a/b);
        }
        if(Math.abs(a)>EPSION){
            res.add(b/a);
        }
        return res;
    }
    public static void main(String[] args) {
        double[] nums = {4, 1, 8, 7};
        double target = 24;

        boolean result = canReachTarget(nums, target);
        System.out.println("能否得到目标值 " + target + " : " + result);
    }

}
